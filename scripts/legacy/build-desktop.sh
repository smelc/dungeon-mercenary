#!/bin/bash

# This script generates the standalone jar for Linux/Mac
# as well as Windows' executable

source common.sh $@

PACKER="true"

for ARG in $@
do
        case $ARG in "-np"|"--no-packer")
                                        PACKER="false"
                                        ;;
                                *)
                                        ;;
        esac
done

echo "Setting DM_VERSION to $VERSION, for gradle"
export DM_VERSION="$VERSION"

declare -r GRADLE_GEN_JAR="com.hgames.gdx.desktop/build/libs/com.hgames.gdx.desktop-${VERSION}-all.jar"
if [[ -e "$GRADLE_GEN_JAR" ]]
then
	echo "Deleting $GRADLE_GEN_JAR, to force gradle to regenerate it"
	run rm "$GRADLE_GEN_JAR"
fi

cd gradle || exit $?
run gradle clean || { echo "gradle clean failed. Exiting."; exit 1; }
run ./gradlew $GRADLE_ARGS --rerun-tasks --no-daemon :com.hgames.gdx.desktop:shadowJar || { echo "gradle failed ($?). Exiting."; exit $?; }
run cd -

if [[ ! -e "$GRADLE_GEN_JAR" ]]; then echo "$GRADLE_GEN_JAR should be there now. Exiting."; exit 1; fi

echo "$VERSION" > VERSION

declare -r TMP="`echo $RANDOM`.jar"
run ./add-file-to-jar.sh $GRADLE_GEN_JAR VERSION $TMP
run mv $TMP $GRADLE_GEN_JAR
echo "Added VERSION file to $GRADLE_GEN_JAR: `cat VERSION`"
run rm VERSION

declare -r STANDALONE_JAR="$HTML_DM_RELEASES_DIR/dm-$VERSION.jar"
run cp "$GRADLE_GEN_JAR" "${STANDALONE_JAR}"

if [[ "$PACKER" == "true" ]]
then
        # Now to the Windows/Mac executables
        run ./standalone-desktop-build.sh "${STANDALONE_JAR}" windows32 jdks/java-1.8.0-openjdk-1.8.0.131-1.b11.ojdkbuild.windows.x86.zip || { echo "Generating Windows' 32-bits executable failed ($?). Exiting."; exit 1; }
        run ./standalone-desktop-build.sh "${STANDALONE_JAR}" windows64 jdks/zulu8.15.0.1-jdk8.0.92-win_x64.zip || { echo "Generating Windows' 64-bits executable failed ($?). Exiting."; exit 1; }
        run ./standalone-desktop-build.sh "${STANDALONE_JAR}" mac jdks/openjdk-1.7.0-u80-unofficial-macosx-x86_64-image.zip || { echo "Generating Mac 64-bits executable failed ($?). Exiting."; exit 1; }
else
        echo "Not generating windows and mac executables, because --no-packer was given"
fi
