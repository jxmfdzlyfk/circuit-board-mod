package cn.blockforge.generated.circuitboard;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * 客户端 -> 服务端：在端子面板里拆掉第 index 根线（action 0 = 拆线）。
 */
public record TerminalEditPayload(BlockPos pos, int index, int action) {
    public static void encode(TerminalEditPayload payload, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(payload.pos());
        buffer.writeVarInt(payload.index());
        buffer.writeVarInt(payload.action());
    }

    public static TerminalEditPayload decode(FriendlyByteBuf buffer) {
        return new TerminalEditPayload(buffer.readBlockPos(), buffer.readVarInt(), buffer.readVarInt());
    }
}
