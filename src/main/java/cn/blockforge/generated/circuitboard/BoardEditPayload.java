package cn.blockforge.generated.circuitboard;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** 客户端 -> 服务端：在面板的第 index 格写入 value（服务端负责校验和扣电容）。 */
public record BoardEditPayload(BlockPos pos, int index, int value) {
    public static void encode(BoardEditPayload payload, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(payload.pos());
        buffer.writeVarInt(payload.index());
        buffer.writeVarInt(payload.value());
    }

    public static BoardEditPayload decode(FriendlyByteBuf buffer) {
        return new BoardEditPayload(buffer.readBlockPos(), buffer.readVarInt(), buffer.readVarInt());
    }
}
