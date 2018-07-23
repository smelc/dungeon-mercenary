Since July 2018, fonts are generated with generate-fonts-fontbm.sh
The \*.bmfc files are now useless since bmfont is not used anymore,
but they are kept for reference. Recall that bmfont doesn't use custom ttf
files, but convert *system* fonts. Hence fontbm is better, since it uses
any input ttf file.

generate-fonts.sh is the legacy script for using bmfont
