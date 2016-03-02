#!/bin/sh
	
# author: smelC

# This script must be placed in the directory where bmfont.com lives

prefix=font-

for i in `seq 6 2 50`
do
	sed "s/fontSize=-20/fontSize=$i/g" Inconsolata-LGC-config.bmfc > config.bmfc
	filename=$prefix$i
	wine bmfont.com -c config.bmfc -o $filename
done

mv $prefix* hgames/com.hgames.gdx/assets/.

prefix=libertinage-

for i in `seq 6 2 50`
do
	sed "s/fontSize=24/fontSize=$i/g" OSP_Libertinage.bmfc > config.bmfc
	filename=$prefix$i
	wine bmfont.com -c config.bmfc -o $filename
done

mv $prefix* hgames/com.hgames.gdx/assets/.

rm config.bmfc
