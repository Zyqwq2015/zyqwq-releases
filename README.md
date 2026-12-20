# Zyqwq App

使用系统 WebView 访问 https://www.zyqwq.cn/ 。[下载最新版本](https://github.com/Zyqwq2015/zyqwq-releases/releases/latest)

- Windows x64：运行 setup.exe，使用 WebView2。
- Linux x64：为 AppImage 添加执行权限后打开，更新需要安装目录可写。
- Android 8+：使用系统浏览器下载通用 APK，打开文件确认安装。

启动时检查 GitHub Releases 的 latest.json。桌面端确认后下载、验签并安装，Android 由系统校验覆盖安装签名。

桌面开发需安装 Tauri 2 系统依赖与 Rust stable，执行 `npm ci`、`npm run dev`。
Android 使用 Java 17 和 Android SDK 35 / Build Tools 35.0.0，执行 `bash android/build.sh`。
发布前更新 src-tauri/tauri.conf.json 的 version（三段数字，每段 0–999），推送对应 vX.Y.Z 标签。
Actions 需要 TAURI_SIGNING_PRIVATE_KEY、TAURI_SIGNING_PRIVATE_KEY_PASSWORD、APK_KEY（Base64 PKCS12）、APK_PASS。
