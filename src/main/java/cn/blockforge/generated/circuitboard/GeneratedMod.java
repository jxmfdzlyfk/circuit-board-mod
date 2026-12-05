package cn.blockforge.generated.circuitboard;

import cn.blockforge.generated.circuitboard.client.BoardClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** 模组入口：注册所有对象 + 建网络频道；客户端再额外接上界面和渲染器。 */
@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "circuit_board";

    public GeneratedMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.register(modBus);
        ModNetwork.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            BoardClient.init(modBus);
        }
    }
}
