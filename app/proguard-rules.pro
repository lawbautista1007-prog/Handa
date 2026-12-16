# Room, Hilt and WorkManager ship consumer rules. Add project-specific rules below.
# Firestore DTOs are populated via reflection: keep them (Week 11-12).
-keep class com.teamname.handa.data.remote.dto.** { *; }
-keepattributes Signature, *Annotation*
