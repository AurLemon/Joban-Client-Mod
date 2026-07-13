package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.client.JCMClientScreens;
import com.lx862.jcm.mod.networking.payload.FareSaverSavePayload;
import com.lx862.jcm.mod.networking.payload.ButterflyLightSavePayload;
import com.lx862.jcm.mod.networking.payload.OpenClassicEnquiryScreenPayload;
import com.lx862.jcm.mod.networking.payload.OpenFareSaverScreenPayload;
import com.lx862.jcm.mod.networking.payload.OpenButterflyLightScreenPayload;
import com.lx862.jcm.mod.networking.payload.OpenOperatorButtonScreenPayload;
import com.lx862.jcm.mod.networking.payload.OpenPidsConfigScreenPayload;
import com.lx862.jcm.mod.networking.payload.OpenPidsProjectorScreenPayload;
import com.lx862.jcm.mod.networking.payload.OpenSoundLooperScreenPayload;
import com.lx862.jcm.mod.networking.payload.OpenSubsidyMachineScreenPayload;
import com.lx862.jcm.mod.networking.payload.OperatorButtonSavePayload;
import com.lx862.jcm.mod.networking.payload.MtrDataPayload;
import com.lx862.jcm.mod.networking.payload.PidsProjectorSavePayload;
import com.lx862.jcm.mod.networking.payload.PidsSavePayload;
import com.lx862.jcm.mod.networking.payload.RequestMtrDataPayload;
import com.lx862.jcm.mod.networking.payload.RequestStopsDataPayload;
import com.lx862.jcm.mod.networking.payload.SoundLooperSavePayload;
import com.lx862.jcm.mod.networking.payload.StopsDataPayload;
import com.lx862.jcm.mod.networking.payload.SubsidyMachineSavePayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import java.util.function.Consumer;

public final class NeoForgeNetworking {
    private static final String NETWORK_VERSION = "1";
    private static Consumer<Object> serverSender = payload -> PacketDistributor.sendToServer((CustomPacketPayload) payload);

    private NeoForgeNetworking() {
    }

    public static void registerClient() {
    }

    public static void sendToServer(CustomPacketPayload payload) {
        serverSender.accept(payload);
    }

    static void setServerSenderForTest(Consumer<Object> sender) {
        serverSender = sender;
    }

    static void resetServerSenderForTest() {
        serverSender = payload -> PacketDistributor.sendToServer((CustomPacketPayload) payload);
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(NETWORK_VERSION);
        registrar.playToClient(OpenClassicEnquiryScreenPayload.TYPE, OpenClassicEnquiryScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenClassicEnquiryScreen);
        registrar.playToClient(OpenFareSaverScreenPayload.TYPE, OpenFareSaverScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenFareSaverScreen);
        registrar.playToServer(FareSaverSavePayload.TYPE, FareSaverSavePayload.STREAM_CODEC, NeoForgeNetworking::handleSaveFareSaver);
        registrar.playToClient(OpenButterflyLightScreenPayload.TYPE, OpenButterflyLightScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenButterflyLightScreen);
        registrar.playToServer(ButterflyLightSavePayload.TYPE, ButterflyLightSavePayload.STREAM_CODEC, NeoForgeNetworking::handleSaveButterflyLight);
        registrar.playToClient(OpenOperatorButtonScreenPayload.TYPE, OpenOperatorButtonScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenOperatorButtonScreen);
        registrar.playToServer(OperatorButtonSavePayload.TYPE, OperatorButtonSavePayload.STREAM_CODEC, NeoForgeNetworking::handleSaveOperatorButton);
        registrar.playToClient(OpenPidsConfigScreenPayload.TYPE, OpenPidsConfigScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenPidsConfigScreen);
        registrar.playToServer(PidsSavePayload.TYPE, PidsSavePayload.STREAM_CODEC, NeoForgeNetworking::handleSavePids);
        registrar.playToClient(OpenPidsProjectorScreenPayload.TYPE, OpenPidsProjectorScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenPidsProjectorScreen);
        registrar.playToServer(PidsProjectorSavePayload.TYPE, PidsProjectorSavePayload.STREAM_CODEC, NeoForgeNetworking::handleSavePidsProjector);
        registrar.playToClient(OpenSoundLooperScreenPayload.TYPE, OpenSoundLooperScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenSoundLooperScreen);
        registrar.playToServer(SoundLooperSavePayload.TYPE, SoundLooperSavePayload.STREAM_CODEC, NeoForgeNetworking::handleSaveSoundLooper);
        registrar.playToClient(OpenSubsidyMachineScreenPayload.TYPE, OpenSubsidyMachineScreenPayload.STREAM_CODEC, NeoForgeNetworking::handleOpenSubsidyMachineScreen);
        registrar.playToServer(SubsidyMachineSavePayload.TYPE, SubsidyMachineSavePayload.STREAM_CODEC, NeoForgeNetworking::handleSaveSubsidyMachine);
        registrar.playToServer(RequestStopsDataPayload.TYPE, RequestStopsDataPayload.STREAM_CODEC, NeoForgeNetworking::handleRequestStopsData);
        registrar.playToClient(StopsDataPayload.TYPE, StopsDataPayload.STREAM_CODEC, NeoForgeNetworking::handleStopsData);
        registrar.playToServer(RequestMtrDataPayload.TYPE, RequestMtrDataPayload.STREAM_CODEC, NeoForgeNetworking::handleRequestMtrData);
        registrar.playToClient(MtrDataPayload.TYPE, MtrDataPayload.STREAM_CODEC, NeoForgeNetworking::handleMtrData);
    }

    private static void handleOpenButterflyLightScreen(OpenButterflyLightScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openButterflyLight(payload.blockPos(), payload.secondsToBlink()));
    }

    private static void handleOpenClassicEnquiryScreen(OpenClassicEnquiryScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openClassicEnquiry(payload.blockPos(), payload.entries(), payload.remainingBalance()));
    }

    private static void handleOpenFareSaverScreen(OpenFareSaverScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openFareSaver(payload.blockPos(), payload.prefix(), payload.discount()));
    }

    private static void handleOpenSubsidyMachineScreen(OpenSubsidyMachineScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openSubsidyMachine(payload.blockPos(), payload.subsidyAmount(), payload.cooldown()));
    }

    private static void handleOpenOperatorButtonScreen(OpenOperatorButtonScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openOperatorButton(payload.blockPos(), payload.keyRequirements()));
    }

    private static void handleOpenPidsConfigScreen(OpenPidsConfigScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openPidsConfig(
                payload.blockPos(),
                payload.pidsType(),
                payload.customMessages(),
                payload.rowHidden(),
                payload.hidePlatformNumber(),
                payload.presetId(),
                payload.platformIds()));
    }

    private static void handleOpenPidsProjectorScreen(OpenPidsProjectorScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openPidsProjectorConfig(
                payload.blockPos(),
                payload.pidsType(),
                payload.customMessages(),
                payload.rowHidden(),
                payload.hidePlatformNumber(),
                payload.presetId(),
                payload.platformIds(),
                payload.offsetX(),
                payload.offsetY(),
                payload.offsetZ(),
                payload.rotateX(),
                payload.rotateY(),
                payload.rotateZ(),
                payload.scale()));
    }

    private static void handleOpenSoundLooperScreen(OpenSoundLooperScreenPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> JCMClientScreens.openSoundLooper(
                payload.blockPos(),
                payload.corner1(),
                payload.corner2(),
                payload.soundId(),
                payload.soundCategory(),
                payload.repeatTick(),
                payload.volume(),
                payload.needRedstone(),
                payload.limitRange()));
    }

    private static void handleSaveButterflyLight(ButterflyLightSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ButterflyLightPayloadHandler.handleSave(payload, context));
    }

    private static void handleSaveFareSaver(FareSaverSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> FareSaverPayloadHandler.handleSave(payload, context));
    }

    private static void handleSaveOperatorButton(OperatorButtonSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> OperatorButtonPayloadHandler.handleSave(payload, context));
    }

    private static void handleSavePids(PidsSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> PidsPayloadHandler.handleSave(payload, context));
    }

    private static void handleSavePidsProjector(PidsProjectorSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> PidsProjectorPayloadHandler.handleSave(payload, context));
    }

    private static void handleSaveSoundLooper(SoundLooperSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> SoundLooperPayloadHandler.handleSave(payload, context));
    }

    private static void handleSaveSubsidyMachine(SubsidyMachineSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> SubsidyMachinePayloadHandler.handleSave(payload, context));
    }

    private static void handleRequestStopsData(RequestStopsDataPayload payload, IPayloadContext context) {
        ScriptingPayloadHandler.handleRequestStopsData(payload, context);
    }

    private static void handleStopsData(StopsDataPayload payload, IPayloadContext context) {
        ScriptingPayloadHandler.handleStopsData(payload, context);
    }

    private static void handleRequestMtrData(RequestMtrDataPayload payload, IPayloadContext context) {
        ScriptingPayloadHandler.handleRequestMtrData(payload, context);
    }

    private static void handleMtrData(MtrDataPayload payload, IPayloadContext context) {
        ScriptingPayloadHandler.handleMtrData(payload, context);
    }
}
