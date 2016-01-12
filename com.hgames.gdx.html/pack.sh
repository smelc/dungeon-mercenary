#!/bin/bash

function run () {
    echo "$@"
    "$@"
}

DEST=pack

if [ -e $DEST ]
then
	echo rm -rf $DEST
fi

run mkdir $DEST
for f in index.html soundmanager2-jsmin.js soundmanager2-setup.js styles.css refresh.png
do
	run cp war/$f -R $DEST/.
done
run cp war/assets -R $DEST/.
run cp war/html -R $DEST/.
