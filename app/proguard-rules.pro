# 保留行号，便于崩溃堆栈定位
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses,EnclosingMethod

# Gson 反序列化依赖字段名，以下数据类不可混淆
-keep class com.colindog.mytv.api.** { *; }
-keep class com.colindog.mytv.models.** { *; }
-keep class com.colindog.mytv.requests.** { *; }
-keep class com.colindog.mytv.TV { *; }

# 由框架反射创建的组件
-keep class * extends androidx.leanback.widget.Presenter { *; }
-keep class * extends androidx.fragment.app.Fragment { *; }

# 第三方库可选依赖，缺失时不报警告
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn com.bumptech.glide.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
