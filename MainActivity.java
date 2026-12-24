package com.somplayer.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
public class MainActivity extends Activity {
  private WebView web;
  @Override public void onBackPressed() { web.evaluateJavascript("back()", null); }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    final WebView w = new WebView(this);
    web = w;
    w.addJavascriptInterface(new Object() { @android.webkit.JavascriptInterface public void exit() { finish(); }
      @android.webkit.JavascriptInterface public void copy(String text) {
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
          .setPrimaryClip(android.content.ClipData.newPlainText("Som Player", text)); }
      @android.webkit.JavascriptInterface public void play(String urls, int index, boolean external, int sub, String alts) {
        if (external) {
          try {
            android.net.Uri u = android.net.Uri.parse(new org.json.JSONArray(urls).getString(index));
            startActivity(android.content.Intent.createChooser(new android.content.Intent(android.content.Intent.ACTION_VIEW).setDataAndType(u, "video/*"), "Som Player"));
            return;
          } catch (Exception e) { /* fall back to the built-in player */ }
        }
        startActivity(new android.content.Intent(MainActivity.this, PlayerActivity.class).putExtra("urls", urls).putExtra("index", index).putExtra("sub", sub).putExtra("alts", alts)); }
      @android.webkit.JavascriptInterface public void load(final String url) { new Thread(() -> {
        String text = "";
        try {
          java.net.URLConnection c = new java.net.URL(url).openConnection();
          c.setConnectTimeout(15000); c.setReadTimeout(30000);
          java.util.Scanner in = new java.util.Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A");
          text = in.hasNext() ? in.next() : ""; in.close();
        } catch (Exception e) { text = ""; }
        final String js = "m3u(" + org.json.JSONObject.quote(text) + ")";
        runOnUiThread(() -> w.evaluateJavascript(js, null));
      }).start(); }
    }, "Android");
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.getSettings().setMediaPlaybackRequiresUserGesture(false);
    w.getSettings().setMixedContentMode(0);
    w.setWebChromeClient(new android.webkit.WebChromeClient());
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
  }
}
