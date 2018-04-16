#!/bin/bash

source common.sh

for arg in $@
do
	if [[ $arg == "--serve" ]]
	then
		echo "Recognizing argument: "$arg
		declare -r SERVE="defined"
	elif [[ $arg == '--checklinks' ]]
	then
		echo "Recognizing argument: "$arg
		declare -r CHECKLINKS="defined"
	elif [[ $arg == 'desktop' ]]
	then
		echo "Recognizing argument: "$arg
		declare -r DESKTOP="true"
	elif [[ $arg == 'html5' ]]
	then
		echo "Recognizing argument: "$arg
		declare -r HTML5="true"
	elif [[ $arg == '--continue' ]]
	then
		echo "Recognizing argument: "$arg
		declare -r CONTINUE="$arg"
	else
		echo "Unrecognized argument: $arg"
                exit 1
	fi
done

if [[ "$HTML5" == "true" ]]
then 
	run "./build-html5.sh" $CONTINUE
else
	echo "Not building the HTML5 versions, because 'html5' wasn't given"
fi

declare -r TRANSLATION_SRC="hgames-translate"
if [[ -e $TRANSLATION_SRC ]]; then run rm $TRANSLATION_SRC -rf; fi
run mkdir -p $TRANSLATION_SRC
run cp com.hgames.core/src/main/java/com/hgames/core/messages/ -R $TRANSLATION_SRC/. || { echo "Cannot copy messages package"; exit 1; }
run tar -czf "${HTML_DM_RELEASES_DIR}/$TRANSLATION_SRC.tgz" $TRANSLATION_SRC || { echo "Cannot compress messages package sources"; exit 1; }
run rm -R $TRANSLATION_SRC

if [[ "$DESKTOP" == "true" ]]
then
	echo "./build-desktop.sh $CONTINUE"
	./build-desktop.sh $CONTINUE || { echo "./build-desktop.sh failed. Exiting."; exit 1; }
else
	echo "Not building the desktop versions, because 'desktop' wasn't given"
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

if [[ "$DESKTOP" == "true" ]]
then
	echo "Don't forget to test the standalone jar with: java -jar www/dm-$VERSION.jar"
fi
