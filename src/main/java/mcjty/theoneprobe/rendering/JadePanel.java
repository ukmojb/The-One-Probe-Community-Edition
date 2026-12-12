package mcjty.theoneprobe.rendering;

import mcjty.theoneprobe.api.IOverlayStyle;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.config.JadeConfig;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

final class JadePanel {
    private JadePanel() {}

    static void draw(IOverlayStyle style, int x, int y, int width, int height) {
        JadeConfig jade = Config.jade;
        if (width <= 0 || height <= 0 || jade.opacity <= 0) {
            return;
        }
        int radius = Math.min(jade.cornerRadius, Math.min(width, height) / 2);
        int outline = style.getBorderOffset();
        int inset = outline + style.getBorderThickness();
        float edgeAlpha = jade.opacity * jade.borderOpacity;
        float fillAlpha = jade.opacity * jade.backgroundOpacity;
        int edge = fade(jade.outlineColor, edgeAlpha);
        int border = fade(style.getBorderColor(), edgeAlpha);
        int borderEnd = fade(style.getBorderColor() == jade.borderColor ? jade.borderEndColor : style.getBorderColor(), edgeAlpha);
        int fill = fade(style.getBoxColor(), fillAlpha);
        int fillEnd = fade(style.getBoxColor() == jade.backgroundColor ? jade.backgroundEndColor : style.getBoxColor(), fillAlpha);
        int cap = Math.max(radius, inset);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        // 圆角按行取整，中间的直边合并为长矩形。相邻色带不重叠，避免重复混合透明像素。
        for (int row = 0; row < height;) {
            int next = row == cap && height - cap > row ? height - cap : row + 1;
            int distance = Math.min(row, height - row - 1);
            int outer = leftEdge(radius, distance, 0, width);
            int middle = leftEdge(radius, distance, outline, width);
            int inner = leftEdge(radius, distance, inset, width);
            int top = y + row;
            int bottom = y + next;
            band(buffer, x, width, top, bottom, outer, middle, edge, edge);
            band(buffer, x, width, top, bottom, middle, inner,
                    mix(border, borderEnd, row, height), mix(border, borderEnd, next, height));
            rect(buffer, x + inner, top, x + width - inner, bottom,
                    mix(fill, fillEnd, row, height), mix(fill, fillEnd, next, height));
            row = next;
        }

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
        try {
            tessellator.draw();
        } finally {
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.enableAlpha();
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
            RenderHelper.setOverlayColor();
        }
    }

    static int leftEdge(int radius, int distance, int inset, int width) {
        if (distance < inset || inset >= (width + 1) / 2) {
            return (width + 1) / 2;
        }
        if (distance >= radius) {
            return inset;
        }
        double dy = radius - distance - 0.5;
        int r = radius - inset;
        return radius - (int) Math.round(Math.sqrt(r * r - dy * dy));
    }

    private static int fade(int color, float opacity) {
        return RenderHelper.applyOverlayAlpha((Math.round((color >>> 24) * opacity) << 24) | (color & 0xffffff));
    }

    private static int mix(int start, int end, int row, int height) {
        if (start == end) {
            return start;
        }
        int color = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (start >>> shift) & 255;
            int b = (end >>> shift) & 255;
            color |= ((a * (height - row) + b * row) / height) << shift;
        }
        return color;
    }

    private static void band(BufferBuilder buffer, int x, int width, int top, int bottom, int outer, int inner,
                             int color, int endColor) {
        if (inner <= outer) {
            return;
        }
        if (2 * inner >= width) {
            rect(buffer, x + outer, top, x + width - outer, bottom, color, endColor);
        } else {
            rect(buffer, x + outer, top, x + inner, bottom, color, endColor);
            rect(buffer, x + width - inner, top, x + width - outer, bottom, color, endColor);
        }
    }

    private static void rect(BufferBuilder buffer, int left, int top, int right, int bottom, int color, int endColor) {
        if (left >= right || ((color | endColor) >>> 24) == 0) {
            return;
        }
        vertex(buffer, right, top, color);
        vertex(buffer, left, top, color);
        vertex(buffer, left, bottom, endColor);
        vertex(buffer, right, bottom, endColor);
    }

    private static void vertex(BufferBuilder buffer, int x, int y, int color) {
        buffer.pos(x, y, 0).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).endVertex();
    }
}
