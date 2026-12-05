package cn.blockforge.generated.circuitboard;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** 服务端 -> 客户端：把整块面板的数据发给客户端（打开界面时、操作被拒绝时用）。 */
public record BoardSyncPayload(BlockPos pos, int[] cells) {
    public static void encode(BoardSyncPayload payload, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(payload.pos());
        buffer.writeVarIntArray(payload.cells());
    }

    public static BoardSyncPayload decode(FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        return new BoardSyncPayload(pos, buffer.readVarIntArray());
    }
}
