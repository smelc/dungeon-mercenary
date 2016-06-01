#!/bin/bash

source common.sh

SERVE="false"
CHECKLINKS="false"
NO_JAR="false"

for arg in $@
do
	if [[ $arg == "--serve" ]]
	then
		echo "Recognizing argument: "$arg
		SERVE="true"
	elif [[ $arg == '--checklinks' ]]
	then
		echo "Recognizing argument: "$arg
		CHECKLINKS="true"
	elif [[ $arg == '--no-jar' ]]
	then
		echo "Recognizing argument: "$arg
		NO_JAR="true"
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

if [[ ! "$NO_JAR" -eq "true" ]]
then
	run ./build-jar.sh
else
	echo "Not building the jar, because --no-jar was given"
fi

run ./build-www-no-game.sh

if [[ "$SERVE" -eq "true" ]]
then
	run killall python3
	cd $HTML_DIR
	run python3 -m http.server &
	cd ..
fi

# always true O_o
# if [[ "$CHECKLINKS" -eq "true" ]]
# then
	# run linkchecker -a www/index.html
# fi

echo "Don't forget to test the jar with: java -jar www/dm-$VERSION.jar"
