package mcjty.theoneprobe.apiimpl.client;

import mcjty.theoneprobe.api.IItemStyle;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.rendering.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class ElementItemStackRender {

    private static final String[] NUM_SUFFIXES = new String[]{"", "k", "m", "b", "t"};
    private static final int MAX_LENGTH = 4;
    private static final DecimalFormat SHORT_FORMAT = new DecimalFormat("##0E0", DecimalFormatSymbols.getInstance(Locale.ROOT));

    public static void render(ItemStack itemStack, IItemStyle style, int x, int y) {
        RenderItem itemRender = Minecraft.getMinecraft().getRenderItem();
        if (!itemStack.isEmpty()) {
            String amount = formatAmount(itemStack.getCount());

            if (!RenderHelper.renderItemStack(Minecraft.getMinecraft(), itemRender, itemStack, x + (style.getWidth() - 18) / 2, y + (style.getHeight() - 18) / 2, amount)) {
                RenderHelper.renderText(Minecraft.getMinecraft(), x, y, TextFormatting.RED + "ERROR: " + itemStack.getDisplayName());
            }
        }
    }

    private static String formatAmount(int size) {
        if (size <= 1) {
            return "";
        }

        return Config.compactNumbers ? toShortNumber(size) : String.valueOf(size);
    }

    private static String toShortNumber(int number) {
        String shorthand = SHORT_FORMAT.format(number);
        int suffixIndex = Character.getNumericValue(shorthand.charAt(shorthand.length() - 1)) / 3;
        if (suffixIndex >= NUM_SUFFIXES.length) {
            suffixIndex = NUM_SUFFIXES.length - 1;
        }
        shorthand = shorthand.replaceAll("E[0-9]", NUM_SUFFIXES[suffixIndex]);

        while (shorthand.length() > MAX_LENGTH || shorthand.matches("[0-9]+\\.[a-z]")) {
            shorthand = shorthand.substring(0, shorthand.length() - 2) + shorthand.substring(shorthand.length() - 1);
        }
        return shorthand;
    }
}
