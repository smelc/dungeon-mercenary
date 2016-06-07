#!/bin/bash

# This script requires two arguments: 
# 1/ the jar to augment
# 2/ the jar to generate. This one must be a simple filename.

if [[ -z $1 ]]
then
	echo "This script's first argument must be the input jar."
	exit 1
fi

if [[ -z $2 ]]
then
	echo "This script's second argument must be the output jar."
	exit 1
fi

source common.sh

BUILD_DIR=`echo $RANDOM`
run mkdir $BUILD_DIR

for f in `cat LIBGDX_JARS`
do
	if [[ ! -e $f ]]
	then
		echo "I need $f to exist to continue. Exiting."
		exit 1
	fi
	run cp $f $BUILD_DIR/.
	if [[ ! $? -eq "0" ]]
	then
		echo "Copying $f to $BUILD_DIR failed. Exiting."
		exit 1
	fi
done

cp $1 $BUILD_DIR/.

run pushd $BUILD_DIR
# We need to do the libgdx jars first, to be able to remove their MANIFEST.MF file (if any)
for f in `cat ../LIBGDX_JARS`
do
	run unzip `basename $f` > /dev/null
	if [[ ! $? -eq "0" ]]
	then
		echo "Unzipping `basename $f` failed. Exiting."
		exit 1
	fi
	run rm `basename $f`
	if [[ -e "META-INF/MANIFEST.MF" ]]
	then
		echo "Removing `basename $f` MANIFEST.MF file"
		run rm "META-INF/MANIFEST.MF"
	fi
done
run unzip `basename $1`
run rm `basename $1`
run zip -r `basename $2` * > /dev/null
if [[ ! $? -eq "0" ]]
then
	echo "Zipping `basename $2` failed. Exiting."
	exit 1
fi
run mv `basename $2` ../$2
run popd
run rm -Rf $BUILD_DIR

echo "Generated $2"
