#!/bin/bash

function run () {
    echo "$@"
    "$@"
}

DEST=../www
DEST_DIR=ama

if [ -e "$DEST/$DEST_DIR" ]
then
	run rm "$DEST/$DEST_DIR" -Rf
fi

run cp pack -R $DEST
run mv $DEST/pack $DEST/$DEST_DIR

if [ "$1" == "--serve" ]
then
	run killall python3
	cd $DEST
	run python3 -m http.server &
	cd ..
fi
