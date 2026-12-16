package com.oceastra.oceastra_broom.network;

import com.oceastra.oceastra_broom.network.packet.*;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class PacketRegister {
    // 定义一个网络版本号。当你的Payload数据结构发生不兼容的改变时，应修改此版本号。
    private static final String PROTOCOL_VERSION = "1";

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        // 注册为从客户端到服务端 (ToServer)，并且在游玩阶段 (play) 发送
        registrar.playToServer(
                C2SModKeyPacket.TYPE,           // Payload 类型
                C2SModKeyPacket.STREAM_CODEC,   // Payload 编解码器
                C2SModKeyPacket::handle
        );

        registrar.playToServer(
                C2SBroomSyncPacket.TYPE,
                C2SBroomSyncPacket.STREAM_CODEC,
                C2SBroomSyncPacket::handle
        );

        registrar.playToServer(
                C2SDismountPacket.TYPE,
                C2SDismountPacket.STREAM_CODEC,
                C2SDismountPacket::handle
        );

        registrar.playToServer(
                C2SChangeModePacket.TYPE,
                C2SChangeModePacket.STREAM_CODEC,
                C2SChangeModePacket::handle
        );

        registrar.playToClient(
                S2CBroomSyncPacket.TYPE,
                S2CBroomSyncPacket.STREAM_CODEC,
                S2CBroomSyncPacket::handle
        );

        registrar.playToClient(
                S2CConfigSyncPacket.TYPE,
                S2CConfigSyncPacket.STREAM_CODEC,
                S2CConfigSyncPacket::handle
        );

        registrar.playToServer(
                C2SBroomActionPacket.TYPE,
                C2SBroomActionPacket.STREAM_CODEC,
                C2SBroomActionPacket::handle
        );
    }
}
