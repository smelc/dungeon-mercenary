#!/bin/bash

VERSION=`grep VERSION ./com.hgames.core.dm/src/main/java/com/hgames/core/dm/Global.java | sed 's/.* = \"\(.*\)\";/\1/'`
if [[ "$?" != "0" ]]
then
	echo "Could not find VERSION ($?). Exiting."
	exit 1
fi
if [[ $1 != "--silent" ]]
then
	echo "Found version: "$VERSION
fi

function run () {
    echo "$@"
    "$@"
}

HTML_DIR=www
HTML_DEST=$HTML_DIR/index.html
DEST_DIR=dm

EXPECTED_GRADLE_ARGS="-Dorg.gradle.java.home=/home/churlin/programmes/jdk1.7.0_79/"

if [[ -z "$GRADLE_ARGS" ]]
then
	declare -r GRADLE_ARGS=$EXPECTED_GRADLE_ARGS
elif [[ "$GRADLE_ARGS" != "$EXPECTED_GRADLE_ARGS" ]]
then
	echo "Expected GRADLE_ARGS to be $EXPECTED_GRADLE_ARGS but found $GRADLE_ARGS"
	exit 1
fi
