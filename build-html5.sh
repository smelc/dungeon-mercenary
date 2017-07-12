#!/bin/bash

if [[ ! -z "$VERSION" ]]; then SOURCE_ARG="--silent"; fi
source common.sh $SOURCE_ARG

if [[ -e "$HTML_DIR/$DEST_DIR" ]]; then run rm "$HTML_DIR/$DEST_DIR" -Rf; fi

run cd com.hgames.gdx.html.dm
run ./pack.sh || { echo "Compilation to Gwt failed ($?). Exiting."; exit 1; }
run cd -

run cp com.hgames.gdx.html.dm/pack -R $HTML_DIR
run mv $HTML_DIR/pack $HTML_DIR/$DEST_DIR

declare -r KBUILD="kongregate-build"
if [[ -e "$KBUILD" ]]; then run rm -Rf "$KBUILD"; fi

run cp -R $HTML_DIR/$DEST_DIR $KBUILD
run rm $KBUILD/index.html

run cd $KBUILD
declare -r KONGREGATE_ZIP="dm-kongregate.zip"
run zip -r "$KONGREGATE_ZIP" *
run cd -

run mv "$KBUILD/$KONGREGATE_ZIP" .
run rm -Rf $KBUILD
run mkdir $KBUILD
run mv "$KONGREGATE_ZIP" $KBUILD/.
run cp com.hgames.gdx.html.dm/war/index-kongregate.html $KBUILD/index.html
echo "Kongregate version generated in directory $KBUILD"
