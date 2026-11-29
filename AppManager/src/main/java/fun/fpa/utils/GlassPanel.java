package fun.fpa.utils;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Outline;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.liquidglass.LiquidGlassView;

import eightbitlab.com.blurview.BlurTarget;
import eightbitlab.com.blurview.BlurView;
import fun.fpa.R;

/**
 * 玻璃卡片容器：内容放里面，背景按设置自动渲染。
 * 磨砂模式：BlurView 实时模糊背后内容；
 * 液体模式：LiquidGlassView 透镜折射 + 边缘高光。
 * 找不到模糊目标或库不可用时，退回半透明圆角背景，保证不崩。
 */
public class GlassPanel extends FrameLayout {
    private float cornerRadiusPx;
    private View glassLayer;

    public GlassPanel(@NonNull Context context) {
        super(context);
        init(context, null);
    }

    public GlassPanel(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        float radiusPx = dpToPx(context, 24f);
        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.GlassPanel);
            radiusPx = a.getDimension(R.styleable.GlassPanel_glassCornerRadius, radiusPx);
            a.recycle();
        }
        cornerRadiusPx = radiusPx;
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadiusPx);
            }
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        applyGlass();
    }

    /** 按当前设置重建玻璃背景层。 */
    public void applyGlass() {
        if (glassLayer != null) {
            removeView(glassLayer);
            glassLayer = null;
        }
        setBackground(null);
        if (GlassStyle.isLiquid()) {
            applyLiquidGlass();
        } else {
            applyFrostedGlass();
        }
    }

    private void applyFrostedGlass() {
        BlurTarget target = findBlurTarget();
        if (target == null) {
            setFallbackBackground();
            return;
        }
        try {
            BlurView blurView = new BlurView(getContext());
            blurView.setLayoutParams(new LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            blurView.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_glass_rounded));
            blurView.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            blurView.setClipToOutline(true);
            blurView.setupWith(target)
                    .setBlurRadius(20f)
                    .setOverlayColor(ContextCompat.getColor(getContext(), R.color.glass_frosted_overlay));
            addView(blurView, 0);
            glassLayer = blurView;
        } catch (Throwable ignored) {
            setFallbackBackground();
        }
    }

    private void applyLiquidGlass() {
        try {
            LiquidGlassView glass = new LiquidGlassView(getContext());
            glass.setLayoutParams(new LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            glass.setCornerRadius(cornerRadiusPx);
            // 背景会动（列表滚动）时必须开，否则玻璃里的画面会定格
            glass.setEnableDynamicBackground(true);
            glass.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.bg_glass_rounded));
            glass.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            glass.setClipToOutline(true);
            addView(glass, 0);
            glassLayer = glass;
        } catch (Throwable ignored) {
            setFallbackBackground();
        }
    }

    /** 退回半透明圆角背景：磨砂/液体都不可用时用。 */
    private void setFallbackBackground() {
        setBackground(ContextCompat.getDrawable(getContext(),
                GlassStyle.isLiquid() ? R.drawable.bg_glass_liquid_fallback : R.drawable.bg_glass_frosted_fallback));
    }

    /** 在根视图里找 BlurTarget（activity_main.xml 里包住主内容的那层）。 */
    private BlurTarget findBlurTarget() {
        try {
            View root = getRootView();
            if (root == null) {
                return null;
            }
            View target = root.findViewById(R.id.blur_target);
            return target instanceof BlurTarget ? (BlurTarget) target : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static float dpToPx(Context context, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                context.getResources().getDisplayMetrics());
    }
}
