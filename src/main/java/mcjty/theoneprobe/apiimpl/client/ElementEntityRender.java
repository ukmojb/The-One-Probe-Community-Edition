package mcjty.theoneprobe.apiimpl.client;

import mcjty.theoneprobe.api.IEntityStyle;
import mcjty.theoneprobe.config.Config;
import mcjty.theoneprobe.rendering.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.datafix.fixes.EntityId;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class ElementEntityRender {

    private static final EntityId FIXER = new EntityId();

    public static Entity render(String entityName, NBTTagCompound entityNBT, Integer entityID, Entity previewEntity,
                                IEntityStyle style, int x, int y) {
        World world = Minecraft.getMinecraft().world;
        if (world == null) {
            return null;
        }

        Entity entity = getWorldEntity(world, entityName, entityID);
        if (entity == null) {
            if (entityName == null || entityName.isEmpty()) {
                return previewEntity;
            }
            if (!isValidPreview(previewEntity, world, entityName)) {
                previewEntity = createPreviewEntity(world, entityName, entityNBT);
            }
            entity = previewEntity;
        }

        if (entity != null) {
            renderEntity(style, x, y, entity);
        }
        return previewEntity;
    }

    private static Entity getWorldEntity(World world, String entityName, Integer entityID) {
        if (entityID == null) {
            return null;
        }
        Entity entity = world.getEntityByID(entityID);
        return entityName == null || entityName.isEmpty() || isExpectedEntity(entity, entityName) ? entity : null;
    }

    private static boolean isValidPreview(Entity entity, World world, String entityName) {
        return entity != null && entity.world == world && isExpectedEntity(entity, entityName);
    }

    private static boolean isExpectedEntity(Entity entity, String entityName) {
        if (entity == null) {
            return false;
        }
        String actualName = EntityList.getEntityString(entity);
        return entityName.equals(actualName) || fixEntityId(entityName).equals(actualName);
    }

    private static Entity createPreviewEntity(World world, String entityName, NBTTagCompound entityNBT) {
        if (entityNBT != null) {
            return EntityList.createEntityFromNBT(entityNBT, world);
        }
        String fixed = fixEntityId(entityName);
        EntityEntry value = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(fixed));
        return value == null ? null : value.newInstance(world);
    }

    /** 仅转换原版旧实体 ID，模组实体 ID 保持原样。 */
    public static String fixEntityId(String id) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("id", id);
        nbt = FIXER.fixTagCompound(nbt);
        return nbt.getString("id");
    }

    private static float nativeScale(IEntityStyle style, Entity entity) {
        float height = (float) ((entity.height - 1) * .7 + 1);
        return style.getScale() * ((style.getHeight() * 14.0f / 25) / height);
    }

    public static int layoutSize(int base, IEntityStyle style, Integer id, Entity preview) {
        if (Config.entityModelMaxSize <= base) {
            return base;
        }
        World world = Minecraft.getMinecraft().world;
        Entity entity = id == null || world == null ? null : world.getEntityByID(id);
        if (entity == null) {
            entity = preview;
        }
        EntityRenderSize size = entity == null ? null : EntityRenderSize.cached(entity);
        return size == null ? (int) Math.ceil(Config.entityModelMaxSize)
                : Math.max(base, slotSize(size, nativeScale(style, entity)));
    }

    private static int slotSize(EntityRenderSize size, float scale) {
        return (int) Math.ceil(Math.min(Config.entityModelMaxSize, size.layoutExtent() * scale));
    }

    private static void renderEntity(IEntityStyle style, int x, int y, Entity entity) {
        float scale = nativeScale(style, entity);
        EntityRenderSize size = EntityRenderSize.measure(entity, scale, Config.entityModelMaxSize);
        int slot = slotSize(size, scale);
        // 细长模型的两侧可能同时落在像素间隙中，给短边留出两个像素。
        boolean thin = size.shortEdge > 0 && size.shortEdge * scale < 2 && size.extent * scale >= 2;
        if (thin) {
            int available = Math.max(slot, Math.min(style.getWidth(), style.getHeight()));
            scale = Math.min(2 / size.shortEdge, available / size.extent);
        } else if (slot <= Math.min(style.getWidth(), style.getHeight())
                && size.peak * scale <= Config.entityModelMaxSize) {
            RenderHelper.renderEntity(entity, x, y, scale);
            return;
        }
        if (size.extent * scale > Config.entityModelMaxSize) {
            scale = Config.entityModelMaxSize / size.extent;
        }
        float centerX = x + Math.max(style.getWidth(), slot) * 0.5f - size.centerX * scale;
        float baseY = y + Math.max(style.getHeight(), slot) * 0.5f + size.centerY * scale;
        RenderHelper.renderEntityAt(entity, centerX, baseY, scale);
    }
}
