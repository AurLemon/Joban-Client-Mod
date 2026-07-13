package com.lx862.jcm.mod.registry;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.block.entity.APGDoorDRLBlockEntity;
import com.lx862.jcm.mod.block.entity.APGGlassDRLBlockEntity;
import com.lx862.jcm.mod.block.entity.AutoIronDoorBlockEntity;
import com.lx862.jcm.mod.block.entity.DepartureTimerBlockEntity;
import com.lx862.jcm.mod.block.entity.KCRStationNameSignBlockEntity;
import com.lx862.jcm.mod.block.entity.LCDPIDSBlockEntity;
import com.lx862.jcm.mod.block.entity.PIDS1ABlockEntity;
import com.lx862.jcm.mod.block.entity.PIDSProjectorBlockEntity;
import com.lx862.jcm.mod.block.entity.RVPIDSBlockEntity;
import com.lx862.jcm.mod.block.entity.RVPIDSSIL1BlockEntity;
import com.lx862.jcm.mod.block.entity.RVPIDSSIL2BlockEntity;
import com.lx862.jcm.mod.block.entity.SignalLightInvertedBlockEntity;
import com.lx862.jcm.mod.block.entity.StationNameStandingBlockEntity;
import com.lx862.jcm.mod.block.entity.StaticSignalLightBlockEntity;
import com.lx862.jcm.mod.blockentity.ButterflyLightBlockEntity;
import com.lx862.jcm.mod.blockentity.FareSaverBlockEntity;
import com.lx862.jcm.mod.blockentity.OperatorButtonBlockEntity;
import com.lx862.jcm.mod.blockentity.SoundLooperBlockEntity;
import com.lx862.jcm.mod.blockentity.SubsidyMachineBlockEntity;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class JCMBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FareSaverBlockEntity>> FARE_SAVER =
            BLOCK_ENTITY_TYPES.register(
                    "faresaver_1",
                    () -> BlockEntityType.Builder.of(FareSaverBlockEntity::new, JCMBlocks.FARE_SAVER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<APGDoorDRLBlockEntity>> APG_DOOR_DRL =
            BLOCK_ENTITY_TYPES.register(
                    "apg_door_1",
                    () -> BlockEntityType.Builder.of(APGDoorDRLBlockEntity::new, JCMBlocks.APG_DOOR_DRL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<APGGlassDRLBlockEntity>> APG_GLASS_DRL =
            BLOCK_ENTITY_TYPES.register(
                    "apg_glass_1",
                    () -> BlockEntityType.Builder.of(APGGlassDRLBlockEntity::new, JCMBlocks.APG_GLASS_DRL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoIronDoorBlockEntity>> AUTO_IRON_DOOR =
            BLOCK_ENTITY_TYPES.register(
                    "auto_iron_door",
                    () -> BlockEntityType.Builder.of(AutoIronDoorBlockEntity::new, JCMBlocks.AUTO_IRON_DOOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ButterflyLightBlockEntity>> BUTTERFLY_LIGHT =
            BLOCK_ENTITY_TYPES.register(
                    "butterfly_light",
                    () -> BlockEntityType.Builder.of(ButterflyLightBlockEntity::new, JCMBlocks.BUTTERFLY_LIGHT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DepartureTimerBlockEntity>> DEPARTURE_TIMER =
            BLOCK_ENTITY_TYPES.register(
                    "departure_timer",
                    () -> BlockEntityType.Builder.of(DepartureTimerBlockEntity::new, JCMBlocks.DEPARTURE_TIMER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KCRStationNameSignBlockEntity>> KCR_STATION_NAME_SIGN =
            BLOCK_ENTITY_TYPES.register(
                    "kcr_name_sign",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new KCRStationNameSignBlockEntity(pos, state, false),
                            JCMBlocks.KCR_NAME_SIGN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KCRStationNameSignBlockEntity>> KCR_STATION_NAME_SIGN_STATION_COLOR =
            BLOCK_ENTITY_TYPES.register(
                    "kcr_name_sign_station_color",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new KCRStationNameSignBlockEntity(pos, state, true),
                            JCMBlocks.KCR_NAME_SIGN_STATION_COLOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SubsidyMachineBlockEntity>> SUBSIDY_MACHINE =
            BLOCK_ENTITY_TYPES.register(
                    "subsidy_machine",
                    () -> BlockEntityType.Builder.of(SubsidyMachineBlockEntity::new, JCMBlocks.SUBSIDY_MACHINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OperatorButtonBlockEntity>> OPERATOR_BUTTON =
            BLOCK_ENTITY_TYPES.register(
                    "operator_button",
                    () -> BlockEntityType.Builder.of(OperatorButtonBlockEntity::new, JCMBlocks.OPERATOR_BUTTON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoundLooperBlockEntity>> SOUND_LOOPER =
            BLOCK_ENTITY_TYPES.register(
                    "sound_looper",
                    () -> BlockEntityType.Builder.of(SoundLooperBlockEntity::new, JCMBlocks.SOUND_LOOPER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LCDPIDSBlockEntity>> LCD_PIDS =
            BLOCK_ENTITY_TYPES.register(
                    "pids_4a",
                    () -> BlockEntityType.Builder.of(LCDPIDSBlockEntity::new, JCMBlocks.LCD_PIDS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PIDS1ABlockEntity>> PIDS_1A =
            BLOCK_ENTITY_TYPES.register(
                    "pids_4",
                    () -> BlockEntityType.Builder.of(PIDS1ABlockEntity::new, JCMBlocks.PIDS_1A.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PIDSProjectorBlockEntity>> PIDS_PROJECTOR =
            BLOCK_ENTITY_TYPES.register(
                    "pids_projector",
                    () -> BlockEntityType.Builder.of(PIDSProjectorBlockEntity::new, JCMBlocks.PIDS_PROJECTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalLightInvertedBlockEntity>> SIGNAL_LIGHT_INVERTED_RED_ABOVE =
            registerSignalLightInverted("signal_light_inverted_1", JCMBlocks.SIGNAL_LIGHT_INVERTED_1);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalLightInvertedBlockEntity>> SIGNAL_LIGHT_INVERTED_RED_BELOW =
            registerSignalLightInverted("signal_light_inverted_2", JCMBlocks.SIGNAL_LIGHT_INVERTED_2);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticSignalLightBlockEntity>> SIGNAL_LIGHT_RED_BELOW =
            registerStaticSignalLight("signal_light_red_1", JCMBlocks.SIGNAL_LIGHT_RED_1, StaticSignalLightBlockEntity.SignalType.RED_BELOW);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticSignalLightBlockEntity>> SIGNAL_LIGHT_RED_TOP =
            registerStaticSignalLight("signal_light_red_2", JCMBlocks.SIGNAL_LIGHT_RED_2, StaticSignalLightBlockEntity.SignalType.RED_TOP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticSignalLightBlockEntity>> SIGNAL_LIGHT_BLUE =
            registerStaticSignalLight("signal_light_blue", JCMBlocks.SIGNAL_LIGHT_BLUE, StaticSignalLightBlockEntity.SignalType.BLUE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticSignalLightBlockEntity>> SIGNAL_LIGHT_GREEN =
            registerStaticSignalLight("signal_light_green", JCMBlocks.SIGNAL_LIGHT_GREEN, StaticSignalLightBlockEntity.SignalType.GREEN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StationNameStandingBlockEntity>> STATION_NAME_STANDING =
            BLOCK_ENTITY_TYPES.register(
                    "station_name_tall_stand",
                    () -> BlockEntityType.Builder.of(StationNameStandingBlockEntity::new, JCMBlocks.STATION_NAME_STANDING.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RVPIDSBlockEntity>> RV_PIDS =
            BLOCK_ENTITY_TYPES.register(
                    "pids_5",
                    () -> BlockEntityType.Builder.of(RVPIDSBlockEntity::new, JCMBlocks.RV_PIDS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RVPIDSSIL1BlockEntity>> RV_PIDS_SIL_1 =
            BLOCK_ENTITY_TYPES.register(
                    "pids_rv_sil",
                    () -> BlockEntityType.Builder.of(RVPIDSSIL1BlockEntity::new, JCMBlocks.RV_PIDS_SIL_1.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RVPIDSSIL2BlockEntity>> RV_PIDS_SIL_2 =
            BLOCK_ENTITY_TYPES.register(
                    "pids_rv_sil_2",
                    () -> BlockEntityType.Builder.of(RVPIDSSIL2BlockEntity::new, JCMBlocks.RV_PIDS_SIL_2.get()).build(null));

    private JCMBlockEntities() {
    }

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalLightInvertedBlockEntity>> registerSignalLightInverted(
            String id,
            DeferredHolder<Block, ? extends Block> block) {
        AtomicReference<DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalLightInvertedBlockEntity>>> holderRef = new AtomicReference<>();
        DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalLightInvertedBlockEntity>> holder = BLOCK_ENTITY_TYPES.register(
                id,
                () -> BlockEntityType.Builder.of(
                        (pos, state) -> new SignalLightInvertedBlockEntity(holderRef.get().get(), pos, state),
                        block.get()).build(null));
        holderRef.set(holder);
        return holder;
    }

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticSignalLightBlockEntity>> registerStaticSignalLight(
            String id,
            DeferredHolder<Block, ? extends Block> block,
            StaticSignalLightBlockEntity.SignalType signalType) {
        AtomicReference<DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticSignalLightBlockEntity>>> holderRef = new AtomicReference<>();
        DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticSignalLightBlockEntity>> holder = BLOCK_ENTITY_TYPES.register(
                id,
                () -> BlockEntityType.Builder.of(
                        (pos, state) -> new StaticSignalLightBlockEntity(holderRef.get().get(), signalType, pos, state),
                        block.get()).build(null));
        holderRef.set(holder);
        return holder;
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
