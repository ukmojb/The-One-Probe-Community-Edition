package mcjty.theoneprobe.rendering;

import mcjty.theoneprobe.api.ElementAlignment;
import mcjty.theoneprobe.api.IElement;
import mcjty.theoneprobe.apiimpl.HarvestHint;
import mcjty.theoneprobe.apiimpl.elements.ElementHorizontal;
import mcjty.theoneprobe.apiimpl.elements.ElementText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.List;

final class HarvestTitle extends ElementHorizontal {
    private final HarvestHint hint;
    private final int offset;

    static int apply(List<IElement> elements, int header, HarvestHint hint) {
        int row = elements.indexOf(hint.row);
        if (row < 0 || row >= header) {
            return header;
        }
        if (hint.status == HarvestHint.Status.UNBREAKABLE) {
            elements.set(row, new ElementText(new TextComponentTranslation("top.unbreakable")
                    .setStyle(new Style().setColor(TextFormatting.RED))));
            return header;
        }
        if (row == 0 && hint.tools.length > 0) {
            elements.set(0, new HarvestTitle(null, hint));
            return header;
        }
        elements.remove(row);
        if (hint.tools.length > 0) {
            elements.set(0, new HarvestTitle(elements.get(0), hint));
        }
        return header - 1;
    }

    private HarvestTitle(@Nullable IElement title, HarvestHint hint) {
        super(null, 0, ElementAlignment.ALIGN_TOPLEFT);
        this.hint = hint;
        offset = title == null ? 0 : title.getWidth() + 5;
        if (title != null) {
            element(title);
        }
    }

    @Override
    public IElement getLeadingIcon() {
        return children.isEmpty() || !(children.get(0) instanceof ElementHorizontal) ? null
                : ((ElementHorizontal) children.get(0)).getLeadingIcon();
    }

    @Override
    public int getWidth() {
        return offset + hint.tools.length * 10 + (hint.status == HarvestHint.Status.NONE ? 2 : 6);
    }

    @Override
    public int getHeight() {
        return Math.max(12, super.getHeight());
    }

    @Override
    public void render(int x, int y) {
        super.render(x, y);
        Minecraft mc = Minecraft.getMinecraft();
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x + offset, y, 0);
            GlStateManager.scale(0.75f, 0.75f, 1);
            int toolX = 0;
            for (ItemStack tool : hint.tools) {
                RenderHelper.renderItemStack(mc, mc.getRenderItem(), tool, toolX, 0, "");
                toolX += 13;
            }
            if (hint.status != HarvestHint.Status.NONE) {
                boolean correct = hint.status == HarvestHint.Status.CORRECT;
                RenderHelper.renderText(mc, toolX - 2, 7, correct ? "✔" : "✕", correct ? 0xff55ff55 : 0xffff5555);
            }
        } finally {
            GlStateManager.popMatrix();
        }
    }
}
