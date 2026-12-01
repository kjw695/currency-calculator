package com.yourcompany.currencycalculator;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Android 빌드 타입(Debug/Release) 전달 및 최신 Edge-to-Edge 시스템 바 아이콘 테마를 제어하는 플러그인.
 * Android 15/16에서 지원 중단된 setStatusBarColor/setSystemUiVisibility 대신 WindowInsetsControllerCompat만 사용한다.
 */
@CapacitorPlugin(name = "BuildInfo")
public class BuildInfoPlugin extends Plugin {

    @PluginMethod
    public void isDebug(PluginCall call) {
        boolean debuggable = (getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        JSObject ret = new JSObject();
        ret.put("isDebug", debuggable);
        call.resolve(ret);
    }

    /**
     * 라이트/다크 테마에 맞춰 상단 상태바 및 하단 내비게이션 바 아이콘 색상을 전환한다.
     * @param call isLight(boolean): true면 밝은 배경용 어두운 아이콘, false면 어두운 배경용 밝은 아이콘
     */
    @PluginMethod
    public void setSystemBarAppearance(PluginCall call) {
        boolean isLight = Boolean.TRUE.equals(call.getBoolean("isLight", true));
        if (getActivity() == null) {
            call.resolve();
            return;
        }
        getActivity().runOnUiThread(() -> {
            Window window = getActivity().getWindow();
            View decorView = window.getDecorView();
            WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, decorView);
            if (controller != null) {
                controller.setAppearanceLightStatusBars(isLight);
                controller.setAppearanceLightNavigationBars(isLight);
            }
            call.resolve();
        });
    }

    /**
     * WebView의 navigator.vibrate() 제한을 우회하여 Android 네이티브 진동(Vibrator)을 직접 실행한다.
     * @param call duration(int): 진동 시간(ms, 기본값 20)
     */
    @PluginMethod
    public void vibrate(PluginCall call) {
        int duration = call.getInt("duration", 20);
        if (duration <= 0) duration = 20;
        Context ctx = getContext();
        if (ctx == null) {
            call.resolve();
            return;
        }
        try {
            Vibrator vibrator = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vm != null) vibrator = vm.getDefaultVibrator();
            } else {
                vibrator = (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(duration);
                }
            } else if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    View decorView = getActivity().getWindow().getDecorView();
                    decorView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                });
            }
        } catch (Exception ignored) {
        }
        call.resolve();
    }
}
