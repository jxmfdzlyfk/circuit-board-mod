package cn.blockforge.generated.circuitboard;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * 服务端 -> 客户端：打开某块电路板的界面。
 *
 * <p>wireMode 为真时打开的是「选针脚」界面（手里拿着电线点的），pendingPin 是这次已经选好的针脚（-1 表示还没选）。</p>
 */
public record OpenBoardPayload(BlockPos pos, boolean wireMode, int pendingPin) {
    public static void encode(OpenBoardPayload payload, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(payload.pos());
        buffer.writeBoolean(payload.wireMode());
        buffer.writeVarInt(payload.pendingPin() + 1);
    }

    public static OpenBoardPayload decode(FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        boolean wireMode = buffer.readBoolean();
        return new OpenBoardPayload(pos, wireMode, buffer.readVarInt() - 1);
    }
}
