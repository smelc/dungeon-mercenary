#!/bin/bash

source common.sh --silent

# This script generates com.hgames.gdx.desktop/dm-modular.jar from com.hgames.gdx.desktop/dm-raw.jar
# It moves the appropriate files in the 'assets' folder of the jar

if [[ ! -e $DM_JARS_DIR/$RAW_JAR ]]
then
	echo "You should generate $DM_JARS_DIR/$RAW_JAR by launching com.hgames.gdx.desktop/dm-raw.jardesc. Exiting."
	exit 1
fi

BUILD_DIR=`echo $RANDOM`

run mkdir $BUILD_DIR
run cp $DM_JARS_DIR/$RAW_JAR $BUILD_DIR/.
run pushd $BUILD_DIR
run unzip $RAW_JAR > /dev/null
run rm $RAW_JAR
# Version to put assets in assets/
# if [[ ! -e assets ]]
# then
# 	run mkdir assets
# fi
# mv *.{png,fnt} assets/.
# for f in `ls .`
# do
# 	if [[ ! -d $f ]]
# 	then
# 		echo "Found a regular file after moving .png and .fnt files to assets folder: $f. This is erroneous. Exiting."
# 		exit 1
# 	fi
# done
# Version to put assets/* at the root
if [[ -e assets ]]
then
	echo "Moving assets to the jar's root"
	run mv assets/* .
	run rmdir assets
fi
zip -r $MODULAR_JAR * > /dev/null
run popd # $BUILD_DIR
run mv $BUILD_DIR/$MODULAR_JAR $DM_JARS_DIR/.
run rm -Rf $BUILD_DIR

echo "Generated $DM_JARS_DIR/$MODULAR_JAR"
