#!/bin/bash

source common.sh

if [ -e $JAR ]
then
	echo "$JAR exists, obfuscating it..."
	run java -jar proguard5.2.1/lib/proguard.jar @pgconfig.pro
	run cp $OBF_JAR $HTML_DIR/dm-$VERSION.jar
else
	echo "$JAR does not exit, skipping obfuscation"
fi
