#!/bin/bash

# This script populates directory 'pack'

function run () {
    echo "$@"
    "$@"
}

DEST=pack

if [[ -e "$DEST" ]]; then run rm -Rf $DEST; fi

# To force compilation to be redone from scratch (otherwise witnessed erroneous
# use of caches)
run rm gwt-unitCache build -Rf

if [[ -z "$GRADLE_ARGS" ]]; then echo "GRADLE_ARGS should be set at some point."; exit 1; fi

run cd ../gradle || { exit "`pwd`/../gradle doesn't exist. Exiting."; exit 1; }
run time ./gradlew $GRADLE_ARGS compileGwt || { echo "Compiling to Gwt failed ($?). Exiting."; exit 1; }
run cd -

run mkdir $DEST || { exit "`pwd`/$DEST cannot be created. Exiting."; exit 1; }
for f in index.html soundmanager2-jsmin.js soundmanager2-setup.js styles.css refresh.png
do
	run cp war/$f -R $DEST/.
done
run cp war/assets -R $DEST/.
if [[ -e "$DEST/html" ]]; then run rm "$DEST/html"; fi
if [[ ! -e "build/gwt/out/html" ]]; then echo "build/gwt/out/html doesn't exist. Cannot build html release"; exit 1; fi
run cp "build/gwt/out/html" -R $DEST/.
run cp ../screenshots/icon/at-icon-48x48.png -R $DEST/assets/.

if [ "$1" == "--serve" ]
then
	killall python3
	cd pack
	python3 -m http.server &
	cd -
fi
