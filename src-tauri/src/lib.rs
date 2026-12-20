use tauri_plugin_dialog::{DialogExt, MessageDialogButtons};
use tauri_plugin_updater::UpdaterExt;

async fn check(app: tauri::AppHandle) -> Result<(), tauri_plugin_updater::Error> {
    if let Some(update) = app.updater()?.check().await? {
        let accepted = app.dialog()
            .message(format!("发现新版 {}，现在下载并安装？请先保存当前工作。", update.version))
            .buttons(MessageDialogButtons::OkCancel)
            .blocking_show();
        if accepted {
            if let Err(error) = update.download_and_install(|_, _| {}, || {}).await {
                app.dialog().message("更新失败，请检查网络和安装目录权限，或从官网下载新版。").show(|_| {});
                return Err(error);
            }
            app.restart();
        }
    }
    Ok(())
}

pub fn run() {
    tauri::Builder::default()
        .plugin(tauri_plugin_dialog::init())
        .plugin(tauri_plugin_updater::Builder::new().build())
        .setup(|app| {
            let handle = app.handle().clone();
            tauri::async_runtime::spawn(async move {
                if let Err(error) = check(handle).await {
                    eprintln!("检查更新失败: {error}");
                }
            });
            Ok(())
        })
        .run(tauri::generate_context!())
        .expect("运行 zyqwq 客户端失败");
}
