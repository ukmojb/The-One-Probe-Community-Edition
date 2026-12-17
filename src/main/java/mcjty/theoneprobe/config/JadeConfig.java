package mcjty.theoneprobe.config;

import mcjty.theoneprobe.api.TextStyleClass;
import net.minecraftforge.common.config.Configuration;

import java.util.EnumMap;
import java.util.Map;

import static mcjty.theoneprobe.config.Config.CATEGORY_JADE;

public final class JadeConfig {
    private enum Palette {
        CUSTOM(0, 0, 0, 0, 0),
        DARK(0xff242424, 0xff191919, 0xff383838, 0xff505050, 0xff121212),
        WAILA(0xff100010, 0xff100010, 0xff5000ff, 0xff28007f, 0xff100010),
        TOP(0xff006699, 0xff004466, 0xff999999, 0xff777777, 0xff303030),
        CREATE(0xff322921, 0xff1e1916, 0xffd6ac65, 0xff926339, 0xff19130f);

        final int fill, fillEnd, border, borderEnd, outline;

        Palette(int fill, int fillEnd, int border, int borderEnd, int outline) {
            this.fill = fill;
            this.fillEnd = fillEnd;
            this.border = border;
            this.borderEnd = borderEnd;
            this.outline = outline;
        }
    }

    public enum IconMode { TOP, CENTERED, INLINE, HIDE }
    public enum DisplayMode { TOGGLE, HOLD_KEY, LITE }
    public enum BreakMode { OFF, BOTTOM, TOP, BAR, TEXT }

    public final int cornerRadius, borderWidth, outlineWidth, paddingX, paddingY;
    public final int backgroundColor, borderColor, outlineColor, backgroundEndColor, borderEndColor;
    public final float opacity, backgroundOpacity, borderOpacity;
    public final float overlayPosX, overlayPosY, overlayAnchorX, overlayAnchorY, overlayScale, autoScaleThreshold;
    public final int offsetX, offsetY;
    public final boolean flipMainHand, animation, resizeAnimation, fadeAnimation;
    public final float fadeSpeed, resizeSpeed;
    public final boolean textShadow;
    public final int textColor, itemAmountColor, progressBackgroundColor, progressBorderColor;
    public final float textBackgroundOpacity;
    public final BreakMode breakProgress;
    public final BreakProgressConfig breakStyle;
    public final int breakProgressColor, breakProgressThickness, breakProgressTrackColor;
    public final boolean displayTooltip;
    public final DisplayMode displayMode;
    public final IconMode iconMode;
    public final int iconSpacing;
    public final float iconScale;
    public final String autoWrapMode;
    public final float autoWrapColumnHeight;
    public final int autoScrollMaxElements;
    final Map<TextStyleClass, String> textStyles = new EnumMap<>(TextStyleClass.class);

    JadeConfig(Configuration cfg) {
        cfg.setCategoryComment(CATEGORY_JADE, "These settings apply only when client.DisplayTheme=JADE. Use RRGGBB or AARRGGBB colors with an optional # or 0x prefix. Sizes are in GUI pixels.");
        cornerRadius = cfg.getInt("cornerRadius", CATEGORY_JADE, 4, 0, 48, "Corner radius. Set to 0 for square corners.");
        borderWidth = cfg.getInt("borderWidth", CATEGORY_JADE, 1, 0, 12, "Border width. Set to 0 to hide the border.");
        outlineWidth = cfg.getInt("outlineWidth", CATEGORY_JADE, 1, 0, 12, "Outer outline width. Set to 0 to hide the outline.");
        paddingX = cfg.getInt("paddingX", CATEGORY_JADE, 3, 0, 32, "Horizontal padding inside the overlay.");
        paddingY = cfg.getInt("paddingY", CATEGORY_JADE, 3, 0, 32, "Vertical padding inside the overlay.");
        Palette palette = Config.option(cfg, CATEGORY_JADE, "activeTheme", Palette.CUSTOM, "Overlay palette. Select CUSTOM to use the colors and gradient settings below.", Palette.values());
        int fill = color(cfg, "backgroundColor", "242424", "Custom background color.");
        int border = color(cfg, "borderColor", "383838", "Custom border color.");
        int outline = color(cfg, "outlineColor", "121212", "Custom outline color.");
        boolean gradient = cfg.getBoolean("gradient", CATEGORY_JADE, false, "Apply a vertical gradient to the custom background and border.");
        int backgroundEnd = color(cfg, "backgroundEndColor", "151515", "Background color at the bottom of the gradient.");
        int borderEnd = color(cfg, "borderEndColor", "606060", "Border color at the bottom of the gradient.");
        boolean custom = palette == Palette.CUSTOM;
        backgroundColor = custom ? fill : palette.fill;
        borderColor = custom ? border : palette.border;
        outlineColor = custom ? outline : palette.outline;
        backgroundEndColor = custom ? (gradient ? backgroundEnd : fill) : palette.fillEnd;
        borderEndColor = custom ? (gradient ? borderEnd : border) : palette.borderEnd;
        opacity = fraction(cfg, "opacity", 0.7f, "Panel opacity from 0 (transparent) to 1 (opaque). Text and icons keep their own opacity.");
        backgroundOpacity = fraction(cfg, "backgroundOpacity", 1, "Background opacity multiplier applied to the panel opacity.");
        borderOpacity = fraction(cfg, "borderOpacity", 1, "Border and outline opacity multiplier applied to the panel opacity.");

        overlayPosX = fraction(cfg, "overlayPosX", 0.5f, "Horizontal screen position. Use 0 for left, 0.5 for center, or 1 for right.");
        overlayPosY = fraction(cfg, "overlayPosY", 0, "Vertical screen position. Use 0 for top, 0.5 for center, or 1 for bottom.");
        overlayAnchorX = fraction(cfg, "overlayAnchorX", 0.5f, "Horizontal anchor on the overlay. Use 0 for left, 0.5 for center, or 1 for right.");
        overlayAnchorY = fraction(cfg, "overlayAnchorY", 0, "Vertical anchor on the overlay. Use 0 for top, 0.5 for center, or 1 for bottom.");
        offsetX = cfg.getInt("offsetX", CATEGORY_JADE, 0, -10000, 10000, "Horizontal offset. Positive values move the overlay to the right.");
        offsetY = cfg.getInt("offsetY", CATEGORY_JADE, 5, -10000, 10000, "Vertical offset. Positive values move the overlay down.");
        flipMainHand = cfg.getBoolean("flipMainHand", CATEGORY_JADE, false, "Mirror the horizontal position when the main hand is set to left.");
        overlayScale = Config.number(cfg, CATEGORY_JADE, "overlayScale", 1, 0.2f, 2.5f, "Overlay scale. Values above 1 enlarge the overlay.");
        autoScaleThreshold = fraction(cfg, "autoScaleThreshold", 0.4f, "Shrink the overlay when it exceeds this fraction of the screen height. Set to 0 to shrink only when it would extend beyond the screen.");
        autoWrapMode = Config.loadAutoWrapMode(cfg, CATEGORY_JADE);
        autoWrapColumnHeight = Config.number(cfg, CATEGORY_JADE, "autoWrapColumnHeight", 0.6f, 0.1f, 1, "Target column height as a fraction of the screen height when wrapping.");
        autoScrollMaxElements = cfg.getInt("autoScrollMaxElements", CATEGORY_JADE, 6, 1, 100, "Maximum number of body elements visible at once in scrolling mode.");

        animation = cfg.getBoolean("animation", CATEGORY_JADE, true, "Enable overlay animations.");
        resizeAnimation = cfg.getBoolean("boxResizeAnimation", CATEGORY_JADE, true, "Animate changes to the position and size of the overlay.");
        fadeAnimation = cfg.getBoolean("overlayFadeAnimation", CATEGORY_JADE, true, "Fade the overlay in and out.");
        fadeSpeed = Config.number(cfg, CATEGORY_JADE, "overlayFadeSpeed", 0.6f, 0.1f, 5, "Change in opacity per client tick during fades.");
        resizeSpeed = Config.number(cfg, CATEGORY_JADE, "resizeSpeed", 42, 1, 120, "Speed of position and size animations. Higher values make transitions faster.");
        textShadow = cfg.getBoolean("textShadow", CATEGORY_JADE, true, "Draw a shadow behind text.");
        textColor = color(cfg, "textColor", "FFFFFF", "Default text color when no color is specified.");
        itemAmountColor = color(cfg, "itemAmountColor", "FFFFFF", "Item count color.");
        for (TextStyleClass type : TextStyleClass.values()) {
            String format = cfg.getString("textStyle" + type.getReadableName(), CATEGORY_JADE,
                    Config.defaultTextStyleClasses.get(type), "Comma-separated Minecraft text styles, such as blue,italic.");
            textStyles.put(type, format);
        }
        textBackgroundOpacity = fraction(cfg, "textBackgroundOpacity", 0, "Opacity of the black background behind progress bar text.");
        progressBackgroundColor = color(cfg, "progressBackgroundColor", "242424", "Replacement color for progress bar backgrounds set to black or 0.");
        progressBorderColor = color(cfg, "progressBorderColor", "383838", "Replacement color for progress bar borders set to white or 0.");
        breakProgress = Config.option(cfg, CATEGORY_JADE, "breakProgress", BreakMode.BOTTOM, "Hide block breaking progress or show it along the bottom or top edge, as a separate bar, or as a percentage.", BreakMode.values());
        breakStyle = new BreakProgressConfig(cfg, this);
        breakProgressColor = breakStyle.bar.getFilledColor();
        breakProgressTrackColor = color(cfg, "breakProgressTrackColor", "00000000", "Unfilled portion of the TOP or BOTTOM breaking strip. Use 00000000 for transparent.");
        breakProgressThickness = cfg.getInt("breakProgressThickness", CATEGORY_JADE, 1, 1, 12, "Height of the block breaking progress strip along the top or bottom edge.");

        iconMode = Config.option(cfg, CATEGORY_JADE, "iconMode", IconMode.TOP, "Align the main icon to the top or center, show it beside the title, or hide it.", IconMode.values());
        iconScale = Config.number(cfg, CATEGORY_JADE, "iconScale", 1, 0.25f, 3, "Main icon scale in TOP and CENTERED modes.");
        iconSpacing = cfg.getInt("iconSpacing", CATEGORY_JADE, 5, 0, 32, "Space between the main icon and the text in TOP and CENTERED modes.");
        displayTooltip = cfg.getBoolean("displayTooltip", CATEGORY_JADE, true, "Enable the probe overlay.");
        displayMode = Config.option(cfg, CATEGORY_JADE, "displayMode", DisplayMode.TOGGLE, "Toggle the overlay, hold the visibility key to show it, or use a compact view that expands when sneaking.", DisplayMode.values());
    }

    private static float fraction(Configuration cfg, String key, float value, String comment) {
        return Config.number(cfg, CATEGORY_JADE, key, value, 0, 1, comment);
    }

    private static int color(Configuration cfg, String key, String defaultColor, String comment) {
        return ConfigColor.read(cfg, CATEGORY_JADE, key, defaultColor, comment);
    }
}
