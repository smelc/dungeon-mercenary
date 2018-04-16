#!/bin/bash

source common.sh "--continue"  # Passing continue, coz it was checked before anyway

if [[ -z "$1" ]]; then echo "The jar file to use should be given in argument. Exiting."; exit 1; fi
if [[ ! -e "$1" ]]; then echo "Requested to pass $1 to packr, but this file doesn't exist. Exiting."; exit 1; fi
if [[ -z "$2" ]]; then echo "The platform should be given in second argument. Exiting."; exit 1; fi
if [[ -z "$3" ]]; then echo "The jdk to use should be given in third argument. Exiting."; exit 1; fi

if [[ ! -e "$3" ]]; then echo "Given file doesn't exist: $3. Exiting"; exit 1; fi

declare -r PACKR_INPUT="packr-config-$2.json"

run ./generate-packr-config.sh $PACKR_INPUT $1 $2 $3 || { echo "Generating packr's config failed. Exiting."; exit 1; }
run java -jar packr.jar $PACKR_INPUT || { echo "Something went wrong when executing packr. Exiting."; exit 1; }

OUT_DIR=`cat $PACKR_INPUT | grep output | sed s/'.*:\(.*\)/\1/g' | tr -d ' ' | tr -d '\"'`

echo "Generated $2 executable in $OUT_DIR"

run mv $OUT_DIR dm-$VERSION-$2

echo "zip dm-$VERSION-$2.zip -r dm-$VERSION-$2"
declare -r ZIP="dm-$VERSION-$2.zip"
run zip $ZIP -r dm-$VERSION-$2 > /dev/null
run rm -Rf dm-$VERSION-$2
run mv $ZIP ${HTML_DM_RELEASES_DIR}/$ZIP

echo "Generated ${HTML_DM_RELEASES_DIR}/$ZIP"
