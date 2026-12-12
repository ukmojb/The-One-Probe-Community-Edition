package mcjty.theoneprobe.rendering;

import mcjty.theoneprobe.TheOneProbe;
import mcjty.theoneprobe.Tools;
import mcjty.theoneprobe.api.*;
import mcjty.theoneprobe.apiimpl.ProbeHitData;
import mcjty.theoneprobe.apiimpl.ProbeHitEntityData;
import mcjty.theoneprobe.apiimpl.ProbeInfo;
import mcjty.theoneprobe.apiimpl.elements.ElementProgress;
import mcjty.theoneprobe.apiimpl.elements.ElementText;
import mcjty.theoneprobe.apiimpl.providers.DefaultProbeInfoEntityProvider;
import mcjty.theoneprobe.apiimpl.providers.DefaultProbeInfoProvider;
import mcjty.theoneprobe.apiimpl.styles.ProgressStyle;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.config.JadeConfig;
import mcjty.theoneprobe.mods.crt.api.GameStageShow;
import mcjty.theoneprobe.network.PacketGetEntityInfo;
import mcjty.theoneprobe.network.PacketGetInfo;
import mcjty.theoneprobe.network.PacketHandler;
import mcjty.theoneprobe.network.ThrowableIdentity;
import net.darkhax.gamestages.GameStageHelper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static mcjty.theoneprobe.api.TextStyleClass.ERROR;

public class OverlayRenderer {

    private static Map<Pair<Integer,BlockPos>, Pair<Long, ProbeInfo>> cachedInfo = new HashMap<>();
    private static Map<UUID, Pair<Long, ProbeInfo>> cachedEntityInfo = new HashMap<>();
    private static long lastCleanupTime = 0;

    private static Pair<Long, ProbeInfo> lastPair;
    private static long lastPairTime = 0;

    private static long lastRenderedTime = -1;
    private static float animatedBoxX = Float.NaN;
    private static float animatedBoxY = Float.NaN;
    private static float animatedBoxW = Float.NaN;
    private static float animatedBoxH = Float.NaN;
    private static long animatedBoxLastUpdateTime = 0L;
    private static long animatedBoxLastRenderTime = 0L;
    private static final long BOX_ANIMATION_RESET_TIMEOUT_MS = 600L;
    private static final float BOX_ANIMATION_SPEED = 42.0f;
    private static final float BOX_ANIMATION_STEP_SECONDS = 1.0f / 200.0f;
    private static float overlayFadeAlpha = 0.0f;
    private static long overlayFadeLastUpdateTime = 0L;
    private static boolean overlayVisible;
    private static boolean lite;
    private static float breakDamage;
    private static long lastTargetTime;
    private static int bossBottom;
    private static boolean overlapBoss;
    private static boolean hideBossThisFrame;
    private static JadeConfig lastTheme;

    public static void startFrame() {
        bossBottom = 0;
        JadeConfig theme = Config.isJadeTheme() ? Config.jade : null;
        if (lastTheme != theme) {
            lastTheme = theme;
            lastPair = null;
            lastTargetTime = 0;
            animatedBoxW = Float.NaN;
            overlayFadeAlpha = 0;
            overlayFadeLastUpdateTime = 0;
            overlapBoss = false;
            RenderHelper.resetJadeBreakProgress();
        }
        // Forge 先画首领血条，再触发提示框绘制事件。重叠结果只对下一帧有效。
        hideBossThisFrame = overlapBoss && theme != null && theme.bossBarOverlapMode == JadeConfig.BossBarMode.HIDE_BOSS_BAR;
        overlapBoss = false;
    }

    public static boolean recordBossBar(int bottom) {
        bossBottom = Math.max(bossBottom, bottom);
        return hideBossThisFrame;
    }

    public static void hideOverlay() {
        overlapBoss = false;
        lastTargetTime = 0;
        lastPair = null;
        overlayFadeAlpha = 0;
    }

    public static void registerProbeInfo(int dim, BlockPos pos, ProbeInfo probeInfo) {
        if (probeInfo == null) {
            return;
        }
        long time = System.currentTimeMillis();
        cachedInfo.put(Pair.of(dim, pos), Pair.of(time, probeInfo));
    }

    public static void registerProbeInfo(UUID uuid, ProbeInfo probeInfo) {
        if (probeInfo == null) {
            return;
        }
        long time = System.currentTimeMillis();
        cachedEntityInfo.put(uuid, Pair.of(time, probeInfo));
    }

    public static void renderHUD(ProbeMode mode, float partialTicks) {
        overlayVisible = false;
        breakDamage = 0;
        boolean jade = Config.isJadeTheme();
        lite = jade && Config.jade.displayMode == JadeConfig.DisplayMode.LITE && mode == ProbeMode.NORMAL;
        float dist = Config.probeDistance;

        RayTraceResult mouseOver = Minecraft.getMinecraft().objectMouseOver;

        if (mouseOver != null) {
            if (mouseOver.typeOfHit == RayTraceResult.Type.ENTITY && mouseOver.entityHit != null && (!jade ||
                    (mouseOver.entityHit.isNonBoss() ? Config.jade.displayEntities : Config.jade.displayBosses))) {
                GlStateManager.pushMatrix();

                double scale = Config.getTooltipScale();

                ScaledResolution scaledresolution = new ScaledResolution(Minecraft.getMinecraft());
                double sw = scaledresolution.getScaledWidth_double();
                double sh = scaledresolution.getScaledHeight_double();

                setupOverlayRendering(sw * scale, sh * scale);
                renderHUDEntity(mode, mouseOver, sw * scale, sh * scale);
                setupOverlayRendering(sw, sh);
                GlStateManager.popMatrix();

                renderFadingOverlayIfNeeded();
                checkCleanup();
                return;
            }
        }

        EntityPlayerSP entity = Minecraft.getMinecraft().player;
        Vec3d start = entity.getPositionEyes(partialTicks);
        Vec3d vec31 = entity.getLook(partialTicks);
        Vec3d end = start.add(vec31.x * dist, vec31.y * dist, vec31.z * dist);

        if (jade) {
            JadeConfig.FluidMode fluids = Config.jade.fluidMode;
            mouseOver = entity.world.rayTraceBlocks(start, end, fluids == JadeConfig.FluidMode.ANY);
            if (fluids == JadeConfig.FluidMode.FALLBACK && (mouseOver == null || !Config.jade.displayBlocks)) {
                mouseOver = entity.world.rayTraceBlocks(start, end, true);
            }
            if (mouseOver != null && !Config.jade.displayBlocks &&
                    !entity.world.getBlockState(mouseOver.getBlockPos()).getMaterial().isLiquid()) {
                mouseOver = null;
            }
        } else {
            mouseOver = entity.world.rayTraceBlocks(start, end, Config.showLiquids);
        }
        if (mouseOver == null) {
            renderFadingOverlayIfNeeded();
            checkCleanup();
            return;
        }

        if (mouseOver.typeOfHit == RayTraceResult.Type.BLOCK) {
            GlStateManager.pushMatrix();

            double scale = Config.getTooltipScale();

            ScaledResolution scaledresolution = new ScaledResolution(Minecraft.getMinecraft());
            double sw = scaledresolution.getScaledWidth_double();
            double sh = scaledresolution.getScaledHeight_double();

            setupOverlayRendering(sw * scale, sh * scale);
            renderHUDBlock(mode, mouseOver, sw * scale, sh * scale);
            setupOverlayRendering(sw, sh);

            GlStateManager.popMatrix();
        }

        renderFadingOverlayIfNeeded();
        checkCleanup();
    }

    public static void setupOverlayRendering(double sw, double sh) {
        GlStateManager.clear(256);
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0D, sw, sh, 0.0D, 1000.0D, 3000.0D);
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0F, 0.0F, -2000.0F);
    }

    private static void checkCleanup() {
        long time = System.currentTimeMillis();
        if (time > lastCleanupTime + 5000) {
            cleanupCachedBlocks(time);
            cleanupCachedEntities(time);
            lastCleanupTime = time;
        }
    }

    private static void renderHUDEntity(ProbeMode mode, RayTraceResult mouseOver, double sw, double sh) {
        Entity entity = mouseOver.entityHit;
        if (!Config.isJadeTheme() && !Config.showEntityInfo) return;

        String entityString = EntityList.getEntityString(entity);
        if (entityString == null && !(entity instanceof EntityPlayer)) {
            return;
        }

        UUID uuid = entity.getPersistentID();

        EntityPlayerSP player = Minecraft.getMinecraft().player;
        long time = System.currentTimeMillis();

        IAttributeInstance reachAttribute = player.getEntityAttribute(EntityPlayer.REACH_DISTANCE);

        double currentReach = reachAttribute.getAttributeValue();

        if (player.getDistance(entity) > (Config.probeAccommodateReach ? currentReach : Config.probeDistance)
                && Config.probeEntityDistance) return;

        Pair<Long, ProbeInfo> cacheEntry = cachedEntityInfo.get(uuid);
        if (cacheEntry == null || cacheEntry.getValue() == null) {

            if (cacheEntry == null || time >= cacheEntry.getLeft()) {
                cachedEntityInfo.put(uuid, Pair.of(time + 500, null));
                requestEntityInfo(mode, mouseOver, entity, player);
            }

            if (lastPair != null && time < lastPairTime + Config.timeout) {
                renderElements(lastPair.getRight(), Config.getDefaultOverlayStyle(), sw, sh, null);
            } else if (Config.waitingForServerTimeout > 0 && lastRenderedTime != -1 && time > lastRenderedTime + Config.waitingForServerTimeout) {
                ProbeInfo info = getWaitingEntityInfo(mode, mouseOver, entity, player);
                registerProbeInfo(uuid, info);
                lastPair = Pair.of(time, info);
                lastPairTime = time;
                renderElements(info, Config.getDefaultOverlayStyle(), sw, sh, null);
                lastRenderedTime = time;
            }
        } else {
            if (time > cacheEntry.getLeft() + Config.timeout) {

                cachedEntityInfo.put(uuid, Pair.of(time + 500, cacheEntry.getRight()));
                requestEntityInfo(mode, mouseOver, entity, player);
            }
            renderElements(cacheEntry.getRight(), Config.getDefaultOverlayStyle(), sw, sh, null);
            lastRenderedTime = time;
            lastPair = cacheEntry;
            lastPairTime = time;
        }
    }

    private static void requestEntityInfo(ProbeMode mode, RayTraceResult mouseOver, Entity entity, EntityPlayerSP player) {
        PacketHandler.INSTANCE.sendToServer(new PacketGetEntityInfo(player.getEntityWorld().provider.getDimension(), mode, mouseOver, entity));
    }

    private static void renderHUDBlock(ProbeMode mode, RayTraceResult mouseOver, double sw, double sh) {
        BlockPos blockPos = mouseOver.getBlockPos();
        if (blockPos == null) {
            return;
        }
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player.getEntityWorld().isAirBlock(blockPos)) {
            return;
        }

        long time = System.currentTimeMillis();

        IElement damageElement = null;
        boolean noHasStage = true;

        if (Loader.isModLoaded("gamestages") && GameStageShow.topstage.containsKey("breakProgress")) {
            if (!GameStageHelper.hasStage(Minecraft.getMinecraft().player, GameStageShow.topstage.get("breakProgress"))) {
                noHasStage = false;
            }
        }

        if (noHasStage) {
            float damage = Minecraft.getMinecraft().playerController.curBlockDamageMP;
            int modeId = Config.showBreakProgress;
            if (Config.isJadeTheme()) {
                JadeConfig.BreakMode progress = Config.jade.breakProgress;
                modeId = progress == JadeConfig.BreakMode.BAR ? 1 : progress == JadeConfig.BreakMode.TEXT ? 2 : 0;
                breakDamage = damage;
            }
            if (damage > 0 && modeId == 2) {
                damageElement = new ElementText(Tools.text(TextFormatting.RED, Tools.translate("top.Progress"), " ", (int) (damage * 100), "%"));
            } else if (damage > 0 && modeId == 1) {
                damageElement = new ElementProgress((long) (damage * 100), 100, new ProgressStyle()
                        .prefix(Tools.text(Tools.translate("top.Progress"), " ")).suffix("%").width(85)
                        .borderColor(Config.isJadeTheme() ? Config.jade.progressBorderColor : 0)
                        .filledColor(Config.isJadeTheme() ? Config.jade.breakProgressColor : 0xff990000)
                        .alternateFilledColor(Config.isJadeTheme() ? Config.jade.breakProgressColor : 0xff550000));
            }
        }

        int dimension = player.getEntityWorld().provider.getDimension();
        Pair<Integer, BlockPos> key = Pair.of(dimension, blockPos);
        Pair<Long, ProbeInfo> cacheEntry = cachedInfo.get(key);
        if (cacheEntry == null || cacheEntry.getValue() == null) {

            if (cacheEntry == null || time >= cacheEntry.getLeft()) {
                cachedInfo.put(key, Pair.of(time + 500, null));
                requestBlockInfo(mode, mouseOver, blockPos, player);
            }

            if (lastPair != null && time < lastPairTime + Config.timeout) {
                renderElements(lastPair.getRight(), Config.getDefaultOverlayStyle(), sw, sh, damageElement);
                lastRenderedTime = time;
            } else if (Config.waitingForServerTimeout > 0 && lastRenderedTime != -1 && time > lastRenderedTime + Config.waitingForServerTimeout) {
                ProbeInfo info = getWaitingInfo(mode, mouseOver, blockPos, player);
                registerProbeInfo(dimension, blockPos, info);
                lastPair = Pair.of(time, info);
                lastPairTime = time;
                renderElements(lastPair.getRight(), Config.getDefaultOverlayStyle(), sw, sh, damageElement);
                lastRenderedTime = time;
            }
        } else {
            if (time > cacheEntry.getLeft() + Config.timeout) {

                cachedInfo.put(key, Pair.of(time + 500, cacheEntry.getRight()));
                requestBlockInfo(mode, mouseOver, blockPos, player);
            }
            renderElements(cacheEntry.getRight(), Config.getDefaultOverlayStyle(), sw, sh, damageElement);
            lastRenderedTime = time;
            lastPair = cacheEntry;
            lastPairTime = time;
        }
    }

    private static ProbeInfo getWaitingInfo(ProbeMode mode, RayTraceResult mouseOver, BlockPos blockPos, EntityPlayerSP player) {
        ProbeInfo probeInfo = TheOneProbe.theOneProbeImp.create();

        World world = player.getEntityWorld();
        IBlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        ItemStack pickBlock = block.getPickBlock(blockState, mouseOver, world, blockPos, player);
        IProbeHitData data = new ProbeHitData(blockPos, mouseOver.hitVec, mouseOver.sideHit, pickBlock);

        IProbeConfig probeConfig = TheOneProbe.theOneProbeImp.createProbeConfig();
        try {
            DefaultProbeInfoProvider.showStandardBlockInfo(probeConfig, mode, probeInfo, blockState, block, world, blockPos, player, data);
        } catch (Exception e) {
            ThrowableIdentity.registerThrowable(e);
            probeInfo.text(ERROR + "Error (see log for details)!");
        }

        probeInfo.text(ERROR + "Waiting for server...");
        return probeInfo;
    }

    private static ProbeInfo getWaitingEntityInfo(ProbeMode mode, RayTraceResult mouseOver, Entity entity, EntityPlayerSP player) {
        ProbeInfo probeInfo = TheOneProbe.theOneProbeImp.create();
        IProbeHitEntityData data = new ProbeHitEntityData(mouseOver.hitVec);

        IProbeConfig probeConfig = TheOneProbe.theOneProbeImp.createProbeConfig();
        try {
            DefaultProbeInfoEntityProvider.showStandardInfo(mode, probeInfo, entity, probeConfig);
        } catch (Exception e) {
            ThrowableIdentity.registerThrowable(e);
            probeInfo.text(ERROR + "Error (see log for details)!");
        }

        probeInfo.text(ERROR + "Waiting for server...");
        return probeInfo;
    }

    private static void requestBlockInfo(ProbeMode mode, RayTraceResult mouseOver, BlockPos blockPos, EntityPlayerSP player) {
        World world = player.getEntityWorld();
        IBlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        ItemStack pickBlock = block.getPickBlock(blockState, mouseOver, world, blockPos, player);
        if (pickBlock == null || (!pickBlock.isEmpty() && pickBlock.getItem() == null)) {
            pickBlock = ItemStack.EMPTY;
        }
        if (pickBlock != null && (!pickBlock.isEmpty()) && Config.getDontSendNBTSet().contains(pickBlock.getItem().getRegistryName())) {
            pickBlock = pickBlock.copy();
            pickBlock.setTagCompound(null);
        }
        PacketHandler.INSTANCE.sendToServer(new PacketGetInfo(world.provider.getDimension(), blockPos, mode, mouseOver, pickBlock));
    }

    public static void renderOverlay(IOverlayStyle style, IProbeInfo probeInfo) {
        GlStateManager.pushMatrix();

        double scale = Config.getTooltipScale();

        Minecraft minecraft = Minecraft.getMinecraft();
        ScaledResolution scaledresolution = new ScaledResolution(minecraft);
        double sw = scaledresolution.getScaledWidth_double();
        double sh = scaledresolution.getScaledHeight_double();

        setupOverlayRendering(sw * scale, sh * scale);
        renderElements((ProbeInfo) probeInfo, style, sw * scale, sh * scale, null);
        setupOverlayRendering(sw, sh);
        GlStateManager.popMatrix();
    }

    private static void cleanupCachedBlocks(long time) {
        Map<Pair<Integer,BlockPos>, Pair<Long, ProbeInfo>> newCachedInfo = new HashMap<>();
        for (Map.Entry<Pair<Integer, BlockPos>, Pair<Long, ProbeInfo>> entry : cachedInfo.entrySet()) {
            long t = entry.getValue().getLeft();
            if (time < t + Config.timeout + 1000) {
                newCachedInfo.put(entry.getKey(), entry.getValue());
            }
        }
        cachedInfo = newCachedInfo;
    }

    private static void cleanupCachedEntities(long time) {
        Map<UUID, Pair<Long, ProbeInfo>> newCachedInfo = new HashMap<>();
        for (Map.Entry<UUID, Pair<Long, ProbeInfo>> entry : cachedEntityInfo.entrySet()) {
            long t = entry.getValue().getLeft();
            if (time < t + Config.timeout + 1000) {
                newCachedInfo.put(entry.getKey(), entry.getValue());
            }
        }
        cachedEntityInfo = newCachedInfo;
    }

    public static void renderElements(ProbeInfo probeInfo, IOverlayStyle style, double sw, double sh,
                                      @Nullable IElement extra) {
        overlayVisible = true;
        renderElements(probeInfo, style, sw, sh, extra, true);
    }

    private static void renderElements(ProbeInfo probeInfo, IOverlayStyle style, double sw, double sh,
                                       @Nullable IElement extra, boolean targetVisible) {
        float alpha = updateOverlayFade(targetVisible);
        if (alpha <= 0.001f) {
            return;
        }

        RenderHelper.setOverlayAlpha(alpha);
        try {
            GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
            GlStateManager.disableLighting();

            drawOverlay(probeInfo, style, (int) sw, (int) sh, extra);
        } finally {
            RenderHelper.setOverlayAlpha(1.0f);
            GlStateManager.color(1, 1, 1, 1);
        }
    }

    private static void drawOverlay(ProbeInfo probeInfo, IOverlayStyle style, int scaledWidth, int scaledHeight,
                                    @Nullable IElement extra) {
        int offset = style.getBorderOffset();
        int thick = style.getBorderThickness();
        int margin = thick > 0 ? offset + thick + 3 : 0;
        int x, y, w, h;
        boolean animate;
        JadeLayout jade = null;
        ProbeInfoColumnLayout columnLayout = null;
        if (Config.isJadeTheme()) {
            jade = new JadeLayout(probeInfo, style, scaledWidth, scaledHeight, lite, isLeftHanded(), extra);
            x = jade.x;
            y = jade.y;
            w = jade.width;
            h = jade.height;
            animate = Config.jade.animation && Config.jade.resizeAnimation;
            if (bossBottom > 0) {
                float factor = jade.scale * Config.jade.overlayScale;
                float center = scaledWidth * Config.jade.overlayScale / 2;
                overlapBoss = y * factor < bossBottom && x * factor < center + 91 && (x + w) * factor > center - 91;
                if (overlapBoss && Config.jade.bossBarOverlapMode == JadeConfig.BossBarMode.HIDE_TOOLTIP) {
                    return;
                }
                if (overlapBoss && Config.jade.bossBarOverlapMode == JadeConfig.BossBarMode.PUSH_DOWN) {
                    y = Math.min((int) (scaledHeight / jade.scale) - h, (int) Math.ceil(bossBottom / factor));
                }
            }
        } else {
            List<IElement> elements = probeInfo.getElements();
            if (extra != null) {
                elements = new ArrayList<>(elements);
                elements.add(extra);
            }
            columnLayout = ProbeInfoColumnLayout.create(elements, probeInfo.getElementChangeHeaderCount(),
                    scaledWidth, scaledHeight, Config.autoWrapMode, Config.autoWrapColumnHeight, Config.autoScrollMaxElements,
                    Config.AUTO_WRAP_ELEMENT_SCROLL.equals(Config.autoWrapMode) ? probeInfo.getScrollElapsedMillis() : 0L);
            w = columnLayout.getWidth() + 2 * margin;
            h = columnLayout.getHeight() + 2 * margin;
            x = style.getLeftX() != -1 ? style.getLeftX() : style.getRightX() != -1
                    ? scaledWidth - w - style.getRightX() : (scaledWidth - w) / 2;
            y = style.getTopY() != -1 ? style.getTopY() : style.getBottomY() != -1
                    ? scaledHeight - h - style.getBottomY() : (scaledHeight - h) / 2;
            animate = thick > 0 && Config.boxResizeAnimation;
        }

        int drawX = x;
        int drawY = y;
        int drawW = w;
        int drawH = h;
        if (animate) {
            long now = System.currentTimeMillis();
            boolean resetAnimation = Float.isNaN(animatedBoxW) || now - animatedBoxLastRenderTime > BOX_ANIMATION_RESET_TIMEOUT_MS;
            if (resetAnimation) {
                animatedBoxX = x;
                animatedBoxY = y;
                animatedBoxW = w;
                animatedBoxH = h;
                animatedBoxLastUpdateTime = now;
            } else {
                float dt = Math.min((now - animatedBoxLastUpdateTime) / 1000.0f, 0.2f);
                while (dt > 0.0f) {
                    float step = Math.min(dt, BOX_ANIMATION_STEP_SECONDS);
                    animatedBoxX = animateBoxValue(animatedBoxX, x, step);
                    animatedBoxY = animateBoxValue(animatedBoxY, y, step);
                    animatedBoxW = animateBoxValue(animatedBoxW, w, step);
                    animatedBoxH = animateBoxValue(animatedBoxH, h, step);
                    dt -= step;
                }

                if (Math.abs(animatedBoxX - x) < 0.2f) {
                    animatedBoxX = x;
                }
                if (Math.abs(animatedBoxY - y) < 0.2f) {
                    animatedBoxY = y;
                }
                if (Math.abs(animatedBoxW - w) < 0.2f) {
                    animatedBoxW = w;
                }
                if (Math.abs(animatedBoxH - h) < 0.2f) {
                    animatedBoxH = h;
                }
                animatedBoxLastUpdateTime = now;
            }
            animatedBoxLastRenderTime = now;
            float animatedRight = animatedBoxX + animatedBoxW;
            float animatedBottom = animatedBoxY + animatedBoxH;
            int drawLeft = quantizeLowerEdge(animatedBoxX, x);
            int drawTop = quantizeLowerEdge(animatedBoxY, y);
            int drawRight = quantizeUpperEdge(animatedRight, x + w);
            int drawBottom = quantizeUpperEdge(animatedBottom, y + h);
            if (drawRight <= drawLeft) {
                drawRight = drawLeft + 1;
            }
            if (drawBottom <= drawTop) {
                drawBottom = drawTop + 1;
            }
            drawX = drawLeft;
            drawY = drawTop;
            drawW = drawRight - drawLeft;
            drawH = drawBottom - drawTop;
        } else {
            animatedBoxX = Float.NaN;
            animatedBoxY = Float.NaN;
            animatedBoxW = Float.NaN;
            animatedBoxH = Float.NaN;
            animatedBoxLastUpdateTime = 0L;
            animatedBoxLastRenderTime = 0L;
        }

        if (!Minecraft.getMinecraft().isGamePaused()) {
            RenderHelper.rot += .5f;
        }
        if (jade != null) {
            GlStateManager.pushMatrix();
            try {
                GlStateManager.scale(jade.scale, jade.scale, 1);
                JadePanel.draw(style, drawX, drawY, drawW, drawH);
                drawBreakStrip(drawX, drawY, drawW, drawH);
                jade.renderContent(drawX, drawY);
            } finally {
                GlStateManager.popMatrix();
            }
        } else {
            if (thick > 0) {
                if (offset > 0) {
                    RenderHelper.drawThickBeveledBox(drawX, drawY, drawX + drawW - 1, drawY + drawH - 1, thick,
                            style.getBoxColor(), style.getBoxColor(), style.getBoxColor());
                }
                RenderHelper.drawThickBeveledBox(drawX + offset, drawY + offset, drawX + drawW - 1 - offset,
                        drawY + drawH - 1 - offset, thick, style.getBorderColor(), style.getBorderColor(), style.getBoxColor());
            }
            columnLayout.render(drawX + margin, drawY + margin);
        }
    }

    private static boolean isLeftHanded() {
        return Minecraft.getMinecraft().gameSettings.mainHand == EnumHandSide.LEFT;
    }

    private static void drawBreakStrip(int x, int y, int width, int height) {
        JadeConfig settings = Config.jade;
        boolean top = settings.breakProgress == JadeConfig.BreakMode.TOP;
        if (!top && settings.breakProgress != JadeConfig.BreakMode.BOTTOM) {
            return;
        }
        int radius = Math.min(settings.cornerRadius, Math.min(width, height) / 2);
        int indent = JadePanel.leftEdge(radius, 0, 0, width);
        int thickness = Math.min(settings.breakProgressThickness, height);
        int bottom = y + (top ? thickness : height) - 1;
        RenderHelper.drawJadeBreakProgress(x + indent, y, x + width - indent, bottom,
                thickness, settings.breakProgressColor, breakDamage);
    }

    public static void renderJadePreview(ProbeInfo info, int left, int top, int width, int height) {
        IOverlayStyle style = Config.getDefaultOverlayStyle();
        float scale = Config.jade.overlayScale;
        JadeLayout layout = new JadeLayout(info, style, (int) (width / scale), (int) (height / scale), false, isLeftHanded(), null);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(left, top, 0);
            GlStateManager.scale(scale * layout.scale, scale * layout.scale, 1);
            GlStateManager.disableLighting();
            JadePanel.draw(style, layout.x, layout.y, layout.width, layout.height);
            layout.renderContent(layout.x, layout.y);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    private static void renderFadingOverlayIfNeeded() {
        if (overlayVisible) {
            return;
        }
        if (lastPair == null) {
            updateOverlayFade(false);
            return;
        }

        GlStateManager.pushMatrix();
        double scale = Config.getTooltipScale();
        ScaledResolution scaledresolution = new ScaledResolution(Minecraft.getMinecraft());
        double sw = scaledresolution.getScaledWidth_double();
        double sh = scaledresolution.getScaledHeight_double();
        setupOverlayRendering(sw * scale, sh * scale);
        renderElements(lastPair.getRight(), Config.getDefaultOverlayStyle(), sw * scale, sh * scale, null, false);
        setupOverlayRendering(sw, sh);
        GlStateManager.popMatrix();

        if (overlayFadeAlpha <= 0.001f) {
            lastPair = null;
        }
    }

    private static float updateOverlayFade(boolean targetVisible) {
        boolean jade = Config.isJadeTheme();
        long now = System.currentTimeMillis();
        if (jade && targetVisible) {
            lastTargetTime = now;
        } else if (jade && lastPair != null && now - lastTargetTime < Config.jade.disappearingDelay * 50) {
            targetVisible = true;
        }
        if (!(jade ? Config.jade.animation && Config.jade.fadeAnimation : Config.overlayFadeAnimation)) {
            overlayFadeAlpha = targetVisible ? 1.0f : 0.0f;
            overlayFadeLastUpdateTime = System.currentTimeMillis();
            return overlayFadeAlpha;
        }

        if (overlayFadeLastUpdateTime == 0L) {
            overlayFadeLastUpdateTime = now;
        }
        float deltaTicks = Math.min((now - overlayFadeLastUpdateTime) / 50.0f, 2.0f);
        overlayFadeLastUpdateTime = now;
        float change = (jade ? Config.jade.fadeSpeed : Config.overlayFadeSpeed) * deltaTicks;
        overlayFadeAlpha = targetVisible
                ? Math.min(1.0f, overlayFadeAlpha + change)
                : Math.max(0.0f, overlayFadeAlpha - change);
        return overlayFadeAlpha;
    }

    private static float animateBoxValue(float current, float target, float dt) {
        float speed = Config.isJadeTheme() ? Config.jade.resizeSpeed : BOX_ANIMATION_SPEED;
        float lerp = 1.0f - (float) Math.exp(-speed * dt);
        return current + (target - current) * lerp;
    }

    private static int quantizeLowerEdge(float current, float target) {
        return target >= current ? (int) Math.floor(current) : (int) Math.ceil(current);
    }

    private static int quantizeUpperEdge(float current, float target) {
        return target >= current ? (int) Math.ceil(current) : (int) Math.floor(current);
    }
}
