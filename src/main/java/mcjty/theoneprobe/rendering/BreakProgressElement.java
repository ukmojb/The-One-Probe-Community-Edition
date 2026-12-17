package mcjty.theoneprobe.rendering;

import mcjty.theoneprobe.apiimpl.client.ElementProgressRender;
import mcjty.theoneprobe.apiimpl.elements.ElementText;
import mcjty.theoneprobe.config.BreakProgressConfig;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.config.JadeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

import javax.annotation.Nullable;

final class BreakProgressElement extends ElementText {
    private final BreakProgressConfig settings;
    private final boolean bar;
    private final int percent;
    private final String text;
    private final int textWidth;

    @Nullable
    static BreakProgressElement create(float damage) {
        if (damage <= 0) {
            return null;
        }
        boolean jade = Config.isJadeTheme();
        boolean bar = jade ? Config.jade.breakProgress == JadeConfig.BreakMode.BAR : Config.showBreakProgress == 1;
        boolean text = jade ? Config.jade.breakProgress == JadeConfig.BreakMode.TEXT : Config.showBreakProgress == 2;
        if (!bar && !text) {
            return null;
        }
        BreakProgressConfig settings = jade ? Config.jade.breakStyle : Config.breakProgress;
        int percent = Math.min(100, (int) (damage * 100));
        String label = "";
        if (text || settings.bar.isShowText()) {
            label = (settings.showLabel ? I18n.format("top.Progress") + " " : "") + percent + "%";
        }
        return new BreakProgressElement(settings, bar, percent, label);
    }

    private BreakProgressElement(BreakProgressConfig settings, boolean bar, int percent, String text) {
        super(text);
        this.settings = settings;
        this.bar = bar;
        this.percent = percent;
        this.text = text;
        this.textWidth = Minecraft.getMinecraft().fontRenderer.getStringWidth(text);
    }

    @Override
    public int getWidth() {
        if (!bar) {
            return textWidth;
        }
        return text.isEmpty() ? settings.bar.getWidth() : Math.max(settings.bar.getWidth(), textWidth + 6);
    }

    @Override
    public int getHeight() {
        if (!bar) {
            return super.getHeight();
        }
        return text.isEmpty() ? settings.bar.getHeight() : Math.max(settings.bar.getHeight(), Minecraft.getMinecraft().fontRenderer.FONT_HEIGHT + 3);
    }

    @Override
    public void render(int x, int y) {
        if (bar) {
            int visibleWidth = (RenderHelper.applyOverlayAlpha(settings.barTextColor) >>> 24) >= 4 ? textWidth : 0;
            ElementProgressRender.renderBreakBar(settings.bar, percent, x, y, getWidth(), getHeight(), visibleWidth);
            x += 3;
            y += (getHeight() - Minecraft.getMinecraft().fontRenderer.FONT_HEIGHT + 1) / 2;
        }
        if (!text.isEmpty()) {
            RenderHelper.renderText(Minecraft.getMinecraft(), x, y, text, bar ? settings.barTextColor : settings.textColor);
        }
    }
}
