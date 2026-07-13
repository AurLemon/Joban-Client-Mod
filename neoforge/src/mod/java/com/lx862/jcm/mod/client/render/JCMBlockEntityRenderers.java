package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.mtr.render.RenderAPGGlass;
import org.mtr.render.RenderPSDAPGDoor;

@EventBusSubscriber(modid = Constants.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class JCMBlockEntityRenderers {
    private JCMBlockEntityRenderers() {
    }

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(JCMBlockEntities.APG_DOOR_DRL.get(), context -> new RenderPSDAPGDoor<>(2));
        event.registerBlockEntityRenderer((BlockEntityType) JCMBlockEntities.APG_GLASS_DRL.get(), context -> new RenderAPGGlass());
        event.registerBlockEntityRenderer(JCMBlockEntities.BUTTERFLY_LIGHT.get(), ButterflyLightBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.DEPARTURE_TIMER.get(), DepartureTimerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.FARE_SAVER.get(), FareSaverBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.KCR_STATION_NAME_SIGN.get(), KCRStationNameSignBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.KCR_STATION_NAME_SIGN_STATION_COLOR.get(), KCRStationNameSignBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.PIDS_1A.get(), context -> new PidsBlockEntityRenderer<>(context, 186, 60, 0.01F, -0.47F, -0.155F, -0.130F, 0.0F));
        event.registerBlockEntityRenderer(JCMBlockEntities.LCD_PIDS.get(), context -> new PidsBlockEntityRenderer<>(context, 133, 72, 0.01F, -0.19F, -0.125F, -0.130F, 0.0F));
        event.registerBlockEntityRenderer(JCMBlockEntities.PIDS_PROJECTOR.get(), PidsProjectorBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.RV_PIDS.get(), context -> new PidsBlockEntityRenderer<>(context, 136, 76, 0.01F, -0.21F, -0.14F, -0.128F, 0.0F));
        event.registerBlockEntityRenderer(JCMBlockEntities.RV_PIDS_SIL_1.get(), context -> new PidsBlockEntityRenderer<>(context, 136, 76, 0.01F, -0.21F, -0.155F, -0.650F, 22.5F));
        event.registerBlockEntityRenderer(JCMBlockEntities.RV_PIDS_SIL_2.get(), context -> new PidsBlockEntityRenderer<>(context, 136, 76, 0.01F, -0.21F, -0.155F, -0.650F, 22.5F));
        event.registerBlockEntityRenderer(JCMBlockEntities.SIGNAL_LIGHT_INVERTED_RED_ABOVE.get(), context -> new SignalLightInvertedBlockEntityRenderer(context, 0xFF0000FF, true));
        event.registerBlockEntityRenderer(JCMBlockEntities.SIGNAL_LIGHT_INVERTED_RED_BELOW.get(), context -> new SignalLightInvertedBlockEntityRenderer(context, 0xFF00FF00, false));
        event.registerBlockEntityRenderer(JCMBlockEntities.SIGNAL_LIGHT_RED_BELOW.get(), StaticSignalLightBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.SIGNAL_LIGHT_RED_TOP.get(), StaticSignalLightBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.SIGNAL_LIGHT_BLUE.get(), StaticSignalLightBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.SIGNAL_LIGHT_GREEN.get(), StaticSignalLightBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(JCMBlockEntities.STATION_NAME_STANDING.get(), StationNameStandingBlockEntityRenderer::new);
    }
}
