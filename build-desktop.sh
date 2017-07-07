#!/bin/bash

# This script generates the standalone jar for Linux/Mac
# as well as Windows' executable

source common.sh

echo "Setting DM_VERSION to $VERSION, for gradle"
export DM_VERSION="$VERSION"

declare -r GRADLE_GEN_JAR="com.hgames.gdx.desktop.dm/build/libs/com.hgames.gdx.desktop.dm-$VERSION-all.jar"
if [[ -e "$GRADLE_GEN_JAR" ]]
then
	echo "Deleting $GRADLE_GEN_JAR, to force gradle to regenerate it"
	run rm "$GRADLE_GEN_JAR"
fi

declare -r LEVEL="com.hgames.core.dm/src/main/java/com/hgames/core/dm/level/Level.java"
if [[ ! -e "$LEVEL" ]]; then echo "Expecting $LEVEL to exist. Exiting."; exit 1; fi
declare -r STARTING_DEPTH=`grep 'STARTING_DEPTH =' $LEVEL | sed 's/.*STARTING_DEPTH = //g' | tr -d ';'`
if [[ "$STARTING_DEPTH" != "1" ]]
then
	echo "STARTING_DEPTH must be set to 1 when releasing, but found: $STARTING_DEPTH. Exiting."
	exit 1
fi

declare -r GIP="com.hgames.gdx.dm/src/main/java/com/hgames/gdx/dm/input/GameInputProcessor.java"
if [[ ! -e "$GIP" ]]; then echo "Expecting $GIP to exist. Exiting."; exit 1; fi
declare -r COMMAND_MODE=`grep ALLOW_COMMAND_MODE "$GIP" | grep = | sed 's/.*= Boolean.\(.*\);/\1/'`
if [[ "$COMMAND_MODE" != "FALSE" ]]
then
	echo "ALLOW_COMMAND_MODE is set to $COMMAND_MODE, while I'm expecting FALSE to release. Are you sure ? Write 'ok' to continue. Anything else will cancel."
	read INPUT
	if [[ "$INPUT" != "ok" ]]
	then
		echo "Read '$INPUT'. Exiting."
		exit 0
	fi
	echo "Read '$INPUT', continuing."
fi

cd gradle.dm
run gradle $GRADLE_ARGS shadowJar || { echo "gradle failed ($?). Exiting."; exit $?; }
run cd -

if [[ ! -e "$GRADLE_GEN_JAR" ]]; then echo "$GRADLE_GEN_JAR should be there now. Exiting."; exit 1; fi

echo "$VERSION" > VERSION

declare -r TMP="`echo $RANDOM`.jar"
run ./add-file-to-jar.sh $GRADLE_GEN_JAR VERSION $TMP
run mv $TMP $GRADLE_GEN_JAR
echo "Added VERSION file to $GRADLE_GEN_JAR: `cat VERSION`"
run rm VERSION

# echo "$MODULAR_JAR exists, obfuscating it..."
# if [[ -e "$PROGUARD_CONFIG" ]]
# then
	# echo "$PROGUARD_CONFIG exists. Backuping it."
	# run mv $PROGUARD_CONFIG "$PROGUARD_CONFIG".bak
# fi

# echo "Generating $PROGUARD_CONFIG"
# echo "./generate-proguard-config.sh $PROGUARD_CONFIG"
# ./generate-proguard-config.sh $PROGUARD_CONFIG || { echo "Generating proguard's configuration failed. Exiting"; exit 1; }

# diff $PROGUARD_CONFIG $PROGUARD_CONFIG.bak
# if [[ ! $? -eq "0" ]]
# then
# 	echo "Proguard's configuration file changed. Please review the change. Exiting."
# 	exit 1
# fi
# 
# Now run proguard on the modular jar
# echo "java -jar proguard5.2.1/lib/proguard.jar @$PROGUARD_CONFIG"
# java -jar proguard5.2.1/lib/proguard.jar @$PROGUARD_CONFIG || { echo "proguard returned an error. Exiting."; exit 1; }

# echo "Generated $DM_JARS_DIR/$MODULAR_OBF_JAR"
# run mv proguard-log.txt mappings/proguard-log-$VERSION.txt

run cp $GRADLE_GEN_JAR $HTML_DIR/dm-$VERSION.jar

# Now to the Windows/Mac executables
run ./standalone-desktop-build.sh $HTML_DIR/dm-$VERSION.jar windows32 java-1.8.0-openjdk-1.8.0.131-1.b11.ojdkbuild.windows.x86.zip || { echo "Generating Windows' 32-bits executable failed ($?). Exiting."; exit 1; }
run ./standalone-desktop-build.sh $HTML_DIR/dm-$VERSION.jar windows64 zulu8.15.0.1-jdk8.0.92-win_x64.zip || { echo "Generating Windows' 64-bits executable failed ($?). Exiting."; exit 1; }
run ./standalone-desktop-build.sh $HTML_DIR/dm-$VERSION.jar mac openjdk-1.7.0-u80-unofficial-macosx-x86_64-image.zip || { echo "Generating Mac 64-bits executable failed ($?). Exiting."; exit 1; }
