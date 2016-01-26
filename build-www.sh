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

ECLIPSE_PROJ=hgames-translate
if [ -e $ECLIPSE_PROJ ]
then
	run rm $ECLIPSE_PROJ -rf
fi
run mkdir $ECLIPSE_PROJ
run mkdir -p $ECLIPSE_PROJ/
run cp com.hgames.shared/{.project,.classpath} $ECLIPSE_PROJ/.
run cp com.hgames.shared/src -R $ECLIPSE_PROJ/.
run tar -czf www/$ECLIPSE_PROJ.tgz $ECLIPSE_PROJ
run rm -R $ECLIPSE_PROJ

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
