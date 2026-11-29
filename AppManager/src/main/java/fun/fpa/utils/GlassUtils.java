package fun.fpa.utils;

import android.app.Dialog;
import android.os.Build;
import android.util.TypedValue;
import android.view.Window;

/**
 * 玻璃外观的小工具：对话框窗口模糊、dp 换算。
 * 跨窗口模糊只在 API 31+ 上可用，不支持的机型静默跳过。
 */
public class GlassUtils {
    /** 对话框窗口模糊半径，官方建议 30dp 左右效果最好，别超 50dp。 */
    private static final float DIALOG_BLUR_RADIUS_DP = 30f;

    /** 给对话框窗口加磨砂背景。 */
    public static void applyDialogBlur(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        applyWindowBlur(dialog.getWindow());
    }

    /** 给任意窗口加磨砂背景（API 31+）。 */
    public static void applyWindowBlur(Window window) {
        if (window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }
        try {
            int radiusPx = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, DIALOG_BLUR_RADIUS_DP,
                    window.getContext().getResources().getDisplayMetrics());
            window.setBackgroundBlurRadius(radiusPx);
        } catch (Throwable ignored) {
            // 部分机型不支持跨窗口模糊，忽略即可
        }
    }

    /** dp 转 px。 */
    public static float dp(Window window, float dp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp,
                window.getContext().getResources().getDisplayMetrics());
    }
}
