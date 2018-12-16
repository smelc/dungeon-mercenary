#!/bin/bash
	
# author: smelC

# This script uses fontbm (https://github.com/vladimirgamalyan/fontbm) lives

CHARS="32-126,160-383,402,506-511,536-539,710-711,713,728-733,894,900-906,908,910-929,931-974,1024-1119,1138-1139,1168-1169,7808-7813,7922-7923,8208-8209,8211-8213,8215-8222,8224-8226,8230,8240,8242-8243,8249-8250,8252,8254,8260,8319,8355-8356,8359,8364,8453,8467,8470,8482,8486,8494,8539-8542,8592-8597,8616,8706,8710,8719,8721-8722,8725,8729-8730,8734-8735,8745,8747,8776,8800-8801,8804-8805,8962,8976,8992-8993,9472,9474,9484,9488,9492,9496,9500,9508,9516,9524,9532,9552-9580,9600,9604,9608,9612,9616,9617-9619,9632-9633,9642-9644,9650,9658,9660,9668,9674-9675,9679,9688-9689,9702,9786-9788,9792,9794,9824,9827,9829-9830,9834-9836,61441-61442,61445,64257-64258"

# FONTFILE="VT323-Regular.ttf"
# OUTPUT_NAME="vt323"

# FONTFILE="OSP_Libertinage/Libertinage.ttf"
# OUTPUT_NAME="libertinage"

function run() {
        echo $@
        $@
}

declare -r MIN_FONT_SIZE=12
declare -r OFFSET="6"
declare -r MAX_FONT_SIZE=60

function do_font() {
        for SIZE in `seq $MIN_FONT_SIZE $OFFSET $MAX_FONT_SIZE`
        do
                echo "./fontbm --font-file $1 --font-size $SIZE --output $2-${SIZE} --chars $CHARS &> /dev/null"
                run ./fontbm --font-file "$1" --font-size $SIZE --output "$2-${SIZE}" --chars "$CHARS" &> /dev/null
                if [[ "$?" == "0" ]]
                then
                        DEST="../com.hgames.gdx.closed/assets/fonts/."
                        [[ -e "$DEST" ]] || mkdir $DEST
                        run mv "${2}*" "$DEST"
                else
                        echo "some crash happened"
                        exit $?
                fi
        done
}

do_font "font_Pix3M_ccby/_bitmap_font____romulus_by_pix3m-d6aokem.ttf" "romulus"
do_font "OSP_Libertinage/Libertinage.ttf" "libertinage-real"
# do_font "Inconsolata-LGC.ttf" "inconsolata"
