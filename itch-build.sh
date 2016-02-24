#!/bin/bash

source common.sh

ITCH_BUILD_DIR="itch-build"

if [ -e $ITCH_BUILD_DIR ]
then
	run rm $ITCH_BUILD_DIR -rf
fi

run mkdir -p $ITCH_BUILD_DIR
run cp -R www/dm $ITCH_BUILD_DIR/.

# This mutates $ITCH_BUILD_DIR/dm/index.html
run patch $ITCH_BUILD_DIR/dm/index.html itch-index.patch
run pushd $ITCH_BUILD_DIR/dm
run zip -r dm.zip .
run popd
run mv $ITCH_BUILD_DIR/dm/dm.zip $ITCH_BUILD_DIR
# $ITCH_BUILD_DIR/dm.zip contains the game
run rm $ITCH_BUILD_DIR/dm -rf

run gpp -DITCH=true -DVERSION=$VERSION -H www-src/middle.markdown -o $ITCH_BUILD_DIR/middle.gpp.markdown
run pandoc -o $ITCH_BUILD_DIR/index.html $ITCH_BUILD_DIR/middle.gpp.markdown
# $ITCH_BUILD_DIR/index.html contains the html for itch
run rm $ITCH_BUILD_DIR/middle.gpp.markdown
