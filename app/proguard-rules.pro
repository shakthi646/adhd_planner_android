# ============================================================
# ADHD Planner — R8 / ProGuard rules
# Most libraries (Hilt, Room, Compose, Coroutines, DataStore, Navigation)
# ship consumer rules. The entries below cover edges R8 can't infer
# and aggressively strip metadata to reduce APK size.
# ============================================================

# --- Code & line numbers for crash reporting ----------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- Kotlin ------------------------------------------------
# Discard Kotlin metadata in release: reflection isn't used in app code.
# (Hilt/Room generated code is unaffected — they read metadata at compile time.)
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    static void checkNotNull(java.lang.Object);
    static void checkNotNull(java.lang.Object, java.lang.String);
    static void checkExpressionValueIsNotNull(java.lang.Object, java.lang.String);
    static void checkNotNullExpressionValue(java.lang.Object, java.lang.String);
    static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
    static void checkNotNullParameter(java.lang.Object, java.lang.String);
    static void checkReturnedValueIsNotNull(java.lang.Object, java.lang.String);
    static void checkReturnedValueIsNotNull(java.lang.Object, java.lang.String, java.lang.String);
    static void checkFieldIsNotNull(java.lang.Object, java.lang.String);
    static void checkFieldIsNotNull(java.lang.Object, java.lang.String, java.lang.String);
    static void throwUninitializedPropertyAccessException(java.lang.String);
}

# Strip android.util.Log calls in release.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# --- Coroutines (debug-only probe classes) -----------------
-dontwarn kotlinx.coroutines.debug.**
-dontwarn kotlinx.coroutines.flow.**

# --- AndroidX / Compose ------------------------------------
-dontwarn androidx.compose.**
-keep class androidx.compose.runtime.** { *; }

# --- Hilt --------------------------------------------------
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep,allowobfuscation class * extends androidx.lifecycle.ViewModel

# --- Room --------------------------------------------------
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# --- App entities (used by Room via reflection at runtime) -
-keep class com.ksp.adhdplanner.data.local.entity.** { *; }
-keep class com.ksp.adhdplanner.domain.model.** { *; }

# --- Backup JSON parsing -----------------------------------
-keep class org.json.** { *; }
