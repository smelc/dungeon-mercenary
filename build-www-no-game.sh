#!/bin/bash

source common.sh

SCREENSHOTS_HTML="www-src/screenshots.html"
echo "<TABLE align=\"center\">" > $SCREENSHOTS_HTML

THUMBNAIL_SZ=384

i=0
j=0
IMAGES_PER_ROW=3

for f in `ls screenshots/website`
do
	if [[ "$i" -eq "$IMAGES_PER_ROW" ]]
	then
		i=0
		echo "</TR>" >> $SCREENSHOTS_HTML
	elif [[ ! $j -eq 0 ]]
	then
		# New line
		echo "" >> $SCREENSHOTS_HTML
	fi

	if [[ "$i" -eq "0" ]]
	then
		echo "<TR>" >> $SCREENSHOTS_HTML
	fi
	echo -n "<TD>" >> $SCREENSHOTS_HTML
	THUMB_f=thumbnail_$f
	run cp screenshots/website/$f $HTML_DIR/images/$f
	run convert screenshots/website/$f -resize $THUMBNAIL_SZx$THUMBNAIL_SZ\> $HTML_DIR/images/$THUMB_f
	echo -n "<a alt=\"Screenshot $j\" href=\"images/$f\"><img alt=\"Thumbnail of screenshot $j\" src=\"images/$THUMB_f\"></a>" >> $SCREENSHOTS_HTML
	echo -n "</TD>" >> $SCREENSHOTS_HTML

	i=$(($i+1))
	j=$(($j+1))
done

echo "" >> $SCREENSHOTS_HTML
echo -e "</TR>\n</TABLE>" >> $SCREENSHOTS_HTML

echo "Generated $SCREENSHOTS_HTML:"
cat $SCREENSHOTS_HTML

run cp www-src/start.html $HTML_DEST
run gpp -DWEBSITE=true -DVERSION=$VERSION -Iwww-src -H www-src/middle.markdown -o www-src/middle.gpp.markdown
run pandoc -o www-src/middle.html www-src/middle.gpp.markdown
run rm www-src/middle.gpp.markdown
echo 'echo "" >> $HTML_DEST'
echo "" >> $HTML_DEST
echo "cat www-src/middle.html >> $HTML_DEST"
cat www-src/middle.html >> $HTML_DEST
echo 'echo "" >> www/index.html'
echo "" >> www/index.html
echo "cat www-src/end.html >> $HTML_DEST"
cat www-src/end.html >> $HTML_DEST

run cp www-src/start.html $HTML_DIR/changelog.html
run pandoc -o www-src/changelog.html www-src/changelog.markdown
echo 'echo "" >> $HTML_DEST'
echo "" >> $HTML_DIR/changelog.html
echo "cat www-src/changelog.html >> $HTML_DIR/changelog.html"
cat www-src/changelog.html >> $HTML_DIR/changelog.html
echo 'echo "" >> www/changelog.html'
echo "" >> www/changelog.html
echo "cat www-src/end.html >> $HTML_DIR/changelog.html"
cat www-src/end.html >> $HTML_DIR/changelog.html
