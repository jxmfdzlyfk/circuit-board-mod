package cn.blockforge.generated.circuitboard;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 网络注册。七种包在两端都登记（服务器和客户端要能互相认出频道），
 * 但「打开界面 / 刷新面板」的真正处理逻辑只在客户端装上，服务端时是空实现。
 */
public final class ModNetwork {
    /** 协议版本：两端不一致就不同步（改包结构时要跟着改）。 */
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GeneratedMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    /** 客户端才会替换成真正的实现（在 BoardClient 里）。 */
    public static Consumer<OpenBoardPayload> openBoardHandler = payload -> {
    };
    public static Consumer<BoardSyncPayload> boardSyncHandler = payload -> {
    };
    public static Consumer<OpenTerminalPayload> openTerminalHandler = payload -> {
    };

    private ModNetwork() {
    }

    /** 建频道并登记所有包；模组加载时调用一次。 */
    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(BoardEditPayload.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(BoardEditPayload::encode)
                .decoder(BoardEditPayload::decode)
                .consumerMainThread((payload, context) -> onEdit(payload, context.get().getSender()))
                .add();
        CHANNEL.messageBuilder(BoardWirePayload.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(BoardWirePayload::encode)
                .decoder(BoardWirePayload::decode)
                .consumerMainThread((payload, context) -> onWire(payload, context.get().getSender()))
                .add();
        CHANNEL.messageBuilder(BoardFlyPayload.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(BoardFlyPayload::encode)
                .decoder(BoardFlyPayload::decode)
                .consumerMainThread((payload, context) -> onFly(payload, context.get().getSender()))
                .add();
        CHANNEL.messageBuilder(TerminalEditPayload.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TerminalEditPayload::encode)
                .decoder(TerminalEditPayload::decode)
                .consumerMainThread((payload, context) -> onTerminalEdit(payload, context.get().getSender()))
                .add();
        CHANNEL.messageBuilder(OpenBoardPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenBoardPayload::encode)
                .decoder(OpenBoardPayload::decode)
                .consumerMainThread((payload, context) ->
                        context.get().enqueueWork(() -> openBoardHandler.accept(payload)))
                .add();
        CHANNEL.messageBuilder(BoardSyncPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BoardSyncPayload::encode)
                .decoder(BoardSyncPayload::decode)
                .consumerMainThread((payload, context) ->
                        context.get().enqueueWork(() -> boardSyncHandler.accept(payload)))
                .add();
        CHANNEL.messageBuilder(OpenTerminalPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenTerminalPayload::encode)
                .decoder(OpenTerminalPayload::decode)
                .consumerMainThread((payload, context) ->
                        context.get().enqueueWork(() -> openTerminalHandler.accept(payload)))
                .add();
    }

    /** 客户端 -> 服务端发一个包。 */
    public static void sendToServer(Object payload) {
        CHANNEL.sendToServer(payload);
    }

    /** 服务端 -> 某个玩家发一个包。 */
    public static void sendToPlayer(ServerPlayer player, Object payload) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    /** 客户端改了一格，服务端校验后写进方块实体。 */
    private static void onEdit(BoardEditPayload payload, ServerPlayer player) {
        if (player == null) {
            return;
        }
        BlockEntity blockEntity = player.level().getBlockEntity(payload.pos());
        if (blockEntity instanceof CircuitBoardBlockEntity board) {
            board.applyEdit(player, payload.index(), payload.value());
        }
    }

    /** 客户端在「选针脚」界面里点了针脚。 */
    private static void onWire(BoardWirePayload payload, ServerPlayer player) {
        if (player != null) {
            CopperWireItem.onWireAction(player, payload.pos(), payload.pin(), payload.action(), payload.wire());
        }
    }

    /** 客户端在端子面板里点了「拆掉第 N 根线」。 */
    private static void onTerminalEdit(TerminalEditPayload payload, ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (player.distanceToSqr(payload.pos().getX() + 0.5D, payload.pos().getY() + 0.5D,
                payload.pos().getZ() + 0.5D) > 64.0D) {
            return;
        }
        if (player.level().getBlockEntity(payload.pos()) instanceof WireTerminalBlockEntity terminal) {
            if (payload.action() == 0) {
                boolean removed = terminal.removeCable(payload.index());
                player.sendSystemMessage(Component.translatable(removed
                                ? "msg.circuit_board.terminal_wire_removed"
                                : "msg.circuit_board.terminal_wire_none",
                        payload.index() + 1));
                return;
            }
            if (payload.action() == 1) {
                // 从端子这一头拆掉一根「板子针脚接过来」的线：板子那边那根也一起收掉
                List<WireTerminalBlockEntity.Drive> drives = terminal.drives();
                if (payload.index() < 0 || payload.index() >= drives.size()) {
                    player.sendSystemMessage(Component.translatable("msg.circuit_board.terminal_wire_none",
                            payload.index() + 1));
                    return;
                }
                WireTerminalBlockEntity.Drive drive = drives.get(payload.index());
                boolean onBoard = player.level().getBlockEntity(drive.board())
                        instanceof CircuitBoardBlockEntity board
                        && board.removeWireTo(drive.pin(), payload.pos());
                if (!onBoard) {
                    // 板子已经不在了（或者那根线早没了）：最少把这个端子的接法摘掉
                    terminal.removeDrive(drive.board(), drive.pin());
                }
                player.sendSystemMessage(Component.translatable("msg.circuit_board.terminal_pin_removed"));
            }
        }
    }

    /** 客户端在面板里用飞线点了两格（拉线 / 拆线）。 */
    private static void onFly(BoardFlyPayload payload, ServerPlayer player) {
        if (player == null) {
            return;
        }
        BlockEntity blockEntity = player.level().getBlockEntity(payload.pos());
        if (blockEntity instanceof CircuitBoardBlockEntity board) {
            board.applyFly(player, payload.a(), payload.b(), payload.action());
        }
    }
}
