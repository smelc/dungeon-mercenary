#!/bin/bash

source common.sh --silent

if [[ -e "$HTML_DIR/$DEST_DIR" ]]; then run rm "$HTML_DIR/$DEST_DIR" -Rf; fi

run cd com.hgames.gdx.html.dm
run ./pack.sh || { echo "Compilation to Gwt failed ($?). Exiting."; exit 1; }
run cd -

run cp com.hgames.gdx.html.dm/pack -R $HTML_DIR
run mv $HTML_DIR/pack $HTML_DIR/$DEST_DIR

declare -r KBUILD="kongregate-build"
if [[ -e "$KBUILD" ]]; then run rm -Rf "$KBUILD"; fi

run cp -R $HTML_DIR/$DEST_DIR $KBUILD
run cp com.hgames.gdx.html.dm/war/index-kongregate.html $KBUILD/index.html
echo "Kongregate version generated in directory $KBUILD"
