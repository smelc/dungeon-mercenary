#!/bin/bash

source common.sh

run cp www-src/start.html $HTML_DEST
run gpp -DWEBSITE=true -DVERSION=$VERSION -H www-src/middle.markdown -o www-src/middle.gpp.markdown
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
