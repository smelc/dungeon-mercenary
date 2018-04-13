#!/bin/bash

source common.sh # Not forwarding $@ which is only useful for --continue, but
# --continue should not be needed when releasing

for arg in $@
do
	if [[ "$arg" == "--butler" ]]
	then
		BUTLER="true"
		echo "Recognizing --butler argument"
	else
		echo "Unrecognized argument to itch-build.sh: $arg"
	fi
done

ITCH_BUILD_DIR="itch-build"

if [ -e $ITCH_BUILD_DIR ]
then
	run rm $ITCH_BUILD_DIR -rf
fi

run mkdir -p $ITCH_BUILD_DIR
echo "About to populate $ITCH_BUILD_DIR/dm"
run cp -R www/dm $ITCH_BUILD_DIR/.

# Useless since modification is stored in com.hgames.gdx.desktop/war/index.html
# This mutates $ITCH_BUILD_DIR/dm/index.html
# run patch $ITCH_BUILD_DIR/dm/index.html itch-index.patch

if [[ ! -z $BUTLER ]]
then
	echo "Not zipping $ITCH_BUILD_DIR, because --butler was given"
	JAR_DIR=$ITCH_BUILD_DIR/jar
	echo "Creating $JAR_DIR, because --butler was given"
	run mkdir $ITCH_BUILD_DIR/jar
	run cp www/dm-$VERSION.jar $JAR_DIR/.
else
	run cd $ITCH_BUILD_DIR/dm
	run zip -r dm.zip . > /dev/null
	run cd -
	run mv $ITCH_BUILD_DIR/dm/dm.zip $ITCH_BUILD_DIR
	echo "Generated $ITCH_BUILD_DIR/dm.zip"
	# $ITCH_BUILD_DIR/dm.zip contains the game
	run rm $ITCH_BUILD_DIR/dm -rf
fi

run gpp -DITCH=true -DVERSION=$VERSION -H www-src/middle.markdown -o $ITCH_BUILD_DIR/middle.gpp.markdown
run pandoc -o $ITCH_BUILD_DIR/index.html $ITCH_BUILD_DIR/middle.gpp.markdown
# $ITCH_BUILD_DIR/index.html contains the html for itch
run rm $ITCH_BUILD_DIR/middle.gpp.markdown
echo "Generated $ITCH_BUILD_DIR/index.html" 
