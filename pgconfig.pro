-injars		com.hgames.gdx.desktop/dm.jar
-outjars	com.hgames.gdx.desktop/dm-obf.jar
-libraryjars    <java.home>/lib/rt.jar
-libraryjars	com.hgames.gdx.desktop/gdx-backend-lwjgl-natives.jar
-libraryjars	com.hgames.gdx.desktop/gdx-backend-lwjgl.jar
-libraryjars	com.hgames.gdx.desktop/gdx-natives.jar
# -libraryjars	com.hgames.gdx.desktop/jar-in-jar-loader.zip
-libraryjars	com.hgames.gdx/gdx.jar
-libraryjars 	SquidLib/junit-4.12.jar
-printmapping   proguard-log.txt
-keepattributes SourceFile,LineNumberTable
-dontoptimize
# -whyareyoukeeping class squidpony.examples.DharmaTest
# -dontshrink
-repackageclasses ''
-keep class org.eclipse.** { *; }
-keepclasseswithmembers public class com.hgames.gdx.desktop.DesktopLauncher {
    public static void main(java.lang.String[]);
}
-keepclassmembers,allowoptimization enum * {
      public static **[] values();
      public static ** valueOf(java.lang.String);
}
