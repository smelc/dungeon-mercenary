#!/bin/bash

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

EXPECTED_GRADLE_ARGS="-Dorg.gradle.java.home=/usr/lib/jvm/jdk1.7.0_80" # /home/churlin/programmes/jdk1.7.0_79/

if [[ -z "$GRADLE_ARGS" ]]
then
	declare -r GRADLE_ARGS=$EXPECTED_GRADLE_ARGS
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
		echo "STARTING_DEPTH must be set to 1 when releasing, but found: $STARTING_DEPTH. Exiting."
		return 1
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
		echo "ALLOW_COMMAND_MODE is set to $COMMAND_MODE, while I'm expecting FALSE to release. Are you sure ? Write 'ok' to continue. Anything else will cancel."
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
}

check_starting_depth || exit 1
check_gip || exit 1
