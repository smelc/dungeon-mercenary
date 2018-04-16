#!/bin/bash

for ARG in $@
do
        if [[ "$ARG" == "--continue" ]]
        then
                CONTINUE="true"
        fi
done

declare -r GLOBAL_SOURCE="com.hgames.core/src/main/java/com/hgames/core/Global.java"
if [[ ! -e "$GLOBAL_SOURCE" ]]
then
        echo "$GLOBAL_SOURCE should exist. Exiting."
        exit 1
fi
VERSION=`grep VERSION $GLOBAL_SOURCE | sed 's/.* = \"\(.*\)\";/\1/'`
if [[ "$?" != "0" ]]
then
	echo "Could not find VERSION ($?). Exiting."
	exit 1
fi
if [[ -z "$SHOWN_VERSION" ]]
then
	echo "Found version: "$VERSION
        export SHOWN_VERSION="true"
fi

function run () {
    echo "$@"
    "$@"
}

HTML_DIR=www
HTML_DM_RELEASES_DIR="www/releases/dm"
[[ -e "$HTML_DM_RELEASES_DIR" ]] || { echo "Creating $HTML_DM_RELEASES_DIR"; mkdir "$HTML_DM_RELEASES_DIR"; }
HTML_DEST=$HTML_DIR/index.html
DEST_DIR=dm

EXPECTED_GRADLE_ARGS="-Dorg.gradle.java.home=/usr/lib/jvm/jdk1.7.0_80" # /home/churlin/programmes/jdk1.7.0_79/

if [[ -z "$GRADLE_ARGS" ]]
then
	echo "export GRADLE_ARGS=$EXPECTED_GRADLE_ARGS"
	export GRADLE_ARGS=$EXPECTED_GRADLE_ARGS
elif [[ "$GRADLE_ARGS" != "$EXPECTED_GRADLE_ARGS" ]]
then
	echo "Expected GRADLE_ARGS to be $EXPECTED_GRADLE_ARGS but found $GRADLE_ARGS"
	exit 1
fi

function check_starting_depth() {
	local -r LEVEL="com.hgames.core/src/main/java/com/hgames/core/level/Level.java"
	if [[ ! -e "$LEVEL" ]]; then echo "Expecting $LEVEL to exist. Exiting."; return 1; fi
	local -r STARTING_DEPTH=`grep 'STARTING_DEPTH =' $LEVEL | sed 's/.*STARTING_DEPTH = //g' | tr -d ';'`
	if [[ "$STARTING_DEPTH" != "1" ]]
	then
                if [[ "$CONTINUE" == "true" ]]
                then
                        echo "STARTING_DEPTH is $STARTING_DEPTH instead of 1, but ignoring because --continue was specified"
                else
                        echo "STARTING_DEPTH must be set to 1 when releasing, but found: $STARTING_DEPTH. Exiting."
                        return 1
                fi
	fi
}

function check_gip() {
        if [[ "$COMMAND_MODE_OK" == "true" ]]
        then
                return 0
        fi

	local -r GIP="com.hgames.gdx.closed/src/main/java/com/hgames/gdx/closed/input/GameInputProcessor.java"
	if [[ ! -e "$GIP" ]]; then echo "Expecting $GIP to exist. Exiting."; return 1; fi
	local -r COMMAND_MODE=`grep ALLOW_COMMAND_MODE "$GIP" | grep = | sed 's/.*= Boolean.\(.*\);/\1/'`
	if [[ "$COMMAND_MODE" != "FALSE" ]]
	then
                if [[ "$CONTINUE" == "true" ]]
                then
                        echo "ALLOW_COMMAND_MODE is $COMMAND_MODE instead of FALSE, but ignoring because --continue was specified"
                else
                        echo "ALLOW_COMMAND_MODE is set to $COMMAND_MODE, while I'm expecting FALSE to release. Are you sure ? Write 'ok' to continue. Anything else will cancel. Next time, use --continue to automatically continue."
                        read INPUT
                        if [[ "$INPUT" != "ok" ]]
                        then
                                echo "Read '$INPUT'. Exiting."
                                exit 0
                        fi
                        echo "Read '$INPUT', continuing."
                        # To avoid asking again
                        export COMMAND_MODE_OK="true"
                fi
	fi
}

function check_debug() {
	local -r GDX_DEF="com.hgames.gdx.html/src/main/java/com/hgames/gdx/html/GdxDefinition.gwt.xml" 
	if [[ ! -e "$GDX_DEF" ]]; then echo "Expecting $GDX_DEF to exist"; return 1; fi
	local -r DEBUG_VALUE=`grep debug $GDX_DEF | grep value= | sed 's/.*value="\(.*\)".*/\1/g'`
	if [[ "$DEBUG_VALUE" != "FALSE" ]]
	then
                if [[ "$CONTINUE" == "true" ]]
                then
                        echo "Global.DEBUG is set to $DEBUG_VALUE, while expecting FALSE; but ignoring because --continue is specified."
                else
                        echo "Global.DEBUG is set to $DEBUG_VALUE, while I'm expecting FALSE to release (in $GDX_DEF)."
                        echo " Are you sure ? Write 'ok' to continue. Anything else will cancel. Next time, use --continue to automatically continue."
                        read INPUT
                        if [[ "$INPUT" != "ok" ]]
                        then
                                echo "Read '$INPUT'. Exiting."
                                exit 0
                        fi
                        echo "Read '$INPUT', continuing."
                fi
	fi
}

check_starting_depth || exit 1
check_gip || exit 1
check_debug || exit 1
