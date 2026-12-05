package cn.blockforge.generated.circuitboard;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/**
 * 客户端 -> 服务端：在面板的「飞线」模式里点了两格。
 * action 见 {@link CircuitBoardBlockEntity#FLY_ADD} / {@link CircuitBoardBlockEntity#FLY_REMOVE}。
 */
public record BoardFlyPayload(BlockPos pos, int a, int b, int action) {
    public static void encode(BoardFlyPayload payload, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(payload.pos());
        buffer.writeVarInt(payload.a());
        buffer.writeVarInt(payload.b());
        buffer.writeVarInt(payload.action());
    }

    public static BoardFlyPayload decode(FriendlyByteBuf buffer) {
        return new BoardFlyPayload(buffer.readBlockPos(), buffer.readVarInt(),
                buffer.readVarInt(), buffer.readVarInt());
    }
}
