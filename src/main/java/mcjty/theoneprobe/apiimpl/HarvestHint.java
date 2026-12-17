package mcjty.theoneprobe.apiimpl;

import io.netty.buffer.ByteBuf;
import mcjty.theoneprobe.api.IElement;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class HarvestHint {
    public enum Status { NONE, CORRECT, INCORRECT, UNBREAKABLE }

    public final IElement row;
    public final boolean aboveDiamond;
    public final Status status;
    public final ItemStack[] tools;

    public HarvestHint(IElement row, boolean aboveDiamond, Status status, ItemStack... tools) {
        this.row = row;
        this.aboveDiamond = aboveDiamond;
        this.status = status;
        this.tools = tools;
    }

    void write(ByteBuf buf) {
        buf.writeBoolean(aboveDiamond);
        buf.writeByte(status.ordinal());
        buf.writeByte(tools.length);
        for (ItemStack tool : tools) {
            buf.writeShort(Item.getIdFromItem(tool.getItem()));
        }
    }

    static HarvestHint read(ByteBuf buf, IElement row) {
        boolean aboveDiamond = buf.readBoolean();
        Status status = Status.values()[buf.readUnsignedByte()];
        ItemStack[] tools = new ItemStack[buf.readUnsignedByte()];
        for (int i = 0; i < tools.length; i++) {
            tools[i] = new ItemStack(Item.getItemById(buf.readUnsignedShort()));
        }
        return new HarvestHint(row, aboveDiamond, status, tools);
    }
}
