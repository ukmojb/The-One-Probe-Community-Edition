package mcjty.theoneprobe.apiimpl.client;

import mcjty.theoneprobe.Tools;
import mcjty.theoneprobe.api.IProgressStyle;
import mcjty.theoneprobe.apiimpl.elements.ElementProgress;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.rendering.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import org.lwjgl.opengl.GL11;

import java.math.BigInteger;

public class ElementProgressRender {

    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");

    public static void render(IProgressStyle style, long current, long max, int x, int y, int w, int h) {
        String text = null;
        if (style.isShowText()) {
            String prefix = Tools.applyTextStyles(style.getPrefixComponent().getFormattedText());
            String suffix = Tools.applyTextStyles(style.getSuffixComponent().getFormattedText());
            text = prefix + ElementProgress.format(current, style.getNumberFormat(), suffix);
        }
        if (style.isLifeBar()) {
            renderLifeBar(current, x, y, w, h);
        } else if (style.isArmorBar()) {
            renderArmorBar(current, x, y, w, h);
        } else {
            int textWidth = Config.isJadeTheme() && Config.jade.textBackgroundOpacity > 0 && text != null
                    ? Minecraft.getMinecraft().fontRenderer.getStringWidth(text) : 0;
            renderBar(style, current, max, x, y, w, h, textWidth, false);
        }

        if (text != null) {
            RenderHelper.renderText(Minecraft.getMinecraft(), x + 3, y + 2, text);
        }
    }

    public static void renderBreakBar(IProgressStyle style, int percent, int x, int y, int w, int h, int textWidth) {
        int backdrop = Config.isJadeTheme() && Config.jade.textBackgroundOpacity > 0 ? textWidth : 0;
        renderBar(style, percent, 100, x, y, w, h, backdrop, true);
    }

    private static void renderBar(IProgressStyle style, long current, long max, int x, int y, int w, int h, int textWidth, boolean literalColors) {
        if (w <= 0 || h <= 0) {
            return;
        }

        int border = style.getBorderColor();
        int background = style.getBackgroundColor();
        if (!literalColors && Config.isJadeTheme()) {
            border = border == 0 || border == 0xffffffff ? Config.jade.progressBorderColor : border;
            background = background == 0 || background == 0xff000000 ? Config.jade.progressBackgroundColor : background;
        }
        int width = getFillWidth(current, max, w - 2);
        int filled = style.getFilledColor();
        int alternate = style.getAlternatefilledColor();

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        addBox(buffer, x, y, w, h, border, background, literalColors);
        if (width > 0 && h > 2) {
            addFill(buffer, x + 1, y + 1, width, h - 2, filled, alternate, literalColors);
        }
        if (textWidth > 0 && w > 3 && h > 2) {
            int color = RenderHelper.applyOverlayAlpha(Math.round(255 * Config.jade.textBackgroundOpacity) << 24);
            addRect(buffer, x + 2, y + 1, x + Math.min(w - 1, textWidth + 4), y + h - 1, color);
        }

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        try {
            tessellator.draw();
        } finally {
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            RenderHelper.setOverlayColor();
        }
    }

    private static int getFillWidth(long current, long max, int width) {
        if (current <= 0 || max <= 0 || width <= 0) {
            return 0;
        }
        if (current >= max) {
            return width;
        }
        if (current <= Long.MAX_VALUE / width) {
            return (int) (current * width / max);
        }
        return BigInteger.valueOf(current).multiply(BigInteger.valueOf(width)).divide(BigInteger.valueOf(max)).intValue();
    }

    private static void addFill(BufferBuilder buffer, int x, int y, int w, int h, int filled, int alternate, boolean literalColors) {
        int primary = RenderHelper.applyOverlayAlpha(filled);
        if (filled == alternate) {
            // VANILLA 中 -1 表示只画轮廓，Jade 的 FFFFFFFF 表示纯白。
            if (!literalColors && !Config.isJadeTheme() && (filled == -1 || (primary >>> 24) < 255)) {
                addBox(buffer, x, y, w, h, filled, filled, false);
            } else {
                addRect(buffer, x, y, x + w, y + h, primary);
            }
            return;
        }

        int secondary = RenderHelper.applyOverlayAlpha(alternate);
        for (int column = x; column < x + w; column++) {
            addRect(buffer, column, y, column + 1, y + h, (column & 1) == 0 ? primary : secondary);
        }
    }

    private static void addBox(BufferBuilder buffer, int x, int y, int w, int h, int border, int background, boolean literalColors) {
        int right = x + w - 1;
        int bottom = y + h - 1;
        if ((literalColors || background != -1 || Config.isJadeTheme()) && w != 2 && h != 2) {
            // 单像素矩形的内侧坐标会反向，按 Gui.drawRect 的规则排列顶点。
            addRect(buffer, Math.min(x + 1, right), Math.min(y + 1, bottom),
                    Math.max(x + 1, right), Math.max(y + 1, bottom), RenderHelper.applyOverlayAlpha(background));
        }
        int color = RenderHelper.applyOverlayAlpha(border);
        addRect(buffer, x, y, right, y + 1, color);
        addRect(buffer, x, literalColors ? y + 1 : y, x + 1, bottom, color);
        addRect(buffer, right, y, right + 1, bottom, color);
        addRect(buffer, x, bottom, right + 1, bottom + 1, color);
    }

    private static void addRect(BufferBuilder buffer, int left, int top, int right, int bottom, int color) {
        int r = color >> 16 & 255;
        int g = color >> 8 & 255;
        int b = color & 255;
        int a = color >>> 24;
        buffer.pos(right, top, 0).color(r, g, b, a).endVertex();
        buffer.pos(left, top, 0).color(r, g, b, a).endVertex();
        buffer.pos(left, bottom, 0).color(r, g, b, a).endVertex();
        buffer.pos(right, bottom, 0).color(r, g, b, a).endVertex();
    }

    private static void renderLifeBar(long current, int x, int y, int w, int h) {
        RenderHelper.setOverlayColor();
        Minecraft.getMinecraft().getTextureManager().bindTexture(ICONS);
        if (current * 4 >= w) {
            RenderHelper.drawTexturedModalRectInset(x, y, 52, 0, 9, 9);
            RenderHelper.renderText(Minecraft.getMinecraft(), x + 12, y, TextFormatting.WHITE + String.valueOf((current / 2)));
        } else {
            for (int i = 0; i < current / 2; i++) {
                RenderHelper.drawTexturedModalRectInset(x, y, 52, 0, 9, 9);
                x += 8;
            }
            if (current % 2 != 0) {
                RenderHelper.drawTexturedModalRectInset(x, y, 61, 0, 9, 9);
            }
        }
    }

    private static void renderArmorBar(long current, int x, int y, int w, int h) {
        RenderHelper.setOverlayColor();
        Minecraft.getMinecraft().getTextureManager().bindTexture(ICONS);
        if (current * 4 >= w) {
            RenderHelper.drawTexturedModalRect(x, y, 43, 9, 9, 9);
            RenderHelper.renderText(Minecraft.getMinecraft(), x + 12, y, TextFormatting.WHITE + String.valueOf((current / 2)));
        } else {
            for (int i = 0; i < current / 2; i++) {
                RenderHelper.drawTexturedModalRect(x, y, 43, 9, 9, 9);
                x += 8;
            }
            if (current % 2 != 0) {
                RenderHelper.drawTexturedModalRect(x, y, 25, 9, 9, 9);
            }
        }
    }
}
