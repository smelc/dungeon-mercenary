#!/bin/bash

if [[ ! -z "$VERSION" ]]; then SOURCE_ARG="--silent"; fi
source common.sh $SOURCE_ARG

function check_debug() {
	local -r GDX_DEF="com.hgames.gdx.html.dm/src/main/java/com/hgames/gdx/html/dm/GdxDefinition.gwt.xml" 
	if [[ ! -e "$GDX_DEF" ]]; then echo "Expecting $GDX_DEF to exist"; return 1; fi
	local -r DEBUG_VALUE=`grep debug $GDX_DEF | grep value= | sed 's/.*value="\(.*\)".*/\1/g'`
	if [[ "$DEBUG_VALUE" != "FALSE" ]]
	then
		echo "Global.DEBUG is set to $DEBUG_VALUE, while I'm expecting FALSE to release (in $GDX_DEF)."
		echo " Are you sure ? Write 'ok' to continue. Anything else will cancel."
		read INPUT
		if [[ "$INPUT" != "ok" ]]
		then
			echo "Read '$INPUT'. Exiting."
			exit 0
		fi
		echo "Read '$INPUT', continuing."
	fi
}

check_debug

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
