#!/bin/bash

source common.sh

# The builder for Gamejolt. Contrary to itch, Gamejolt accepts markdown
# so we don't need to compile to html.

GAMEJOLT_BUILD_DIR="gamejolt-build"

if [[ -e $GAMEJOLT_BUILD_DIR ]]
then
	# Clean up
	run rm $GAMEJOLT_BUILD_DIR -R
fi

run mkdir $GAMEJOLT_BUILD_DIR 

run gpp -DGAMEJOLT=true -DVERSION=$VERSION -H www-src/middle.markdown -o $GAMEJOLT_BUILD_DIR/middle.markdown

# Generate .zip file
GAMEJOLT_ZIP_BUILD_DIR=$GAMEJOLT_BUILD_DIR/zip

run mkdir $GAMEJOLT_ZIP_BUILD_DIR

run cp www/dm-$VERSION.jar $GAMEJOLT_ZIP_BUILD_DIR/.

# Generate Linux launcher
echo "#!/bin/sh" > $GAMEJOLT_ZIP_BUILD_DIR/launch.sh
echo "" >> $GAMEJOLT_ZIP_BUILD_DIR/launch.sh
echo "java -jar dm-$VERSION.jar" >> $GAMEJOLT_ZIP_BUILD_DIR/launch.sh

# Generate Windows launcher
echo "java -jar dm-$VERSION.jar" > $GAMEJOLT_ZIP_BUILD_DIR/launch.bat

run pushd $GAMEJOLT_ZIP_BUILD_DIR
run zip -r dm-$VERSION.zip .
run popd

run mv $GAMEJOLT_ZIP_BUILD_DIR/dm-$VERSION.zip $GAMEJOLT_BUILD_DIR
run rm -r $GAMEJOLT_ZIP_BUILD_DIR
