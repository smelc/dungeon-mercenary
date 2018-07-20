#!/bin/bash
	
# author: smelC

# This script must be placed in the directory where bmfont.com lives

prefix=font-
BMFONT="bmfont64.exe"
WINE="wine64-development"
DEST="com.hgames.gdx.closed/assets"

function run() {
        echo $@
        $@
}

# for i in `seq 6 2 50`
# do
	# sed "s/fontSize=-20/fontSize=$i/g" Inconsolata-LGC-config.bmfc > config.bmfc
	# filename=$prefix$i
	# wine bmfont.com -c config.bmfc -o $filename
# done

# mv $prefix* hgames/com.hgames.gdx/assets/.

prefix=libertinage-

for i in `seq 6 2 50`
do
	sed "s/fontSize=32/fontSize=$i/g" "fonts/OSP_Libertinage.bmfc" > config.bmfc
	filename=$prefix$i
	run $WINE $BMFONT -c config.bmfc -o $filename
done

mv $prefix* "${DEST}/".

prefix=vt323-

for i in `seq 6 2 50`
do
	sed "s/fontSize=32/fontSize=$i/g" "fonts/vt323-regular.bmfc" > config.bmfc
	filename=$prefix$i
	run $WINE $BMFONT -c config.bmfc -o $filename
done

mv $prefix* "${DEST}/".

rm config.bmfc
