# Keep Kotlinx Serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class de.beatzofmelody.app.data.model.**$$serializer { *; }
-keepclassmembers class de.beatzofmelody.app.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class de.beatzofmelody.app.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
