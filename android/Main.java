package cn.zyqwq.app;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
import java.net.*;
import java.util.Scanner;
import org.json.JSONObject;

public class Main extends Activity {
    private static final String RELEASES = "https://github.com/Zyqwq2015/zyqwq-releases/releases/";
    private WebView web;
    private ValueCallback<Uri[]> chooser;

    private void browse(Uri uri) {
        if (!"https".equals(uri.getScheme()) && !"http".equals(uri.getScheme())) return;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "未找到浏览器", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView w, WebResourceRequest req) {
                Uri url = req.getUrl();
                if (!req.isForMainFrame() || ("https".equals(url.getScheme()) &&
                    "www.zyqwq.cn".equals(url.getHost()))) return false;
                browse(url);
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> result, FileChooserParams params) {
                if (chooser != null) chooser.onReceiveValue(null);
                chooser = result;
                try {
                    startActivityForResult(params.createIntent(), 1);
                    return true;
                } catch (ActivityNotFoundException e) {
                    chooser = null;
                    return false;
                }
            }
        });
        web.setDownloadListener((url, ua, disposition, mime, size) -> browse(Uri.parse(url)));
        if (state == null || web.restoreState(state) == null) web.loadUrl("https://www.zyqwq.cn/");
        new Thread(this::checkUpdate).start();
    }

    private void checkUpdate() {
        try {
            URLConnection conn = new URL(RELEASES + "latest/download/latest.json").openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            try (Scanner s = new Scanner(conn.getInputStream(), "UTF-8")) {
                String version = new JSONObject(s.useDelimiter("\\A").next()).getString("version");
                if (!version.matches("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}")) return;
                int code = 0;
                for (String part : version.split("\\.")) code = code * 1000 + Integer.parseInt(part);
                if (code <= getPackageManager().getPackageInfo(getPackageName(), 0).versionCode) return;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    new AlertDialog.Builder(this).setTitle("发现新版本 " + version)
                        .setMessage("在浏览器下载 APK 后，打开文件确认安装。")
                        .setNegativeButton("稍后", null)
                        .setPositiveButton("下载", (dialog, which) ->
                            browse(Uri.parse(RELEASES + "download/v" + version + "/zyqwq-universal.apk")))
                        .show();
                });
            }
        } catch (Exception e) {
            android.util.Log.w("Zyqwq", "检查更新失败", e);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 1 && chooser != null) {
            chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
            chooser = null;
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        web.saveState(state);
        super.onSaveInstanceState(state);
    }

    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
