package mcjty.theoneprobe;

import mcjty.theoneprobe.api.ProbeMode;
import mcjty.theoneprobe.api.TextStyleClass;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.gui.GuiConfig;
import mcjty.theoneprobe.gui.GuiNote;
import mcjty.theoneprobe.items.ModItems;
import mcjty.theoneprobe.keys.KeyBindings;
import mcjty.theoneprobe.mods.crt.api.GameStageShow;
import mcjty.theoneprobe.rendering.OverlayRenderer;
import net.darkhax.gamestages.GameStageHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static mcjty.theoneprobe.config.Config.*;

public class ClientForgeEventHandlers {

    public static boolean ignoreNextGuiClose = false;

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (ignoreNextGuiClose) {
            GuiScreen current = Minecraft.getMinecraft().currentScreen;
            if (event.getGui() == null && (current instanceof GuiConfig || current instanceof GuiNote)) {
                ignoreNextGuiClose = false;
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onItemTooltip(ItemTooltipEvent event) {
        if (!Config.isJadeTheme() || !Config.jade.itemModNameTooltip || event.getItemStack().isEmpty()) {
            return;
        }
        String id = event.getItemStack().getItem().getCreatorModId(event.getItemStack());
        ModContainer mod = Loader.instance().getIndexedModList().get(id);
        if (mod == null) {
            return;
        }
        String name = mod.getName();
        for (String line : event.getToolTip()) {
            if (name.equals(TextFormatting.getTextWithoutFormattingCodes(line))) {
                return;
            }
        }
        event.getToolTip().add(Config.getTextStyle(TextStyleClass.MODNAME) + name);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void renderGameOverlayEvent(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            OverlayRenderer.startFrame();
        }
        if (Config.isJadeTheme() && event instanceof RenderGameOverlayEvent.BossInfo && !event.isCanceled()) {
            RenderGameOverlayEvent.BossInfo bar = (RenderGameOverlayEvent.BossInfo) event;
            if (OverlayRenderer.recordBossBar(bar.getY() + 9) && !hideJade()) {
                bar.setCanceled(true);
            }
        }
        if (event.getType() != RenderGameOverlayEvent.ElementType.TEXT) {
            return;
        }

        if (Config.isJadeTheme() && hideJade()) {
            OverlayRenderer.hideOverlay();
            return;
        }
        if (!Config.isJadeTheme() && (Config.holdKeyToMakeVisible ? !KeyBindings.toggleVisible.isKeyDown() : !Config.isVisible)) {
            return;
        }
        if ((Config.isJadeTheme() || !Config.holdKeyToMakeVisible) && Loader.isModLoaded("gamestages")
                && GameStageShow.topstage.containsKey("all")
                && !GameStageHelper.clientHasStage(Minecraft.getMinecraft().player, GameStageShow.topstage.get("all"))) {
            return;
        }

        if (hasItemInEitherHand(ModItems.creativeProbe)) {
            OverlayRenderer.renderHUD(ProbeMode.DEBUG, event.getPartialTicks());
        } else {
            switch (Config.needsProbe) {
                case PROBE_NOTNEEDED:
                case PROBE_NEEDEDFOREXTENDED:
                    OverlayRenderer.renderHUD(getModeForPlayer(), event.getPartialTicks());
                    break;
                case PROBE_NEEDED:
                case PROBE_NEEDEDHARD:
                    if (ModItems.hasAProbeSomewhere(Minecraft.getMinecraft().player)) {
                        OverlayRenderer.renderHUD(getModeForPlayer(), event.getPartialTicks());
                    }
                    break;
            }
        }
    }

    private boolean hideJade() {
        Minecraft mc = Minecraft.getMinecraft();
        return !Config.jade.displayTooltip
                || Config.requiresVisibilityKey() && !KeyBindings.toggleVisible.isKeyDown()
                || Config.jade.hideFromGUIs && mc.currentScreen != null
                || Config.jade.hideFromDebug && mc.gameSettings.showDebugInfo
                || Config.jade.hideFromTabList && mc.gameSettings.keyBindPlayerList.isKeyDown()
                && (!mc.isIntegratedServerRunning() || mc.player.connection.getPlayerInfoMap().size() > 1
                || mc.world.getScoreboard().getObjectiveInDisplaySlot(0) != null);
    }

    private ProbeMode getModeForPlayer() {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (Config.extendedInMain) {
            if (hasItemInMainHand(ModItems.probe)) {
                return ProbeMode.EXTENDED;
            }
        }
        if (Loader.isModLoaded("gamestages") && GameStageShow.topstage.containsKey("extended")) {
            if (!GameStageHelper.hasStage(Minecraft.getMinecraft().player, GameStageShow.topstage.get("extended"))) {
                return ProbeMode.NORMAL;
            }
        }
        return player.isSneaking() ? ProbeMode.EXTENDED : ProbeMode.NORMAL;
    }

    private boolean hasItemInEitherHand(Item item) {
        ItemStack mainHeldItem = Minecraft.getMinecraft().player.getHeldItem(EnumHand.MAIN_HAND);
        ItemStack offHeldItem = Minecraft.getMinecraft().player.getHeldItem(EnumHand.OFF_HAND);
        return (mainHeldItem != null && mainHeldItem.getItem() == item) ||
                (offHeldItem != null && offHeldItem.getItem() == item);
    }


    private boolean hasItemInMainHand(Item item) {
        ItemStack mainHeldItem = Minecraft.getMinecraft().player.getHeldItem(EnumHand.MAIN_HAND);
        return mainHeldItem != null && mainHeldItem.getItem() == item;
    }
}
