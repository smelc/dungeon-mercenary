#!/bin/bash

source common.sh

DEST=www
DEST_DIR=dm

if [ -e "$DEST/$DEST_DIR" ]
then
	run rm "$DEST/$DEST_DIR" -Rf
fi

run cd com.hgames.gdx.html
run ./pack.sh
run cd ..

run cp com.hgames.gdx.html/pack -R $DEST
run mv $DEST/pack $DEST/$DEST_DIR

TRANSLATION_SRC=hgames-translate
if [ -e $TRANSLATION_SRC ]
then
	run rm $TRANSLATION_SRC -rf
fi
run mkdir $TRANSLATION_SRC
run mkdir -p $TRANSLATION_SRC
run cp com.hgames.shared/src/com/hgames/shared/messages/{I,English}Messages.java $TRANSLATION_SRC/.
run tar -czf www/$TRANSLATION_SRC.tgz $TRANSLATION_SRC
run rm -R $TRANSLATION_SRC

run ./build-www-no-game.sh

if [ "$1" == "--serve" ] || [ "$2" == "--serve" ]
then
	run killall python3
	cd $DEST
	run python3 -m http.server &
	cd ..
fi

if [ "$1" == "--checklinks" ] || [ "$2" == "--checklinks" ]
then
	run linkchecker -a www/index.html
fi
