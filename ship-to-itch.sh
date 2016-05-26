#!/bin/bash

source common.sh

if [[ ! -e itch-build ]]
then
	echo "It seems you didn't run itch-build.sh beforehand. Do you want me to run it ? Choose by entering 1 or 2"
        select yn in "Yes" "No"; do
	  case $yn in
		Yes) break;;
		No) exit 1;;
	  esac
        done
	# Yes was selected
	run ./itch-build.sh
	if [[ ! "$?" -eq 0 ]]
	then
		echo "./itch-build.sh failed. Aborting ./ship-to-itch.sh"
		exit 1
	fi
fi

GAME="hgames/dungeon-mercenary"
USERVERSION="--userversion $VERSION"

# Pushing a folder with an index.html file in there
run ./butler push itch-build/dm $GAME:html $USERVERSION

run ./butler push itch-build/jar $GAME:win,linux,osx $USERVERSION
