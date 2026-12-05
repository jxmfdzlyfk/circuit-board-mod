package cn.blockforge.generated.circuitboard;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** 服务端 -> 客户端：空手右键了一个接线端子，打开「这个柱子上接了几根线」的小面板。 */
public record OpenTerminalPayload(BlockPos pos) {
    public static void encode(OpenTerminalPayload payload, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(payload.pos());
    }

    public static OpenTerminalPayload decode(FriendlyByteBuf buffer) {
        return new OpenTerminalPayload(buffer.readBlockPos());
    }
}
