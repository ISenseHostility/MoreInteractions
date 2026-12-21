#!/usr/bin/env bash
# Runs the smoke test of one Minecraft version and loader on a real dedicated server.
#
# Usage: .github/scripts/run-smoketest.sh <minecraft folder> <loader>
#   e.g. .github/scripts/run-smoketest.sh 26.1 neoforge
#
# Builds the loader's jar with -Psmoketest, installs a dedicated server with Balm (and Fabric API on
# Fabric) in .smoketest/, and starts it. The mod then tests itself in a flat world, prints a
# "[smoketest] PASS ..." or "[smoketest] FAIL ..." line per check, and stops the server.
# Exits 0 when every check passed.
#
# The versions come from <minecraft folder>/gradle.properties. To test another hotfix, override them:
#   MINECRAFT       the Minecraft version of the server, e.g. 26.1.1
#   LOADER_VERSION  the NeoForge or Forge version (e.g. 26.1.1.15-beta, 63.0.2), or the Fabric Loader version
#   BALM_VERSION    the Balm version, e.g. 26.1.1.2
#   FABRIC_API_VERSION
# For example:
#   MINECRAFT=26.1.1 LOADER_VERSION=26.1.1.15-beta BALM_VERSION=26.1.1.2 .github/scripts/run-smoketest.sh 26.1 neoforge
#
# The server runs on the Java version the Minecraft version is made for (java_version in gradle.properties:
# 17 for 1.20.1, 21 for 1.21.1, 25 for 26.x), and Gradle on Java 21 or newer. Each is taken from
# JAVA_HOME_<version>_X64 (or _ARM64), as actions/setup-java sets them, else from JAVA_HOME, else java on the
# PATH. Also needs curl and internet access. The servers download Minecraft from Mojang, which means
# accepting the Minecraft EULA (https://aka.ms/MinecraftEULA).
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
if ! grep -qE "^[[:space:]]*include.*'$loader'" "$project/settings.gradle"; then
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

# The home of a Java version: JAVA_HOME_<version>_X64 or _ARM64, else JAVA_HOME (empty if neither is set).
java_home() {
    local x64="JAVA_HOME_$1_X64" arm64="JAVA_HOME_$1_ARM64"
    echo "${!x64:-${!arm64:-${JAVA_HOME:-}}}"
}
java_version=$(prop java_version)
server_java_home=$(java_home "$java_version")
gradle_java_home=$(java_home $((java_version < 21 ? 21 : java_version)))
java=java
if [[ -n "$server_java_home" ]]; then
    java="$server_java_home/bin/java"
fi

echo "Building the $loader smoke test jar of $folder..."
# assemble, not jar: on 1.20.1 and 1.21.1 the jar is remapped (Fabric, Forge 1.20.1) before it can run.
(cd "$project" && JAVA_HOME="${gradle_java_home:-${JAVA_HOME:-}}" ./gradlew --quiet ":$loader:assemble" -Psmoketest)
# The jar of this version: build/libs can still hold smoke test jars of earlier versions.
jars=("$project/$loader/build/libs/"*"-$(prop version)-smoketest.jar")
mod_jar=${jars[0]}
if [[ ! -f "$mod_jar" ]]; then
    echo "The build made no $loader/build/libs/*-$(prop version)-smoketest.jar." >&2
    exit 1
fi
echo "The server runs on $("$java" -version 2>&1 | head -n 1) (Minecraft $folder is made for Java $java_version)."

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
