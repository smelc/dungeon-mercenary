#!/bin/bash

source common.sh --silent

# This script launches packr on com.hgames.gdx.desktop/dm-modular-obf.jar

PACKR_INPUT="packr-zulu-win64.json"

echo "./generate-packr-config.sh $PACKR_INPUT"
./generate-packr-config.sh $PACKR_INPUT || { echo "Generating packr's config failed. Exiting."; exit 1; }

if [[ ! -e com.hgames.gdx.desktop/$MODULAR_OBF_JAR ]]
then
	echo "You should generate com.hgames.gdx.desktop/$MODULAR_JAR by launching com.hgames.gdx.desktop/dm-raw.jardesc. Exiting."
	exit 1
fi

echo "java -jar packr.jar $PACKR_INPUT"
java -jar packr.jar $PACKR_INPUT || { echo "Something went wrong when executing packr. Exiting."; exit 1; }

OUT_DIR=`cat $PACKR_INPUT | grep outdir | sed s/'.*:\(.*\)/\1/g' | tr -d ' ' | tr -d '\"'`

echo "Generated Windows executable in $OUT_DIR"

run mv $OUT_DIR dm-$VERSION-windows

run zip dm-$VERSION-windows.zip -r dm-$VERSION-windows > /dev/null
run rm -Rf dm-$VERSION-windows

echo "Generated dm-$VERSION-windows.zip"
