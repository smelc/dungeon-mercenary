#!/bin/bash
	
# author: smelC

# This script must be placed in the directory where bmfont.com lives

BMFONT="bmfont64.exe"
WINE="wine64-development"
DEST="../com.hgames.gdx.closed/assets"

function run() {
        echo $@
        $@
}

function do_font() {
        [[ ! -e "log" ]] || { rm "log" }
        for SIZE in `seq 6 2 50`
        do
                sed "s/fontSize=32/fontSize=$i/g" "$1" > config.bmfc
                run $WINE $BMFONT -c config.bmfc -o "$2$SIZE" &>> log
                if [[ "$?" == "0" ]]
                then
                        run mv "${2}*" "$DEST/."
                else
                        echo "some crash happened"
                        exit $?
                fi
        done
        echo "log is of size `wc -c log`"
        rm config.bmfc
}

do_font "arial.bmfc" "arial-"

