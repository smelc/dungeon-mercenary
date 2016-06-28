#!/bin/bash

source common.sh

for arg in $@
do
	if [[ $arg == "--serve" ]]
	then
		echo "Recognizing argument: "$arg
		SERVE="defined"
	elif [[ $arg == '--checklinks' ]]
	then
		echo "Recognizing argument: "$arg
		CHECKLINKS="defined"
	elif [[ $arg == '--no-jar' ]]
	then
		echo "Recognizing argument: "$arg
		NO_JAR="defined"
	else
		echo "Unrecognized argument: $arg"
	fi
done

if [ -e "$HTML_DIR/$DEST_DIR" ]
then
	run rm "$HTML_DIR/$DEST_DIR" -Rf
fi

run cd com.hgames.gdx.html
run ./pack.sh
run cd ..

run cp com.hgames.gdx.html/pack -R $HTML_DIR
run mv $HTML_DIR/pack $HTML_DIR/$DEST_DIR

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

if [[ -z "$NO_JAR" ]]
then
	echo "./build-desktop.sh"
	./build-desktop.sh || { echo "./build-desktop.sh failed. Exiting."; exit 1; }
	STANDALONE_FILENAME="dm-$VERSION.jar"
	echo "Put standalone jar at $HTML_DIR/$STANDALONE_FILENAME"
	run cp $DM_JARS_DIR/$STANDALONE_OBF_JAR $HTML_DIR/$STANDALONE_FILENAME
	WIN_FILENAME="dm-$VERSION-windows.zip"
	run mv $WIN_FILENAME $HTML_DIR/.
	echo "Put Windows executable at $HTML_DIR/$WIN_FILENAME"
else
	echo "Not building the desktop versions, because --no-jar was given"
fi

run ./build-www-no-game.sh

if [[ ! -z "$SERVE" ]]
then
	run killall python3
	cd $HTML_DIR
	run python3 -m http.server &
	cd ..
fi

if [[ ! -z "$CHECKLINKS" ]]
then
	run linkchecker -a www/index.html
fi

if [[ ! -z "$NO_JAR" ]]
then
	echo "Don't forget to test the standalone jar with: java -jar www/dm-$VERSION.jar"
fi
