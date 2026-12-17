package mcjty.theoneprobe.rendering;

import mcjty.theoneprobe.api.ElementAlignment;
import mcjty.theoneprobe.api.IElement;
import mcjty.theoneprobe.api.IOverlayStyle;
import mcjty.theoneprobe.apiimpl.ProbeInfo;
import mcjty.theoneprobe.apiimpl.elements.ElementEntity;
import mcjty.theoneprobe.apiimpl.elements.ElementHorizontal;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.config.JadeConfig;
import net.minecraft.client.renderer.GlStateManager;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

final class JadeLayout {
    private final JadeConfig settings;
    private final ProbeInfoColumnLayout columns;
    private final IElement icon;

    private final int marginX, marginY, iconWidth, iconHeight;
    final int width, height, x, y;
    final float scale;

    JadeLayout(ProbeInfo info, IOverlayStyle style, int screenWidth, int screenHeight,
               boolean lite, boolean leftHand, @Nullable IElement extra) {
        settings = Config.jade;
        List<IElement> elements = info.getElements();
        int header = info.getElementChangeHeaderCount();
        if (lite && header > 0) {
            elements = elements.subList(0, header);
        }
        boolean hasTitle = header > 0 && (info.getHarvestHint() == null || elements.get(0) != info.getHarvestHint().row);
        IElement leading = null;
        if (hasTitle && settings.iconMode != JadeConfig.IconMode.INLINE && elements.get(0) instanceof ElementHorizontal) {
            leading = ((ElementHorizontal) elements.get(0)).getLeadingIcon();
        }
        boolean iconInTitle = settings.iconMode == JadeConfig.IconMode.TOP && leading != null && !(leading instanceof ElementEntity);
        if (leading != null || extra != null) {
            elements = new ArrayList<>(elements);
            if (leading != null) {
                ElementHorizontal title = ((ElementHorizontal) elements.get(0)).withoutLeadingIcon();
                elements.set(0, iconInTitle ? new BlockTitle(leading, title, settings) : title);
            }
            if (extra != null) {
                elements.add(extra);
            }
        }
        icon = iconInTitle || settings.iconMode == JadeConfig.IconMode.HIDE ? null : leading;
        iconWidth = icon == null ? 0 : Math.round(icon.getWidth() * settings.iconScale) + settings.iconSpacing;
        iconHeight = icon == null ? 0 : Math.round(icon.getHeight() * settings.iconScale);
        columns = ProbeInfoColumnLayout.create(elements, header, screenWidth, screenHeight,
                settings.autoWrapMode, settings.autoWrapColumnHeight, settings.autoScrollMaxElements,
                Config.AUTO_WRAP_ELEMENT_SCROLL.equals(settings.autoWrapMode) ? info.getScrollElapsedMillis() : 0L, info.getHarvestHint());
        int edge = style.getBorderThickness() + style.getBorderOffset();
        marginX = settings.paddingX + edge;
        marginY = settings.paddingY + edge;
        width = Math.max(1, columns.getWidth() + iconWidth + 2 * marginX);
        height = Math.max(1, Math.max(columns.getHeight(), iconHeight) + 2 * marginY);
        float limit = settings.autoScaleThreshold == 0 ? 1 : settings.autoScaleThreshold;
        scale = Math.min(1, Math.min((float) screenWidth / width, screenHeight * limit / height));
        int sw = (int) (screenWidth / scale);
        int sh = (int) (screenHeight / scale);
        int left = position(sw, width, settings.overlayPosX, settings.overlayAnchorX, settings.offsetX);
        int top = position(sh, height, settings.overlayPosY, settings.overlayAnchorY, settings.offsetY);
        if (settings.flipMainHand && leftHand) {
            left = sw - width - left;
        }
        x = style.getLeftX() >= 0 ? style.getLeftX() : style.getRightX() >= 0 ? sw - width - style.getRightX() : left;
        y = style.getTopY() >= 0 ? style.getTopY() : style.getBottomY() >= 0 ? sh - height - style.getBottomY() : top;
    }

    private static int position(int screen, int size, float pos, float anchor, int offset) {
        return Math.max(0, Math.min(screen - size, Math.round(screen * pos - size * anchor) + offset));
    }

    void renderContent(int left, int top) {
        JadeConfig previous = RenderHelper.jadeTextStyle;
        RenderHelper.jadeTextStyle = settings;
        try {
            int contentY = top + marginY;
            if (icon != null) {
                int offset = settings.iconMode == JadeConfig.IconMode.CENTERED ? (height - 2 * marginY - iconHeight) / 2 : 0;
                renderIcon(icon, left + marginX, contentY + offset, settings.iconScale);
            }
            int columnY = contentY + (height - 2 * marginY - columns.getHeight()) / 2;
            columns.render(left + marginX + iconWidth, columnY, scale);
        } finally {
            RenderHelper.jadeTextStyle = previous;
        }
    }

    private static void renderIcon(IElement icon, int x, int y, float scale) {
        if (scale == 1) {
            icon.render(x, y);
            return;
        }
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, 0);
            GlStateManager.scale(scale, scale, 1);
            icon.render(0, 0);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private static final class BlockTitle extends ElementHorizontal {
        private final float scale;
        private final int textOffset;

        BlockTitle(IElement icon, IElement title, JadeConfig settings) {
            super(null, settings.iconSpacing, ElementAlignment.ALIGN_TOPLEFT);
            element(icon);
            element(title);
            scale = settings.iconScale;
            textOffset = Math.round(icon.getWidth() * scale) + spacing;
        }

        @Override
        public int getWidth() {
            return textOffset + children.get(1).getWidth();
        }

        @Override
        public int getHeight() {
            return Math.max(Math.round(children.get(0).getHeight() * scale), children.get(1).getHeight());
        }

        @Override
        public void render(int x, int y) {
            renderIcon(children.get(0), x, y, scale);
            children.get(1).render(x + textOffset, y);
        }
    }
}
