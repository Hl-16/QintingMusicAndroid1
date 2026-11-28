# Qinting Music Android

Qinting Music 原生 Android 起始工程（Kotlin + Jetpack Compose + Media3/ExoPlayer）。

## 当前版本
- V0.1.0：深色音乐 UI、中文/英文切换、歌曲列表、分类筛选、搜索、收藏、本地播放器控制骨架、管理员页面预览。
- 示例歌曲仅为界面演示数据，不包含音频文件，也不代表已获得歌曲播放授权。
- 播放器已集成 Media3。正式音源接入时，应将经过授权的 HTTPS 音频地址写入 Track.streamUrl，并补齐播放错误、后台播放、通知栏控制等逻辑。
- 管理员页目前只是预览。正式版必须接入 Supabase Auth，并在数据库端校验管理员角色；不能仅靠客户端隐藏入口实现权限控制。

## 构建要求
- Android Studio（建议最新版）
- JDK 17
- Android SDK Platform 35
- Gradle 8.9（Android Gradle Plugin 8.7.3）

## 构建 APK
在 Android Studio 中选择 **Open**，打开本目录，等待 Gradle Sync 完成，然后选择 **Build > Build Bundle(s) / APK(s) > Build APK(s)**。
APK 通常生成于 `app/build/outputs/apk/debug/app-debug.apk`。

也可以在有 Android SDK 的电脑终端执行：

```bash
gradle assembleDebug
```

## GitHub Actions 自动构建
将工程推送到 GitHub 后，工作流 `.github/workflows/android.yml` 会在 push 或手动触发时构建 debug APK，并将 APK 作为 workflow artifact 上传。

## 下一阶段
1. 配置 Supabase 项目和数据库表。
2. 接入 QQ 邮箱登录（通过 Supabase 邮箱 OTP/密码登录；QQ 邮箱是邮箱地址，不是 QQ OAuth）。
3. 建立服务端管理员角色与 RLS 策略。
4. 接入拥有播放授权的音乐 API/音频源。
5. 完成真实播放、歌词、歌单、用户资料和后台管理。
