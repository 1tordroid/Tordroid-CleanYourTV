# Shrink and optimise. Upstream's classes keep their names: the size win comes from dropping unused AndroidX code,
# and readable stack traces matter in a sideloaded app where crash reports arrive as screenshots.
-keepnames class com.gathin.** { *; }
-keepattributes SourceFile,LineNumberTable

# Tordroid-CleanYourTV: everything else (the fork's own com.tordroid code and the libraries) is renamed and flattened
# into one package, so the fork's checks are harder to find and patch out. Manifest components keep their names.
-repackageclasses 'a'
-allowaccessmodification

# Tordroid-CleanYourTV: no messages to the TV's log from the released app.
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}
