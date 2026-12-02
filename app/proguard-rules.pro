# Regras de preservacao para builds release com R8/ProGuard
-keepattributes *Annotation*
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <init>(...);
}
