package mcjty.theoneprobe.apiimpl.providers;

import mcjty.theoneprobe.TheOneProbe;
import mcjty.theoneprobe.Tools;
import mcjty.theoneprobe.api.ElementAlignment;
import mcjty.theoneprobe.api.IElement;
import mcjty.theoneprobe.api.IIconStyle;
import mcjty.theoneprobe.api.ILayoutStyle;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.apiimpl.HarvestHint;
import mcjty.theoneprobe.apiimpl.ProbeInfo;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.items.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

import static mcjty.theoneprobe.api.TextStyleClass.*;

public class HarvestInfoTools {

    private static final ResourceLocation ICONS = new ResourceLocation(TheOneProbe.MODID, "textures/gui/icons.png");
    private static final Set<String> localizedToolClassKeys = new HashSet<>(Arrays.asList(
            "top.toolclass.Axe", "top.toolclass.Pickaxe", "top.toolclass.Shovel", "top.toolclass.Sword"
    ));
    // 工具进阶直接改这玩意的,得留着
    private static String[] harvestLevels = {"stone", "iron", "diamond", "obsidian"};
    private static final Map<String, ItemStack[]> TOOLS = new LinkedHashMap<>();

    static {
        register("pickaxe", Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE);
        register("axe", Items.WOODEN_AXE, Items.STONE_AXE, Items.IRON_AXE, Items.DIAMOND_AXE);
        register("shovel", Items.WOODEN_SHOVEL, Items.STONE_SHOVEL, Items.IRON_SHOVEL, Items.DIAMOND_SHOVEL);
        register("hoe", Items.WOODEN_HOE, Items.STONE_HOE, Items.IRON_HOE, Items.DIAMOND_HOE);
        register("sword", Items.WOODEN_SWORD);
        register("shears", Items.SHEARS);
    }

    private static void register(String name, Item... items) {
        TOOLS.put(name, Arrays.stream(items).map(ItemStack::new).toArray(ItemStack[]::new));
    }

    private static ITextComponent getToolClassName(String tool) {
        if (tool == null) {
            return Tools.translate("top.NoTool");
        }
        String key = "top.toolclass." + StringUtils.capitalize(tool);
        return localizedToolClassKeys.contains(key) ? Tools.translate(key) : new TextComponentString(StringUtils.capitalize(tool));
    }

    private static ITextComponent getLevelName(int level) {
        if (level < 0) {
            return Config.showCustomHarvestLevelName ? Tools.translate("top.harvestLevel.null") : null;
        }
        if (level >= harvestLevels.length) {
            return new TextComponentString(Integer.toString(level));
        }
        return Config.showCustomHarvestLevelName ? Tools.translate("top.harvestLevel." + level)
                : new TextComponentString(harvestLevels[level]);
    }

    static void showCanBeHarvested(IProbeInfo probeInfo, World world, BlockPos pos, Block block, EntityPlayer player) {
        if (ModItems.isProbeInHand(player.getHeldItemMainhand())) {
            return;
        }
        boolean harvestable = block.canHarvestBlock(world, pos, player) && world.getBlockState(pos).getBlockHardness(world, pos) >= 0;
        probeInfo.text(harvestable ? OK + "Harvestable" : WARNING + "Not harvestable");
    }

    static void showHarvestInfo(IProbeInfo probeInfo, World world, BlockPos pos, Block block, IBlockState state,
                                EntityPlayer player, boolean showStatus) {
        String tool = block.getHarvestTool(state);
        int level = block.getHarvestLevel(state);
        float hardness = state.getBlockHardness(world, pos);
        boolean harvestable = showStatus && hardness >= 0 && block.canHarvestBlock(world, pos, player);
        String effective = tool;
        if (effective == null && hardness > 0) {
            for (Map.Entry<String, ItemStack[]> entry : TOOLS.entrySet()) {
                ItemStack stack = entry.getValue()[0];
                if (stack.getItem() instanceof ItemTool && stack.getDestroySpeed(state) >= ((ItemTool) stack.getItem()).toolMaterial.getEfficiency()) {
                    effective = entry.getKey();
                    break;
                }
            }
        }
        if (showStatus) {
            addHarvestRow(probeInfo, effective, level, harvestable);
        } else if (effective != null) {
            ITextComponent name = getLevelName(level);
            probeInfo.text(name == null ? Tools.text(LABEL, "Tool: ", INFO, effective)
                    : Tools.text(LABEL, "Tool: ", INFO, effective, " (", Tools.translate("top.level"), " ", name, ")"));
        } else {
            return;
        }
        if (probeInfo instanceof ProbeInfo) {
            ProbeInfo info = (ProbeInfo) probeInfo;
            List<IElement> rows = info.getElements();
            IElement row = rows.get(rows.size() - 1);
            info.setHarvestHint(createHint(row, state, tool, level, hardness, showStatus, harvestable));
        }
    }

    private static boolean isEffective(String type, IBlockState state) {
        ItemStack stack = TOOLS.get(type)[0];
        return state.getBlock().isToolEffective(type, state) || stack.getDestroySpeed(state) > 1.0f
                || ("shears".equals(type) && stack.canHarvestBlock(state));
    }

    private static HarvestHint createHint(IElement row, IBlockState state, String tool, int level, float hardness,
                                          boolean showStatus, boolean harvestable) {
        boolean aboveDiamond = level > Item.ToolMaterial.DIAMOND.getHarvestLevel();
        if (hardness < 0) {
            return new HarvestHint(row, aboveDiamond, HarvestHint.Status.UNBREAKABLE);
        }
        boolean required = !state.getMaterial().isToolNotRequired();
        if (aboveDiamond || (!required && hardness == 0)) {
            return new HarvestHint(row, aboveDiamond, HarvestHint.Status.NONE);
        }
        List<ItemStack> icons = new ArrayList<>();
        for (Map.Entry<String, ItemStack[]> entry : TOOLS.entrySet()) {
            String type = entry.getKey();
            if (tool != null ? !type.equalsIgnoreCase(tool) : !isEffective(type, state)) {
                continue;
            }
            ItemStack[] tiers = entry.getValue();
            if (level < tiers.length) {
                icons.add(tiers[Math.max(0, level)]);
            }
        }
        HarvestHint.Status status = HarvestHint.Status.NONE;
        if (showStatus && (required || !harvestable)) {
            status = harvestable ? HarvestHint.Status.CORRECT : HarvestHint.Status.INCORRECT;
        }
        return new HarvestHint(row, false, status, icons.toArray(new ItemStack[0]));
    }

    private static void addHarvestRow(IProbeInfo probeInfo, String tool, int level, boolean harvestable) {
        boolean vanilla = Config.harvestStyleVanilla;
        int dim = vanilla ? 13 : 16;
        ILayoutStyle alignment = probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER);
        IIconStyle iconStyle = probeInfo.defaultIconStyle().width(vanilla ? 18 : 20).height(vanilla ? 14 : 16)
                .textureWidth(32).textureHeight(32);
        ITextComponent name = getToolClassName(tool);
        ITextComponent levelName = getLevelName(level);
        ITextComponent label = levelName == null || levelName.getUnformattedText().isEmpty()
                ? Tools.text(harvestable ? OK : WARNING, name)
                : Tools.text(harvestable ? OK : WARNING, name, " (", Tools.translate("top.level"), " ", levelName, ")");
        probeInfo.horizontal(alignment).icon(ICONS, harvestable ? 0 : 16, vanilla ? 16 : 0, dim, dim, iconStyle).text(label);
    }
}
