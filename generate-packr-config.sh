#!/bin/bash

source common.sh --silent

if [[ -z $1 ]]; then echo "First argument must be the file to generate."; exit 1; fi
if [[ -z $2 ]]; then echo "Second argument must be the standalone jar"; exit 1; fi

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
echo "        \"`pwd`/$2\"" >> $1
echo '    ],' >> $1
echo '    "mainclass": "com.hgames.gdx.desktop.dm.DesktopLauncher",' >> $1
echo '    "minimizejre": "soft",' >> $1
echo '    "outdir": "packr-build-zulu-windows64"' >> $1
echo '}' >> $1

if [[ -e $1.bak ]]
then
	run diff $1 $1.bak
	if [[ ! $? -eq "0" ]]
	then
		echo "There's a difference between the generated packr config and the backed up one. Please review it."
		exit 1
	fi
fi
