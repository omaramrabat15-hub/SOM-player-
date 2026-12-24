package com.somplayer.app;
import android.app.Activity;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
public class PlayerActivity extends Activity {
  private static final String[] Q = {"Auto", "4K", "FHD", "HD", "SD"};
  private static final int[] H = {Integer.MAX_VALUE, 2160, 1080, 720, 576};
  private ExoPlayer player;
  private org.json.JSONArray alts;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private final java.util.HashMap<Integer, Integer> altPos = new java.util.HashMap<>();
  private int quality = 0, current = -1, stalls = 0;
  private long firstStall = 0;
  private boolean ready = false, cc = false;
  private Button qualityButton, ccButton;
  private TextView level;
  private final Runnable hideLevel = () -> level.setVisibility(View.GONE);
  private final Runnable lower = this::downgrade;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    setVolumeControlStream(AudioManager.STREAM_MUSIC);
    PlayerView view = new PlayerView(this);
    player = new ExoPlayer.Builder(this).build();
    view.setPlayer(player);
    int sub = getIntent().getIntExtra("sub", 2);
    cc = sub != 0;
    applyText();
    if (sub > 0 && view.getSubtitleView() != null) view.getSubtitleView().setFractionalTextSize(0.04f + 0.015f * (sub - 1));

    LinearLayout bar = new LinearLayout(this);
    bar.setGravity(Gravity.CENTER);
    button(bar, "\uD83D\uDD09", v -> volume(AudioManager.ADJUST_LOWER));
    button(bar, "\uD83D\uDD0A", v -> volume(AudioManager.ADJUST_RAISE));
    button(bar, "\uD83D\uDD05", v -> brightness(-0.1f));
    button(bar, "\uD83D\uDD06", v -> brightness(0.1f));
    LinearLayout bottom = new LinearLayout(this);
    ccButton = button(bottom, "CC \uD83D\uDC42", v -> { cc = !cc; applyText(); if (cc && !hasText()) toast("CC \u2715"); else toast(cc ? "CC \u2713" : "CC OFF"); });
    ccButton.setAlpha(cc ? 1f : 0.5f);
    qualityButton = button(bar, Q[0], v -> setQuality((quality + 1) % Q.length));

    FrameLayout root = new FrameLayout(this);
    root.addView(view);
    root.addView(bar, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));
    float dp = getResources().getDisplayMetrics().density;
    FrameLayout.LayoutParams low = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.RIGHT);
    low.setMargins(0, 0, (int) (16 * dp), (int) (76 * dp));
    root.addView(bottom, low);
    level = new TextView(this);
    level.setTextColor(0xffffffff);
    level.setTextSize(22);
    level.setPadding((int) (20 * dp), (int) (10 * dp), (int) (20 * dp), (int) (10 * dp));
    level.setBackgroundColor(0xcc0a0a0c);
    level.setVisibility(View.GONE);
    root.addView(level, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
    setContentView(root);
    view.setControllerVisibilityListener((PlayerView.ControllerVisibilityListener) v -> { bar.setVisibility(v); bottom.setVisibility(v); });
    gestures(view);

    try {
      org.json.JSONArray urls = new org.json.JSONArray(getIntent().getStringExtra("urls"));
      alts = new org.json.JSONArray(getIntent().getStringExtra("alts"));
      for (int i = 0; i < urls.length(); i++) player.addMediaItem(MediaItem.fromUri(urls.getString(i)));
    } catch (org.json.JSONException e) { finish(); return; }
    player.addListener(new Player.Listener() {
      @Override public void onPlaybackStateChanged(int state) {
        handler.removeCallbacks(lower);
        if (state == Player.STATE_READY) ready = true;
        if (state != Player.STATE_BUFFERING || !player.getPlayWhenReady()) return;
        long now = SystemClock.elapsedRealtime();
        if (ready) {
          if (now - firstStall > 60000) { firstStall = now; stalls = 0; }
          stalls++;
        }
        handler.postDelayed(lower, stalls >= 3 ? 0 : ready ? 5000 : 12000);
      }
      @Override public void onMediaItemTransition(MediaItem item, int reason) {
        int index = player.getCurrentMediaItemIndex();
        if (index == current) return;
        current = index; ready = false; stalls = 0;
        setQuality(0);
      }
      @Override public void onTracksChanged(Tracks tracks) {
        if (!cc) return;
        for (Tracks.Group g : tracks.getGroups()) if (g.getType() == C.TRACK_TYPE_TEXT && g.isSelected()) return;
        if (hasText()) applyText();
      }
      @Override public void onPlayerError(PlaybackException e) {
        if (!nextSource()) toast("Playback error: " + e.getErrorCodeName());
      }
    });
    current = getIntent().getIntExtra("index", 0);
    player.seekTo(current, C.TIME_UNSET);
    player.prepare(); player.play();
  }

  private Button button(LinearLayout bar, String text, View.OnClickListener click) {
    Button button = new Button(this);
    button.setText(text);
    button.setAllCaps(false);
    button.setTextColor(0xffffffff);
    android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
    shape.setColor(0xcc0a0a0c);
    shape.setStroke(2, 0xffb9262f);
    shape.setCornerRadius(40);
    button.setBackground(shape);
    button.setOnClickListener(click);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
    p.setMargins(8, 16, 8, 8);
    bar.addView(button, p);
    return button;
  }
  private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_SHORT).show(); }
  private void volume(int direction) {
    ((AudioManager) getSystemService(AUDIO_SERVICE)).adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI);
  }
  private void brightness(float step) {
    WindowManager.LayoutParams p = getWindow().getAttributes();
    float now = currentBrightness();
    p.screenBrightness = Math.max(0.05f, Math.min(1f, now + step));
    getWindow().setAttributes(p);
    toast("\u2600 " + Math.round(p.screenBrightness * 100) + "%");
  }
  private void applyText() {
    TrackSelectionParameters.Builder p = player.getTrackSelectionParameters().buildUpon()
      .clearOverridesOfType(C.TRACK_TYPE_TEXT).setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !cc);
    if (cc) {
      // pick a subtitle track even when the stream does not mark one as default; prefer the phone's language
      String lang = java.util.Locale.getDefault().getLanguage();
      TrackSelectionOverride pick = null;
      for (Tracks.Group g : player.getCurrentTracks().getGroups()) {
        if (g.getType() != C.TRACK_TYPE_TEXT) continue;
        for (int i = 0; i < g.length; i++) {
          if (!g.isTrackSupported(i)) continue;
          String code = g.getTrackFormat(i).language;
          boolean mine = code != null && code.startsWith(lang);
          if (pick == null || mine) pick = new TrackSelectionOverride(g.getMediaTrackGroup(), i);
        }
      }
      if (pick != null) p.setOverrideForType(pick);
    }
    player.setTrackSelectionParameters(p.build());
    if (ccButton != null) ccButton.setAlpha(cc ? 1f : 0.5f);
  }
  // Slide a finger up or down: right half = volume, left half = brightness. A simple tap shows the controls.
  private void gestures(final PlayerView view) {
    final int slop = ViewConfiguration.get(this).getScaledTouchSlop();
    final AudioManager audio = (AudioManager) getSystemService(AUDIO_SERVICE);
    view.setOnTouchListener(new View.OnTouchListener() {
      private float x, y, start;
      private boolean sliding, moved, right;
      @Override public boolean onTouch(View v, MotionEvent e) {
        switch (e.getActionMasked()) {
          case MotionEvent.ACTION_DOWN:
            x = e.getX(); y = e.getY(); sliding = false; moved = false;
            right = x > v.getWidth() / 2f;
            return true;
          case MotionEvent.ACTION_MOVE: {
            float dx = e.getX() - x, dy = y - e.getY();
            if (!sliding) {
              if (Math.abs(dx) > slop || Math.abs(dy) > slop) moved = true;
              if (Math.abs(dy) <= slop || Math.abs(dy) <= Math.abs(dx)) return true;
              sliding = true; y = e.getY(); dy = 0;
              if (right) start = audio.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
              else start = currentBrightness();
            }
            float value = Math.max(0f, Math.min(1f, start + dy / (v.getHeight() * 0.8f)));
            if (right) {
              audio.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(value * audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)), 0);
              showLevel("\uD83D\uDD0A " + Math.round(value * 100) + "%");
            } else {
              WindowManager.LayoutParams p = getWindow().getAttributes();
              p.screenBrightness = Math.max(0.05f, value);
              getWindow().setAttributes(p);
              showLevel("\u2600 " + Math.round(p.screenBrightness * 100) + "%");
            }
            return true;
          }
          case MotionEvent.ACTION_UP:
            if (!sliding && !moved) v.performClick();
            return true;
          default:
            return true;
        }
      }
    });
  }
  private float currentBrightness() {
    float now = getWindow().getAttributes().screenBrightness;
    if (now >= 0) return now;
    return android.provider.Settings.System.getInt(getContentResolver(), android.provider.Settings.System.SCREEN_BRIGHTNESS, 128) / 255f;
  }
  private void showLevel(String text) {
    level.setText(text);
    level.setVisibility(View.VISIBLE);
    handler.removeCallbacks(hideLevel);
    handler.postDelayed(hideLevel, 900);
  }
  private boolean hasText() {
    for (Tracks.Group g : player.getCurrentTracks().getGroups()) if (g.getType() == C.TRACK_TYPE_TEXT) return true;
    return false;
  }
  private void cap(int height) {
    player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon().setMaxVideoSize(Integer.MAX_VALUE, height).build());
  }
  private void setQuality(int q) {
    quality = q;
    cap(H[q]);
    qualityButton.setText(Q[q]);
  }
  // Stream with several qualities: drop to the next lower one. Otherwise: switch to the lower-quality channel of the same name.
  private void downgrade() {
    Format video = player.getVideoFormat();
    int best = 0;
    if (video != null && video.height > 0)
      for (Tracks.Group g : player.getCurrentTracks().getGroups())
        if (g.getType() == C.TRACK_TYPE_VIDEO)
          for (int i = 0; i < g.length; i++) {
            int height = g.getTrackFormat(i).height;
            if (height < video.height && height > best) best = height;
          }
    stalls = 0;
    if (best > 0) { cap(best); qualityButton.setText(best + "p"); toast("\u2193 " + best + "p"); }
    else nextSource();
  }
  private boolean nextSource() {
    int index = player.getCurrentMediaItemIndex();
    org.json.JSONArray list = alts.optJSONArray(index);
    int pos = altPos.containsKey(index) ? altPos.get(index) : 0;
    if (list == null || pos >= list.length()) return false;
    org.json.JSONObject next = list.optJSONObject(pos);
    altPos.put(index, pos + 1);
    ready = false;
    player.replaceMediaItem(index, MediaItem.fromUri(next.optString("u")));
    player.seekTo(index, C.TIME_UNSET);
    player.prepare(); player.play();
    qualityButton.setText(next.optString("q"));
    toast("\u2193 " + next.optString("q"));
    return true;
  }
  @Override protected void onStop() { super.onStop(); handler.removeCallbacks(lower); if (player != null) player.pause(); }
  @Override protected void onDestroy() { handler.removeCallbacks(lower); if (player != null) player.release(); super.onDestroy(); }
}
