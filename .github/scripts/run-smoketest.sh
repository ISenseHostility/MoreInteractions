#!/usr/bin/env bash
# Runs the smoke test of one Minecraft version and loader on a real dedicated server.
#
# Usage: .github/scripts/run-smoketest.sh <minecraft folder> <loader>
#   e.g. .github/scripts/run-smoketest.sh 26.1 neoforge
#
# Builds the loader's jar with -Psmoketest, installs a dedicated server with Balm (and Fabric API on
# Fabric) in .smoketest/, and starts it. The mod then tests itself in a flat world, prints a
# "[smoketest] PASS ..." or "[smoketest] FAIL ..." line per check, and stops the server.
# Exits 0 when every check passed. Only the 26.x folders have a smoke test.
#
# The versions come from <minecraft folder>/gradle.properties. To test another hotfix, override them:
#   MINECRAFT       the Minecraft version of the server, e.g. 26.1.1
#   LOADER_VERSION  the NeoForge or Forge version (e.g. 26.1.1.15-beta, 63.0.2), or the Fabric Loader version
#   BALM_VERSION    the Balm version, e.g. 26.1.1.2
#   FABRIC_API_VERSION
# For example:
#   MINECRAFT=26.1.1 LOADER_VERSION=26.1.1.15-beta BALM_VERSION=26.1.1.2 .github/scripts/run-smoketest.sh 26.1 neoforge
#
# Needs Java 25 (from JAVA_HOME, or java on the PATH), curl and internet access. The servers download
# Minecraft from Mojang, which means accepting the Minecraft EULA (https://aka.ms/MinecraftEULA).
set -euo pipefail

if [[ $# -ne 2 ]]; then
    sed -n '2,6p' "$0" | sed 's/^# \{0,1\}//'
    exit 2
fi

folder=$1 loader=$2
root=$(cd "$(dirname "$0")/../.." && pwd)
project="$root/$folder"

# Reads "key = value" from the project's gradle.properties.
prop() {
    sed -n "s/^[[:space:]]*$1[[:space:]]*=[[:space:]]*//p" "$project/gradle.properties" | tail -n 1 | tr -d '\r' | sed 's/[[:space:]]*$//'
}

if [[ ! -d "$project/common/src/smoketest" ]]; then
    echo "$folder has no smoke test." >&2
    exit 2
fi
if ! grep -E "^[[:space:]]*include" "$project/settings.gradle" | grep -q "'$loader'"; then
    echo "$folder has no $loader project, nothing to test."
    exit 0
fi

mc=${MINECRAFT:-$(prop minecraft_version)}
balm=${BALM_VERSION:-$(prop balm_version)}
case "$loader" in
    fabric) loader_version=${LOADER_VERSION:-$(prop fabric_loader_version)} ;;
    neoforge) loader_version=${LOADER_VERSION:-$(prop neoforge_version)} ;;
    forge) loader_version=${LOADER_VERSION:-$(prop forge_version)} ;;
    *)
        echo "Unknown loader: $loader (fabric, neoforge or forge)" >&2
        exit 2
        ;;
esac
fabric_api=${FABRIC_API_VERSION:-$(prop fabric_version)}

java=java
if [[ -n "${JAVA_HOME:-}" ]]; then
    java="$JAVA_HOME/bin/java"
fi

echo "Building the $loader smoke test jar of $folder..."
(cd "$project" && ./gradlew --quiet ":$loader:jar" -Psmoketest)
mod_jar=$(ls "$project/$loader/build/libs/"*-smoketest.jar | head -n 1)

work="$root/.smoketest"
cache="$work/cache"
dir="$work/$folder-$loader-$mc"
mkdir -p "$cache"
rm -rf "$dir"
mkdir -p "$dir/mods"
cd "$dir"

fetch() { # url file
    [[ -s "$2" ]] || curl -sSfL --retry 3 -o "$2" "$1"
}

echo "Installing a Minecraft $mc server with $loader $loader_version and Balm $balm..."
case "$loader" in
    fabric)
        fetch "https://meta.fabricmc.net/v2/versions/loader/$mc/$loader_version/1.1.2/server/jar" "$cache/fabric-server-$mc-$loader_version.jar"
        cp "$cache/fabric-server-$mc-$loader_version.jar" fabric-server-launch.jar
        fetch "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$fabric_api/fabric-api-$fabric_api.jar" "$cache/fabric-api-$fabric_api.jar"
        cp "$cache/fabric-api-$fabric_api.jar" mods/
        launch=("$java" -Xmx2G -jar fabric-server-launch.jar nogui)
        ;;
    neoforge)
        fetch "https://maven.neoforged.net/releases/net/neoforged/neoforge/$loader_version/neoforge-$loader_version-installer.jar" "$cache/neoforge-$loader_version-installer.jar"
        "$java" -jar "$cache/neoforge-$loader_version-installer.jar" --installServer . > install.log 2>&1
        echo "-Xmx2G" > user_jvm_args.txt
        launch=(env "PATH=$(dirname "$(command -v "$java")"):$PATH" bash run.sh nogui)
        ;;
    forge)
        fetch "https://maven.minecraftforge.net/net/minecraftforge/forge/$mc-$loader_version/forge-$mc-$loader_version-installer.jar" "$cache/forge-$mc-$loader_version-installer.jar"
        "$java" -jar "$cache/forge-$mc-$loader_version-installer.jar" --installServer . > install.log 2>&1
        echo "-Xmx2G" > user_jvm_args.txt
        launch=(env "PATH=$(dirname "$(command -v "$java")"):$PATH" bash run.sh nogui)
        ;;
esac

fetch "https://maven.twelveiterations.com/repository/maven-public/net/blay09/mods/balm-$loader/$balm/balm-$loader-$balm.jar" "$cache/balm-$loader-$balm.jar"
cp "$cache/balm-$loader-$balm.jar" mods/
cp "$mod_jar" mods/

echo "eula=true" > eula.txt
cat > server.properties << 'PROPS'
level-type=minecraft\:flat
generate-structures=false
online-mode=false
spawn-protection=0
difficulty=easy
view-distance=4
simulation-distance=4
max-tick-time=-1
server-port=0
PROPS

echo "Running the server (the log is in ${dir#"$root"/}/logs/latest.log)..."
timeout 900 "${launch[@]}" < /dev/null > console.log 2>&1 || echo "The server exited with status $?."

results=$(grep -h '\[smoketest\]' logs/latest.log console.log 2> /dev/null | sed -E 's/^.*\[smoketest\]/[smoketest]/' | awk '!seen[$0]++' || true)
if [[ -z "$results" ]]; then
    echo "The smoke test didn't run. The end of the server log:"
    tail -n 40 console.log
    exit 1
fi
echo "$results"
grep -qE '^\[smoketest\] DONE: [0-9]+ passed, 0 failed' <<< "$results"
