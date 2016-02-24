#!/bin/bash

VERSION=`grep VERSION ./com.hgames.shared/src/com/hgames/shared/Global.java | sed 's/.* = \"\(.*\)\";/\1/'`
echo "Found version: "$VERSION

function run () {
    echo "$@"
    "$@"
}

HTML_DIR=www
HTML_DEST=$HTML_DIR/index.html
DEST_DIR=dm

JAR="com.hgames.gdx.desktop/dm.jar"
OBF_JAR="com.hgames.gdx.desktop/dm-obf.jar"
