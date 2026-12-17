package mcjty.theoneprobe.apiimpl.client;

import com.google.common.collect.MapMaker;
import mcjty.theoneprobe.TheOneProbe;
import mcjty.theoneprobe.rendering.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Map;

final class EntityRenderSize {
    private static final int SIZE = 160;
    private static final ByteBuffer PIXELS = BufferUtils.createByteBuffer(SIZE * SIZE * 4);
    private static final FloatBuffer CLEAR_COLOR = BufferUtils.createFloatBuffer(16);
    private static final Map<Entity, EntityRenderSize> CACHE = new MapMaker().weakKeys().makeMap();
    private static Framebuffer target;

    private float width, height, angle;
    private float field;
    private long measuredAt;
    private int layoutFrame = -1;
    private float layoutPeak;
    float extent, shortEdge, centerX, centerY, peak;

    static EntityRenderSize cached(Entity entity) {
        return CACHE.computeIfAbsent(entity, key -> new EntityRenderSize());
    }

    float layoutExtent() {
        int frame = Minecraft.getMinecraft().getFrameTimer().getIndex();
        if (layoutFrame != frame) {
            layoutFrame = frame;
            layoutPeak = field == 0 ? Float.POSITIVE_INFINITY : peak;
        }
        return layoutPeak;
    }

    static EntityRenderSize measure(Entity entity, float nativeScale, float limit) {
        EntityRenderSize size = cached(entity);
        long now = Minecraft.getSystemTime();
        float angle = RenderHelper.rot - (entity instanceof EntityLivingBase
                ? ((EntityLivingBase) entity).renderYawOffset : entity.rotationYaw);
        boolean resized = size.width != entity.width || size.height != entity.height;
        if (resized || size.field == 0) {
            if (size.field != 0) {
                size.layoutFrame = -1;
            }
            size.width = entity.width;
            size.height = entity.height;
            size.field = 2 * Math.max(0.5f, Math.max(entity.width, entity.height));
            size.peak = 0;
        } else {
            float delta = Math.abs(MathHelper.wrapDegrees(angle - size.angle));
            long elapsed = now - size.measuredAt;
            boolean large = size.peak * nativeScale >= limit;
            // 小幅转动复用轮廓，避免每帧同步读取显存。
            if ((delta < 30 && elapsed < 50) || (delta < (large ? 4 : 45) && elapsed < (large ? 250 : 1000))) {
                return size;
            }
        }
        size.angle = angle;
        size.measuredAt = now;
        size.extent = Math.max(entity.width, entity.height);
        size.shortEdge = Math.min(entity.width, entity.height);
        size.centerX = 0;
        size.centerY = entity.height / 2;
        if (OpenGlHelper.isFramebufferEnabled()) {
            size.capture(entity);
        }
        size.peak = Math.max(size.peak, size.extent);
        return size;
    }

    private void capture(Entity entity) {
        int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        GlStateManager.getFloat(GL11.GL_COLOR_CLEAR_VALUE, CLEAR_COLOR);
        GL11.glPushAttrib(GL11.GL_VIEWPORT_BIT | GL11.GL_SCISSOR_BIT);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0, SIZE, SIZE, 0, 1000, 3000);
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.translate(0, 0, -2000);
        try {
            if (target == null) {
                target = new Framebuffer(SIZE, SIZE, true);
            }
            target.bindFramebuffer(true);
            GlStateManager.clearColor(0, 0, 0, 0);
            // 模型可能远大于碰撞箱，轮廓触边时扩大取景范围。
            for (int attempt = 0; attempt < 5; attempt++) {
                GlStateManager.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
                float scale = SIZE / field;
                float baseY = (SIZE + entity.height * scale) / 2;
                RenderHelper.renderEntityAt(entity, SIZE / 2, baseY, scale);
                GL11.glReadPixels(0, 0, SIZE, SIZE, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, PIXELS);
                if (readBounds(scale, baseY)) {
                    return;
                }
                field *= 2;
            }
            TheOneProbe.setup.getLogger().warn("Entity preview exceeds capture area for {}", entity.getClass().getName());
        } finally {
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_PROJECTION);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
            OpenGlHelper.glBindFramebuffer(OpenGlHelper.GL_FRAMEBUFFER, previous);
            GlStateManager.clearColor(CLEAR_COLOR.get(0), CLEAR_COLOR.get(1), CLEAR_COLOR.get(2), CLEAR_COLOR.get(3));
            GL11.glPopAttrib();
        }
    }

    private boolean readBounds(float scale, float baseY) {
        int left = SIZE, right = -1, bottom = SIZE, top = -1;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (PIXELS.get((y * SIZE + x) * 4 + 3) != 0) {
                    left = Math.min(left, x);
                    right = Math.max(right, x);
                    bottom = Math.min(bottom, y);
                    top = y;
                }
            }
        }
        if (right < left) {
            return true;
        }
        if (left == 0 || bottom == 0 || right == SIZE - 1 || top == SIZE - 1) {
            return false;
        }
        extent = (Math.max(right - left, top - bottom) + 1) / scale;
        shortEdge = (Math.min(right - left, top - bottom) + 1) / scale;
        centerX = (left + right + 1 - SIZE) / (2 * scale);
        centerY = (baseY - SIZE + (bottom + top + 1) * 0.5f) / scale;
        return true;
    }
}
