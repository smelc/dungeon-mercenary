#!/bin/bash

function run () {
    echo "$@"
    "$@"
}

# Augment $1 with $2, hereby generating $3

if [[ -z $1  || -z $2 || -z $3 ]]
then
	echo "add-file-to-jar.sh requires three arguments: the jar to augment, the file to add, and the output jar. Exiting."
	exit 1
fi

BUILD_DIR=`echo $RANDOM`
run mkdir $BUILD_DIR
run cp $1 $BUILD_DIR/.
run cp $2 $BUILD_DIR/.
run cd $BUILD_DIR
run unzip `basename $1` > /dev/null
run rm `basename $1`
run zip -r `basename $3` * > /dev/null
run mv `basename $3` ../$3
run cd ..
run rm -Rf $BUILD_DIR

echo "Generated $3"
