#!/usr/bin/env bash
# Works out what the publish workflow should do, and stops it early when something is missing.
#
# Reads (all from the environment):
#   MINECRAFT        "all" or one Minecraft version folder, e.g. "1.21.1"
#   LOADERS          the loaders to publish, space separated, e.g. "fabric forge neoforge"
#   SITES            "curseforge", or "GitHub release only (no uploads)"
#   GITHUB_RELEASE   "true" to tag the commit and make a GitHub release
#   CURSEFORGE_PROJECT_ID   repository variable; overrides gradle.properties
#   CURSEFORGE_TOKEN        repository secret; only checked for being set
#
# Writes to $GITHUB_OUTPUT (or prints, when run locally):
#   matrix    {"include": [{minecraft, version, loader, tasks, curseforge_id}]}
#   releases  {"include": [{minecraft, version}]}
set -euo pipefail

cd "$(dirname "$0")/../.."

errors=0
fail() {
    echo "::error::$*"
    errors=$((errors + 1))
}

# Reads "key = value" from a gradle.properties file.
prop() {
    sed -n "s/^[[:space:]]*$2[[:space:]]*=[[:space:]]*//p" "$1" | tail -n 1 | tr -d '\r' | sed 's/[[:space:]]*$//'
}

if [[ "$MINECRAFT" == all ]]; then
    versions=()
    for dir in [0-9]*.[0-9]*/; do
        [[ -f "$dir/gradle.properties" ]] && versions+=("${dir%/}")
    done
else
    versions=("$MINECRAFT")
fi

entries='[]'
releases='[]'

for mc in "${versions[@]}"; do
    props="$mc/gradle.properties"
    if [[ ! -f "$props" ]]; then
        fail "There is no $props."
        continue
    fi

    version=$(prop "$props" version)
    curseforge_id=${CURSEFORGE_PROJECT_ID:-$(prop "$props" curseforge_project_id)}

    tasks=''
    if [[ "$SITES" == *curseforge* ]]; then
        if [[ -z "$curseforge_id" ]]; then
            fail "$mc: no CurseForge project id. Set curseforge_project_id in $props or the CURSEFORGE_PROJECT_ID repository variable."
        elif [[ -z "${CURSEFORGE_TOKEN:-}" ]]; then
            fail "$mc: the CURSEFORGE_TOKEN secret is not set."
        else
            tasks+=' curseforge'
        fi
    fi

    if ! grep -Eq "^##[[:space:]]+${version//./\\.}[[:space:]]*$" CHANGELOG.md; then
        fail "$mc: CHANGELOG.md has no '## $version' section. Add the release notes for $version first."
    fi

    if [[ -z "$tasks" && "$GITHUB_RELEASE" != true ]]; then
        fail "Nothing to do: publish to CurseForge, or turn on the GitHub release."
    fi

    # The tag is only made once every upload worked, so a tagged version would upload the same files again.
    # To retry a failed upload, run again with only the loaders that failed: the tag isn't there yet.
    if [[ -n "$tasks" ]] && git ls-remote --exit-code --tags origin "refs/tags/v$version" > /dev/null 2>&1; then
        fail "$mc: v$version is already released. Raise the version in $props (and add it to CHANGELOG.md)."
    fi

    # The loaders this Minecraft version has, from its settings.gradle.
    available=$(grep -E "^[[:space:]]*include" "$mc/settings.gradle" | grep -oE "'[a-z]+'" | tr -d "'" | tr '\n' ' ')
    for loader in $LOADERS; do
        [[ " $available " == *" $loader "* ]] || continue
        entries=$(jq -c \
            --arg minecraft "$mc" --arg version "$version" --arg loader "$loader" \
            --arg tasks "${tasks# }" --arg curseforge_id "$curseforge_id" \
            '. + [{minecraft: $minecraft, version: $version, loader: $loader, tasks: $tasks,
                   curseforge_id: $curseforge_id}]' <<< "$entries")
    done

    if [[ "$GITHUB_RELEASE" == true ]]; then
        releases=$(jq -c --arg minecraft "$mc" --arg version "$version" '. + [{minecraft: $minecraft, version: $version}]' <<< "$releases")
    fi
done

if (( errors > 0 )); then
    exit 1
fi
if [[ "$entries" == '[]' ]]; then
    echo "::error::Nothing to publish: none of the selected loaders exist for the selected Minecraft version."
    exit 1
fi

matrix=$(jq -c '{include: .}' <<< "$entries")
releases=$(jq -c '{include: .}' <<< "$releases")

echo "Publishing:"
jq -r '.include[] | "  Minecraft \(.minecraft), \(.loader) \(.version) -> \(if .tasks == "" then "build only" else .tasks end)"' <<< "$matrix"

{
    echo "matrix=$matrix"
    echo "releases=$releases"
    echo "has_releases=$([[ "$releases" == '{"include":[]}' ]] && echo false || echo true)"
} >> "${GITHUB_OUTPUT:-/dev/stdout}"
