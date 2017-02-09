#!/bin/bash

# This script populates directory 'pack'

function run () {
    echo "$@"
    "$@"
}

DEST=pack

if [ -e $DEST ]
then
	run rm -Rf $DEST
fi

run mkdir $DEST
for f in index.html soundmanager2-jsmin.js soundmanager2-setup.js styles.css refresh.png
do
	run cp war/$f -R $DEST/.
done
run cp war/assets -R $DEST/.
run cp war/html -R $DEST/.
run cp ../screenshots/icon/at-icon-48x48.png -R $DEST/assets/.

if [ "$1" == "--serve" ]
then
	killall python3
	cd pack
	python3 -m http.server &
	cd ..
fi
