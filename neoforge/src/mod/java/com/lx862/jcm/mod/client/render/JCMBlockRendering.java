package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.registry.JCMBlocks;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.mtr.MTRClient;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class JCMBlockRendering {
    private JCMBlockRendering() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.APG_DOOR_DRL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.APG_GLASS_DRL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.APG_GLASS_END_DRL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.AUTO_IRON_DOOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.BUFFER_STOP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.BUTTERFLY_LIGHT.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.CIRCLE_WALL_1.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.CIRCLE_WALL_2.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.CIRCLE_WALL_3.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.CIRCLE_WALL_4.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.CIRCLE_WALL_5.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.CIRCLE_WALL_6.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.FARE_SAVER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.FIRE_ALARM.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.HELPLINE_1.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.HELPLINE_2.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.HELPLINE_HKWK.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.HELPLINE_STANDING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.HELPLINE_STANDING_EAL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.HELPLINE_STANDING_TKL.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.KCR_EMG_STOP_SIGN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.KCR_NAME_SIGN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.KCR_NAME_SIGN_STATION_COLOR.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.MTR_ENQUIRY_MACHINE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.MTR_TRESPASS_SIGN.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.RV_ENQUIRY_MACHINE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.RV_PIDS_SIL_1.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.RV_PIDS_SIL_2.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.SIL_EMG_STOP_BUTTON.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.SPOT_LAMP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.STATION_NAME_STANDING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.SUBSIDY_MACHINE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.THALES_TICKET_BARRIER_BARE.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.THALES_TICKET_BARRIER_ENTRANCE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.THALES_TICKET_BARRIER_EXIT.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.TML_EMG_STOP_BUTTON.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(JCMBlocks.WATER_MACHINE.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (blockState, blockAndTintGetter, blockPos, tintIndex) -> blockPos == null ? -1 : MTRClient.getStationColor(blockPos),
                JCMBlocks.KCR_NAME_SIGN_STATION_COLOR.get(),
                JCMBlocks.STATION_NAME_STANDING.get(),
                JCMBlocks.STATION_CEILING_WRL_STATION_COLOR.get(),
                JCMBlocks.STATION_CEILING_WRL_SINGLE_STATION_COLOR.get());
    }
}
