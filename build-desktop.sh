#!/bin/bash

# This script generates the standalone jar for Linux/Mac
# as well as Windows' executable

source common.sh

if [[ ! -e "$DM_JARS_DIR/$RAW_JAR" ]]
then
	echo "$DM_JARS_DIR/$RAW_JAR must exist for build-desktop.sh to be called. Exiting."
	exit 1
fi

echo "./generate-modular-jar.sh"
./generate-modular-jar.sh || { echo "Augmenting the modular jar with libgdx failed. Exiting."; exit 1; }

echo "$VERSION" > VERSION

TMP="`echo $RANDOM`.jar"
run ./add-file-to-jar.sh $DM_JARS_DIR/$MODULAR_JAR VERSION $TMP
run mv $TMP $DM_JARS_DIR/$MODULAR_JAR 
echo "Added VERSION file to $DM_JARS_DIR/$MODULAR_JAR: `cat VERSION`"
run rm VERSION

echo "$MODULAR_JAR exists, obfuscating it..."
if [[ -e "$PROGUARD_CONFIG" ]]
then
	echo "$PROGUARD_CONFIG exists. Backuping it."
	run mv $PROGUARD_CONFIG "$PROGUARD_CONFIG".bak
fi

echo "Generating $PROGUARD_CONFIG"
echo "./generate-proguard-config.sh $PROGUARD_CONFIG"
./generate-proguard-config.sh $PROGUARD_CONFIG || { echo "Generating proguard's configuration failed. Exiting"; exit 1; }

diff $PROGUARD_CONFIG $PROGUARD_CONFIG.bak
if [[ ! $? -eq "0" ]]
then
	echo "Proguard's configuration file changed. Please review the change. Exiting."
	exit 1
fi

# Now run proguard on the modular jar
echo "java -jar proguard5.2.1/lib/proguard.jar @$PROGUARD_CONFIG"
java -jar proguard5.2.1/lib/proguard.jar @$PROGUARD_CONFIG || { echo "proguard returned an error. Exiting."; exit 1; }

echo "Generated $DM_JARS_DIR/$MODULAR_OBF_JAR"
run mv proguard-log.txt mappings/proguard-log-$VERSION.txt

echo "./augment-jar-with-gdx.sh $DM_JARS_DIR/$MODULAR_OBF_JAR $DM_JARS_DIR/$STANDALONE_OBF_JAR"
./augment-jar-with-gdx.sh $DM_JARS_DIR/$MODULAR_OBF_JAR $DM_JARS_DIR/$STANDALONE_OBF_JAR || { echo "augmenting the modular obfuscated jar with libgdx failed. Exiting"; exit 1; }

run cp $DM_JARS_DIR/$STANDALONE_OBF_JAR $HTML_DIR/dm-$VERSION.jar
# We're with the standalone jar

# Now to the Windows executable
echo "./win64-exe-build.sh"
./win64-exe-build.sh || { echo "Generating Windows' executable failed. Exiting."; exit 1; }
