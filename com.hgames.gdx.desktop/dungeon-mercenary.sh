#!/bin/sh

if [ -e dm.jar ]
then 
	echo "java -jar dm.jar"
	java -jar dm.jar
else
	echo "File dm.jar should be next to me. Exiting."
	exit 1
fi
