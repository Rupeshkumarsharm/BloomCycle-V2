# BloomCycle R8 / ProGuard Configuration (Wave 5: Build-1)
# Keep rules are intentionally minimal and targeted so R8 full mode can shrink,
# optimize, and obfuscate the rest of the application and its dependencies.

# Preserve stack-trace line numbers for crash symbolication via mapping.txt
# without exposing original source filenames.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room: Room.databaseBuilder() reflectively instantiates <DatabaseClass>_Impl
# by appending "_Impl" to the database class name. Keep exact names and constructor.
-keep class com.example.data.BloomDatabase
-keep class com.example.data.BloomDatabase_Impl {
    public <init>();
}

# Navigation Compose & kotlinx.serialization:
# Type-safe @Serializable navigation route objects and CycleDate rely on generated
# serializer() / INSTANCE / $$serializer members accessed via Navigation Compose
# and kotlinx.serialization runtime lookup under R8 full mode.
-keep @kotlinx.serialization.Serializable class com.example.ui.navigation.** {
    public static final ** INSTANCE;
    public kotlinx.serialization.KSerializer serializer();
    *;
}
-keep class com.example.ui.navigation.**$Companion {
    public kotlinx.serialization.KSerializer serializer();
}
-keep class com.example.ui.navigation.**$$serializer {
    *;
}
-keep @kotlinx.serialization.Serializable class com.example.util.CycleDate {
    *;
}
-keep class com.example.util.CycleDate$Companion {
    public kotlinx.serialization.KSerializer serializer();
}
-keep class com.example.util.CycleDate$$serializer {
    *;
}
