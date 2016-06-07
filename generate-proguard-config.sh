#!/bin/bash

source common.sh

if [[ -z $1 ]]
then
	echo "This script expects the filename where to write."
	exit 1
fi

if [[ -e $1 ]]
then
	run rm $1
fi

echo "-injars	$DM_JARS_DIR/$MODULAR_JAR" > $1	
echo "-outjars	$DM_JARS_DIR/$MODULAR_OBF_JAR" >> $1	
echo "-libraryjars    <java.home>/lib/rt.jar" >> $1
for f in `cat LIBGDX_JARS`
do
	echo "-libraryjars	$f" >> $1
done
echo "-libraryjars 	SquidLib/junit-4.12.jar" >> $1
echo "-printmapping   proguard-log.txt" >> $1
echo "-keepattributes SourceFile,LineNumberTable" >> $1
echo "-dontoptimize" >> $1
echo "# -whyareyoukeeping class squidpony.examples.DharmaTest" >> $1
echo "# -dontshrink" >> $1
echo "-repackageclasses ''" >> $1
echo "-keep class org.eclipse.** { *; }" >> $1
echo "-keepclasseswithmembers public class com.hgames.gdx.desktop.DesktopLauncher {" >> $1
echo "    public static void main(java.lang.String[]);" >> $1
echo "}" >> $1
echo "-keepclassmembers,allowoptimization enum * {" >> $1
echo "      public static **[] values();" >> $1
echo "      public static ** valueOf(java.lang.String);" >> $1
echo "}" >> $1

echo "Generated $1"
