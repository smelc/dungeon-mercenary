#!/bin/bash

if [[ -z $1 ]]
then
	echo "This script requires one argument, the destination where to put the hgames directory"
	exit 1
fi

DEST=$1/hgames

echo Copying to $DEST

function run {
	echo "$@"
	$@
}

if [[ ! -e $DEST ]]
then
	run mkdir -p $DEST
fi

function doFolder {
	run cp -L -r $1 $DEST/
	run rm -Rf $DEST/$1/bin
	run rm -Rf $DEST/$1/.git
}

doFolder com.hgames.gdx
doFolder com.hgames.gdx.desktop
run rm $DEST/com.hgames.gdx.desktop/dm-*.jar
doFolder com.hgames.shared
doFolder SquidLib
doFolder RegExodus
