package fun.fpa.utils;

/**
 * 玻璃外观设置：磨砂玻璃 / 液体玻璃可切换，存在 CONFIG 里。
 * 切换后调用 Activity.recreate() 生效。
 */
public class GlassStyle {
    /** 磨砂玻璃：BlurView 实时模糊 */
    public static final int FROSTED = 0;
    /** 液体玻璃：LiquidGlassView 透镜折射 */
    public static final int LIQUID = 1;

    private static final String KEY = "glass_style";

    public static int get() {
        return ConfigUtils.readInt(KEY, FROSTED);
    }

    public static void set(int style) {
        ConfigUtils.writeInt(KEY, style);
    }

    public static boolean isLiquid() {
        return get() == LIQUID;
    }
}
