#!/bin/bash

source common.sh --silent

if [[ -z "$1" ]]; then echo "The jar file to use should be given in argument. Exiting."; exit 1; fi
if [[ ! -e "$1" ]]; then echo "Requested to pass $1 to packr, but this file doesn't exist. Exiting."; exit 1; fi

declare -r PACKR_INPUT="packr-zulu-win64.json"

run ./generate-packr-config.sh $PACKR_INPUT $1 || { echo "Generating packr's config failed. Exiting."; exit 1; }
run java -jar packr.jar $PACKR_INPUT || { echo "Something went wrong when executing packr. Exiting."; exit 1; }

OUT_DIR=`cat $PACKR_INPUT | grep outdir | sed s/'.*:\(.*\)/\1/g' | tr -d ' ' | tr -d '\"'`

echo "Generated Windows executable in $OUT_DIR"

run mv $OUT_DIR dm-$VERSION-windows

echo "zip dm-$VERSION-windows.zip -r dm-$VERSION-windows"
declare -r ZIP="dm-$VERSION-windows.zip"
run zip $ZIP -r dm-$VERSION-windows > /dev/null
run rm -Rf dm-$VERSION-windows
run mv $ZIP $HTML_DIR/$ZIP

echo "Generated $HTML_DIR/$ZIP"
