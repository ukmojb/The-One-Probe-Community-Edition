package mcjty.theoneprobe.config;

import mcjty.theoneprobe.api.TextStyleClass;
import net.minecraftforge.common.config.Configuration;
import org.apache.logging.log4j.LogManager;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Pattern;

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
    public enum FluidMode { ANY, NONE, FALLBACK }
    public enum BossBarMode { NO_OPERATION, PUSH_DOWN, HIDE_TOOLTIP, HIDE_BOSS_BAR }
    public enum BreakMode { OFF, BOTTOM, TOP, BAR, TEXT }

    private static final Pattern COLOR = Pattern.compile("(?:#|0[xX])?(?:[a-fA-F0-9]{6}|[a-fA-F0-9]{8})");
    public final int cornerRadius, borderWidth, outlineWidth, paddingX, paddingY;
    public final int backgroundColor, borderColor, outlineColor, backgroundEndColor, borderEndColor;
    public final float opacity, backgroundOpacity, borderOpacity;
    public final float overlayPosX, overlayPosY, overlayAnchorX, overlayAnchorY, overlayScale, autoScaleThreshold;
    public final int offsetX, offsetY;
    public final boolean flipMainHand, animation, resizeAnimation, fadeAnimation;
    public final float fadeSpeed, resizeSpeed, disappearingDelay;
    public final boolean textShadow, compactNumbers, itemModNameTooltip;
    public final int textColor, itemAmountColor, progressBackgroundColor, progressBorderColor;
    public final float textBackgroundOpacity;
    public final BreakMode breakProgress;
    public final int breakProgressColor, breakProgressThickness;
    public final boolean displayTooltip, displayBlocks, displayEntities, displayBosses;
    public final boolean hideFromTabList, hideFromGUIs, hideFromDebug;
    public final DisplayMode displayMode;
    public final FluidMode fluidMode;
    public final IconMode iconMode;
    public final int iconSpacing;
    public final float iconScale;
    public final BossBarMode bossBarOverlapMode;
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
        Palette palette = option(cfg, "activeTheme", Palette.CUSTOM, "Overlay palette. Select CUSTOM to use the colors and gradient settings below.", Palette.values());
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
        overlayScale = number(cfg, "overlayScale", 1, 0.2f, 2.5f, "Overlay scale. Values above 1 enlarge the overlay.");
        autoScaleThreshold = fraction(cfg, "autoScaleThreshold", 0.4f, "Shrink the overlay when it exceeds this fraction of the screen height. Set to 0 to shrink only when it would extend beyond the screen.");
        autoWrapMode = Config.loadAutoWrapMode(cfg, CATEGORY_JADE);
        autoWrapColumnHeight = number(cfg, "autoWrapColumnHeight", 0.6f, 0.1f, 1, "Target column height as a fraction of the screen height when wrapping.");
        autoScrollMaxElements = cfg.getInt("autoScrollMaxElements", CATEGORY_JADE, 6, 1, 100, "Maximum number of body elements visible at once in scrolling mode.");

        animation = cfg.getBoolean("animation", CATEGORY_JADE, true, "Enable overlay animations.");
        resizeAnimation = cfg.getBoolean("boxResizeAnimation", CATEGORY_JADE, true, "Animate changes to the position and size of the overlay.");
        fadeAnimation = cfg.getBoolean("overlayFadeAnimation", CATEGORY_JADE, true, "Fade the overlay in and out.");
        fadeSpeed = number(cfg, "overlayFadeSpeed", 0.6f, 0.1f, 5, "Change in opacity per client tick during fades.");
        resizeSpeed = number(cfg, "resizeSpeed", 42, 1, 120, "Speed of position and size animations. Higher values make transitions faster.");
        disappearingDelay = number(cfg, "disappearingDelay", 0, 0, 200, "Number of ticks to keep the overlay visible after looking away from a target.");
        textShadow = cfg.getBoolean("textShadow", CATEGORY_JADE, true, "Draw a shadow behind text.");
        textColor = color(cfg, "textColor", "FFFFFF", "Default text color when no color is specified.");
        itemAmountColor = color(cfg, "itemAmountColor", "FFFFFF", "Item count color.");
        itemModNameTooltip = cfg.getBoolean("itemModNameTooltip", CATEGORY_JADE, false, "Show the source mod name in inventory item tooltips.");
        compactNumbers = cfg.getBoolean("compactNumbers", CATEGORY_JADE, true, "Abbreviate item counts using k, m, b, and t.");
        for (TextStyleClass type : TextStyleClass.values()) {
            String format = cfg.getString("textStyle" + type.getReadableName(), CATEGORY_JADE,
                    Config.defaultTextStyleClasses.get(type), "Comma-separated Minecraft text styles, such as blue,italic.");
            textStyles.put(type, format);
        }
        textBackgroundOpacity = fraction(cfg, "textBackgroundOpacity", 0, "Opacity of the black background behind progress bar text.");
        progressBackgroundColor = color(cfg, "progressBackgroundColor", "242424", "Replacement color for progress bar backgrounds set to black or 0.");
        progressBorderColor = color(cfg, "progressBorderColor", "383838", "Replacement color for progress bar borders set to white or 0.");
        breakProgress = option(cfg, "breakProgress", BreakMode.BOTTOM, "Hide block breaking progress or show it along the bottom or top edge, as a separate bar, or as a percentage.", BreakMode.values());
        breakProgressColor = color(cfg, "breakProgressColor", "FFFFFF", "Color of the block breaking progress bar.");
        breakProgressThickness = cfg.getInt("breakProgressThickness", CATEGORY_JADE, 1, 1, 12, "Height of the block breaking progress strip along the top or bottom edge.");

        iconMode = option(cfg, "iconMode", IconMode.TOP, "Align the main icon to the top or center, show it beside the title, or hide it.", IconMode.values());
        iconScale = number(cfg, "iconScale", 1, 0.25f, 3, "Main icon scale in TOP and CENTERED modes.");
        iconSpacing = cfg.getInt("iconSpacing", CATEGORY_JADE, 5, 0, 32, "Space between the main icon and the text in TOP and CENTERED modes.");
        displayTooltip = cfg.getBoolean("displayTooltip", CATEGORY_JADE, true, "Enable the probe overlay.");
        displayBlocks = cfg.getBoolean("displayBlocks", CATEGORY_JADE, true, "Show block information.");
        displayEntities = cfg.getBoolean("displayEntities", CATEGORY_JADE, true, "Show information about non-boss entities.");
        displayBosses = cfg.getBoolean("displayBosses", CATEGORY_JADE, true, "Show information about bosses.");
        displayMode = option(cfg, "displayMode", DisplayMode.TOGGLE, "Toggle the overlay, hold the visibility key to show it, or use a compact view that expands when sneaking.", DisplayMode.values());
        fluidMode = option(cfg, "fluidMode", FluidMode.ANY, "Show fluids, ignore fluids, or show them only when there is no other target.", FluidMode.values());
        hideFromTabList = cfg.getBoolean("hideFromTabList", CATEGORY_JADE, true, "Hide the overlay while the player list is open.");
        hideFromGUIs = cfg.getBoolean("hideFromGUIs", CATEGORY_JADE, true, "Hide the overlay while a GUI is open.");
        hideFromDebug = cfg.getBoolean("hideFromDebug", CATEGORY_JADE, false, "Hide the overlay while the F3 debug screen is open.");
        bossBarOverlapMode = option(cfg, "bossBarOverlapMode", BossBarMode.PUSH_DOWN, "When the overlay overlaps a boss bar, allow the overlap, move the overlay down, hide the overlay, or hide the boss bar.", BossBarMode.values());
    }

    private static float fraction(Configuration cfg, String key, float value, String comment) {
        return number(cfg, key, value, 0, 1, comment);
    }

    private static float number(Configuration cfg, String key, float value, float min, float max, String comment) {
        float number = cfg.getFloat(key, CATEGORY_JADE, value, min, max, comment);
        if (Float.isFinite(number)) {
            return number;
        }
        LogManager.getLogger().error("Invalid jade.{} value {}. Resetting to {}.", key, number, value);
        cfg.getCategory(CATEGORY_JADE).get(key).set(Float.toString(value));
        return value;
    }

    private static int color(Configuration cfg, String key, String defaultColor, String comment) {
        String raw = cfg.getString(key, CATEGORY_JADE, defaultColor, comment, COLOR);
        if (!COLOR.matcher(raw).matches()) {
            LogManager.getLogger().error("Invalid jade.{} color {}. Resetting to {}.", key, raw, defaultColor);
            cfg.getCategory(CATEGORY_JADE).get(key).set(defaultColor);
            raw = defaultColor;
        }
        String hex = raw.replaceFirst("^(#|0[xX])", "");
        return (int) Long.parseLong(hex, 16) | (hex.length() == 6 ? 0xff000000 : 0);
    }

    private static <T extends Enum<T>> T option(Configuration cfg, String key, T initial, String comment, T[] options) {
        String[] names = Arrays.stream(options).map(Enum::name).toArray(String[]::new);
        String value = cfg.getString(key, CATEGORY_JADE, initial.name(), comment + " " + String.join(", ", names), names);
        for (T option : options) {
            if (option.name().equalsIgnoreCase(value)) {
                return option;
            }
        }
        LogManager.getLogger().error("Invalid jade.{} value {}. Resetting to {}.", key, value, initial);
        cfg.getCategory(CATEGORY_JADE).get(key).set(initial.name());
        return initial;
    }
}
