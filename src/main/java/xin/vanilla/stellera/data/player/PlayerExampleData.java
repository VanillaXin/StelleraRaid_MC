package xin.vanilla.stellera.data.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * 玩家数据
 */
public class PlayerExampleData implements IPlayerExampleData {
    /**
     * 是否已发送使用说明
     */
    private boolean notified;

    @Override
    public boolean isNotified() {
        return this.notified;
    }

    @Override
    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    public void writeToBuffer(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.notified);
    }

    public void readFromBuffer(FriendlyByteBuf buffer) {
        this.notified = buffer.readBoolean();
    }

    public void copyFrom(IPlayerExampleData capability) {
        this.notified = capability.isNotified();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("notified", this.notified);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        this.notified = nbt.getBoolean("notified");
    }

    @Override
    public void save(ServerPlayer player) {
        player.getCapability(PlayerExampleDataCapability.PLAYER_DATA).ifPresent(this::copyFrom);
    }
}
