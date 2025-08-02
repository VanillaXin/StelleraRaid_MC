package xin.vanilla.stellera.data.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.INBTSerializable;

/**
 * 玩家数据
 */
public interface IPlayerExampleData extends INBTSerializable<CompoundTag> {

    boolean isNotified();

    void setNotified(boolean notified);

    void writeToBuffer(FriendlyByteBuf buffer);

    void readFromBuffer(FriendlyByteBuf buffer);

    void copyFrom(IPlayerExampleData capability);

    void save(ServerPlayer player);
}
