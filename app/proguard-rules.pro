# Room, Hilt and WorkManager ship consumer rules. Add project-specific rules below.
# Firestore DTOs are populated via reflection: keep them (Week 11-12).
-keep class com.teamname.handa.data.remote.dto.** { *; }
-keepattributes Signature, *Annotation*

# Firestore DTOs (UserDto, ...) are read/written by reflection: keep them and their constructors.
-keepclassmembers class com.teamname.handa.data.remote.dto.** { <init>(...); }
# Enums are parsed from server strings via entries/valueOf-style lookups.
-keepclassmembers enum com.teamname.handa.domain.model.** { *; }
