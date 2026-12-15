# PicPick Android 移植版

## 本地构建

需要 JDK 17、Android SDK（API 35）和 Gradle 8.9。

```bash
cd PicPickAndroid
gradle assembleDebug
```

APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`。

## GitHub Actions

推送到 `picpick-android-port` 分支后，工作流会自动构建 Debug APK，并发布名为 `PicPick-Android-debug` 的构建产物。