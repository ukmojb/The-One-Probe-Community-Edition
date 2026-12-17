package mcjty.theoneprobe.config;

import mcjty.theoneprobe.api.IProgressStyle;
import mcjty.theoneprobe.apiimpl.styles.ProgressStyle;
import net.minecraftforge.common.config.Configuration;

import javax.annotation.Nullable;

public final class BreakProgressConfig {
    public final IProgressStyle bar;
    public final int barTextColor, textColor;
    public final boolean showLabel;

    BreakProgressConfig(Configuration cfg, @Nullable JadeConfig jade) {
        String category = jade == null ? Config.CATEGORY_CLIENT : Config.CATEGORY_JADE;
        int fill = ConfigColor.read(cfg, category, "breakProgressColor", jade == null ? "990000" : "FFFFFF",
                "Block breaking fill color. Use RRGGBB or AARRGGBB with an optional # or 0x prefix.");
        int alternate = ConfigColor.read(cfg, category, "breakProgressAlternateColor", jade == null ? "550000" : "DEFAULT",
                "Alternate stripe color of the separate breaking bar. Use DEFAULT for a solid fill.", fill);
        int background = ConfigColor.read(cfg, category, "breakProgressBackgroundColor", jade == null ? "000000" : "DEFAULT",
                "Background color of the separate breaking bar. DEFAULT follows the theme.", jade == null ? 0xff000000 : jade.progressBackgroundColor);
        int border = ConfigColor.read(cfg, category, "breakProgressBorderColor", jade == null ? "00000000" : "DEFAULT",
                "Border color of the separate breaking bar. Use 00000000 to hide it or DEFAULT to follow the theme.", jade == null ? 0 : jade.progressBorderColor);
        barTextColor = ConfigColor.read(cfg, category, "breakProgressBarTextColor", "DEFAULT",
                "Text inside the breaking bar. DEFAULT follows the theme text color.", jade == null ? 0xffffffff : jade.textColor);
        textColor = ConfigColor.read(cfg, category, "breakProgressTextColor", "FF5555",
                "Text color in percentage-only mode.");
        showLabel = cfg.getBoolean("breakProgressShowLabel", category, true, "Show the translated progress label before the percentage.");
        boolean showText = cfg.getBoolean("breakProgressShowText", category, true, "Show the percentage inside the separate breaking bar.");
        int width = cfg.getInt("breakProgressWidth", category, 85, 3, 512, "Breaking bar width in GUI pixels. Expands to fit visible text.");
        int height = cfg.getInt("breakProgressHeight", category, 12, 3, 64, "Breaking bar height in GUI pixels. Expands to fit visible text.");
        bar = new ProgressStyle().filledColor(fill).alternateFilledColor(alternate).backgroundColor(background)
                .borderColor(border).width(width).height(height).showText(showText);
    }
}
