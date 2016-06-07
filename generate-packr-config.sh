#!/bin/bash

source common.sh --silent

if [[ -z $1 ]]
then
	echo "This script requires one argument, the file to generate."
fi

if [[ -e $1 ]]
then
	echo "$1 exists. Backuping it"
	run mv $1 $1.bak
fi

echo '{' > $1
echo '    "platform": "windows64",' >> $1
echo '    "jdk": "/home/churlin/PERSONNEL/hgames/zulu8.15.0.1-jdk8.0.92-win_x64.zip",' >> $1
echo '    "executable": "DungeonMercenary",' >> $1
echo '    "classpath": [' >> $1
for f in `cat LIBGDX_JARS`
do
	echo "        \"`pwd`/$f\"," >> $1
done
# No comma after the last one..
echo "        \"`pwd`/$DM_JARS_DIR/$MODULAR_OBF_JAR\"" >> $1
echo '    ],' >> $1
echo '    "mainclass": "com.hgames.gdx.desktop.DesktopLauncher",' >> $1
echo '    "minimizejre": "soft",' >> $1
echo '    "outdir": "packr-build-zulu-windows64"' >> $1
echo '}' >> $1

if [[ -e $1.bak ]]
then
	diff $1 $1.bak
	if [[ ! $? -eq "0" ]]
	then
		echo "There's a difference between the generated packr config and the backed up one. Please review it."
		exit 1
	fi
fi
