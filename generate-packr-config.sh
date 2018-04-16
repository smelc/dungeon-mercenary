#!/bin/bash

function run() {
        echo "$@"
        $@
}

if [[ -z "$1" ]]; then echo "First argument must be the file to generate."; exit 1; fi
if [[ -z "$2" ]]; then echo "Second argument must be the standalone jar"; exit 1; fi
if [[ -z "$3" ]]; then echo "Third argument must be the platform"; exit 1; fi
if [[ -z "$4" ]]; then echo "Fourth argument must be the filename of the jdk archive to use"; exit 1; fi

if [[ -e "$1" ]]
then
	echo "$1 exists. Backuping it"
	run mv $1 $1.bak
fi

echo '{' > $1
echo "    \"platform\": \"$3\"," >> $1
echo "    \"jdk\": \"/home/churlin/PERSONNEL/hgames/$4\"," >> $1
echo '    "executable": "DungeonMercenary",' >> $1
echo '    "classpath": [' >> $1
echo "        \"`pwd`/$2\"" >> $1
echo '    ],' >> $1
echo '    "removelibs": [' >> $1
echo "        \"`pwd`/$2\"" >> $1
echo '    ],' >> $1
echo '    "mainclass": "com.hgames.gdx.desktop.DesktopLauncher",' >> $1
echo '    "vmargs": ["XmX1G"],' >> $1
echo '    "minimizejre": "soft",' >> $1 # hard crashes wine64 + windows64 (missing XML implementation: java.lang.ClassNotFoundException: com/sun/org/apache/xerces/internal/jaxp/DocumentBuilderFactoryImpl)
echo "    \"output\": \"packr-build-$3\"" >> $1
echo '}' >> $1
