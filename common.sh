#!/bin/bash

VERSION=`grep VERSION ./com.hgames.core.dm/src/main/java/com/hgames/core/dm/Global.java | sed 's/.* = \"\(.*\)\";/\1/'`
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

declare -r GRADLE_ARGS="-Dorg.gradle.java.home=/home/churlin/programmes/jdk1.7.0_79/"
