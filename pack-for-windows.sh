#!/bin/bash

if [[ -z $1 ]]
then
	echo "This script requires one argument, the destination where to put the hgames directory"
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

run cp -L -r com.hgames.gdx $DEST/
run cp -L -r com.hgames.gdx.desktop $DEST/
run cp -L -r com.hgames.shared $DEST/
run cp -L -r SquidLib $DEST/
run cp -L -r RegExodus $DEST/

# for f in gdx*.jar
# do
	# run cp $f $DEST/
# done
