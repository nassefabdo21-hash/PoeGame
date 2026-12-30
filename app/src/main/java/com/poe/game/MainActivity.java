package com.poe.game;
import android.app.Activity;
import android.os.Bundle;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.webkit.WebView;
public class MainActivity extends Activity {
  private WebView web;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    // a controller does not count as touching the screen, so keep it awake
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.getSettings().setMediaPlaybackRequiresUserGesture(false);
    setContentView(web);
    web.loadUrl("file:///android_asset/index.html");
  }
  // same numbering as the web Gamepad API
  private static int button(int code) {
    switch (code) {
      case KeyEvent.KEYCODE_BUTTON_A: return 0;
      case KeyEvent.KEYCODE_BUTTON_B: return 1;
      case KeyEvent.KEYCODE_BUTTON_X: return 2;
      case KeyEvent.KEYCODE_BUTTON_Y: return 3;
      case KeyEvent.KEYCODE_BUTTON_L1: return 4;
      case KeyEvent.KEYCODE_BUTTON_R1: return 5;
      case KeyEvent.KEYCODE_BUTTON_L2: return 6;
      case KeyEvent.KEYCODE_BUTTON_R2: return 7;
      case KeyEvent.KEYCODE_BUTTON_SELECT: return 8;
      case KeyEvent.KEYCODE_BUTTON_START: return 9;
      case KeyEvent.KEYCODE_DPAD_UP: return 12;
      case KeyEvent.KEYCODE_DPAD_DOWN: return 13;
      case KeyEvent.KEYCODE_DPAD_LEFT: return 14;
      case KeyEvent.KEYCODE_DPAD_RIGHT: return 15;
      default: return -1;
    }
  }
  private void js(String code) { web.evaluateJavascript(code, null); }
  @Override public boolean dispatchKeyEvent(KeyEvent e) {
    int i = button(e.getKeyCode());
    boolean pad = e.isFromSource(InputDevice.SOURCE_GAMEPAD) || e.isFromSource(InputDevice.SOURCE_JOYSTICK)
        || e.isFromSource(InputDevice.SOURCE_DPAD);
    if (i < 0 || !pad) return super.dispatchKeyEvent(e);
    if (e.getRepeatCount() == 0) js("window.padButton&&padButton(" + i + "," + (e.getAction() == KeyEvent.ACTION_DOWN) + ")");
    return true;
  }
  @Override public boolean dispatchGenericMotionEvent(MotionEvent e) {
    if (!e.isFromSource(InputDevice.SOURCE_JOYSTICK) || e.getAction() != MotionEvent.ACTION_MOVE)
      return super.dispatchGenericMotionEvent(e);
    // many controllers report the D-pad as a "hat" axis instead of keys
    float x = e.getAxisValue(MotionEvent.AXIS_X), y = e.getAxisValue(MotionEvent.AXIS_Y);
    if (Math.hypot(x, y) <= 0.22) { x = e.getAxisValue(MotionEvent.AXIS_HAT_X); y = e.getAxisValue(MotionEvent.AXIS_HAT_Y); }
    float rt = Math.max(e.getAxisValue(MotionEvent.AXIS_RTRIGGER), e.getAxisValue(MotionEvent.AXIS_GAS));
    // right stick turns the camera
    float cx = e.getAxisValue(MotionEvent.AXIS_Z), cy = e.getAxisValue(MotionEvent.AXIS_RZ);
    js("window.padAxes&&padAxes(" + x + "," + y + "," + rt + "," + cx + "," + cy + ")");
    return true;
  }
  @Override protected void onPause() { js("window.padAxes&&padAxes(0,0,0)"); super.onPause(); web.onPause(); web.pauseTimers(); }
  @Override protected void onResume() { super.onResume(); web.onResume(); web.resumeTimers(); }
}
