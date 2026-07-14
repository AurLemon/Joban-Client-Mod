package com.lx862.jcm.mod.registry;

import com.lx862.jcm.mod.block.APGDoorDRLBlock;
import com.lx862.jcm.mod.block.APGGlassDRLBlock;
import com.lx862.jcm.mod.block.APGGlassEndDRLBlock;
import com.lx862.jcm.mod.block.AutoIronDoorBlock;
import com.lx862.jcm.mod.block.ButterflyLightBlock;
import com.lx862.jcm.mod.block.DepartureTimerBlock;
import com.lx862.jcm.mod.block.FareSaverBlock;
import com.lx862.jcm.mod.block.FireAlarmBlock;
import com.lx862.jcm.mod.block.KCRStationNameSignBlock;
import com.lx862.jcm.mod.block.LightBlock;
import com.lx862.jcm.mod.block.LightLanternBlock;
import com.lx862.jcm.mod.block.KCREnquiryMachineBlock;
import com.lx862.jcm.mod.block.MTREnquiryMachineBlock;
import com.lx862.jcm.mod.block.MTREnquiryMachineWallBlock;
import com.lx862.jcm.mod.block.LCDPIDSBlock;
import com.lx862.jcm.mod.block.OperatorButtonBlock;
import com.lx862.jcm.mod.block.PIDS1ABlock;
import com.lx862.jcm.mod.block.PIDSProjectorBlock;
import com.lx862.jcm.mod.block.RVPIDSBlock;
import com.lx862.jcm.mod.block.RVPIDSPole;
import com.lx862.jcm.mod.block.RVPIDSSIL1Block;
import com.lx862.jcm.mod.block.RVPIDSSIL2Block;
import com.lx862.jcm.mod.block.RVEnquiryMachineBlock;
import com.lx862.jcm.mod.block.SoundLooperBlock;
import com.lx862.jcm.mod.block.SpotLampBlock;
import com.lx862.jcm.mod.block.StationNameStandingBlock;
import com.lx862.jcm.mod.block.SubsidyMachineBlock;
import com.lx862.jcm.mod.block.ThalesTicketBarrier;
import com.lx862.jcm.mod.block.ThalesTicketBarrierBareBlock;
import com.lx862.jcm.mod.Constants;
import com.mojang.serialization.MapCodec;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class JCMBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Constants.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MOD_ID);
    private static final Map<String, DeferredItem<BlockItem>> MVP_ITEMS = new LinkedHashMap<>();
    private static final Set<String> PIDS_ITEM_IDS = Set.of(
            "lcd_pids",
            "pids_1a",
            "pids_projector",
            "rv_pids",
            "rv_pids_pole",
            "rv_pids_sil_1",
            "rv_pids_sil_2");
    private static final float METAL_STRENGTH_LIGHT = 1.5F;

    public static final DeferredBlock<Block> APG_DOOR_DRL = registerBlockOnly("apg_door_drl", () -> new APGDoorDRLBlock(baseProperties(4.0F)));
    public static final DeferredBlock<Block> APG_GLASS_DRL = registerBlockOnly("apg_glass_drl", () -> new APGGlassDRLBlock(baseProperties(4.0F)));
    public static final DeferredBlock<Block> APG_GLASS_END_DRL = registerBlockOnly("apg_glass_end_drl", () -> new APGGlassEndDRLBlock(baseProperties(4.0F)));
    public static final DeferredBlock<Block> AUTO_IRON_DOOR = registerAutoIronDoorBlock("auto_iron_door", 4.0F);
    public static final DeferredBlock<Block> BUFFER_STOP = registerFacingBlock("buffer_stop", 4.0F);
    public static final DeferredBlock<Block> BUTTERFLY_LIGHT = registerButterflyLightBlock("butterfly_light", 3.0F);
    public static final DeferredBlock<Block> CEILING_SLANTED = registerFacingBlock("ceiling_slanted", 2.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_1 = registerFacingBlock("circle_wall_1", 8.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_2 = registerFacingBlock("circle_wall_2", 8.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_3 = registerFacingBlock("circle_wall_3", 8.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_4 = registerFacingBlock("circle_wall_4", 8.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_5 = registerFacingBlock("circle_wall_5", 8.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_6 = registerFacingBlock("circle_wall_6", 8.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_7 = registerFacingBlock("circle_wall_7", 8.0F);
    public static final DeferredBlock<Block> DEPARTURE_POLE = registerFacingBlock("departure_pole", 3.0F);
    public static final DeferredBlock<Block> DEPARTURE_TIMER = registerDepartureTimerBlock("departure_timer", 3.0F);
    public static final DeferredBlock<Block> EXIT_SIGN_EVEN = registerFacingLeftBlock("exit_sign_even", METAL_STRENGTH_LIGHT);
    public static final DeferredBlock<Block> EXIT_SIGN_ODD = registerFacingBlock("exit_sign_odd", METAL_STRENGTH_LIGHT);
    public static final DeferredBlock<Block> FARE_SAVER = registerFareSaverBlock("fare_saver", 4.0F);
    public static final DeferredBlock<Block> FIRE_ALARM = registerFireAlarmBlock("fire_alarm", METAL_STRENGTH_LIGHT);
    public static final DeferredBlock<Block> HELPLINE_1 = registerFacingBlock("helpline_1", METAL_STRENGTH_LIGHT);
    public static final DeferredBlock<Block> HELPLINE_2 = registerFacingBlock("helpline_2", METAL_STRENGTH_LIGHT);
    public static final DeferredBlock<Block> HELPLINE_HKWK = registerFacingBlock("helpline_hkwk", 4.0F);
    public static final DeferredBlock<Block> HELPLINE_STANDING = registerFacingThirdBlock("helpline_standing", 4.0F);
    public static final DeferredBlock<Block> HELPLINE_STANDING_EAL = registerFacingHalfBlock("helpline_standing_eal", 4.0F);
    public static final DeferredBlock<Block> HELPLINE_STANDING_TKL = registerFacingThirdBlock("helpline_standing_tkl", 4.0F);
    public static final DeferredBlock<Block> KCR_EMG_STOP_SIGN = registerFacingRightBlock("kcr_emg_stop_sign", 4.0F);
    public static final DeferredBlock<Block> KCR_ENQUIRY_MACHINE = registerKcrEnquiryMachineBlock("kcr_enquiry_machine", 4.0F);
    public static final DeferredBlock<Block> KCR_NAME_SIGN = registerKcrNameSignBlock("kcr_name_sign", 4.0F, false);
    public static final DeferredBlock<Block> KCR_NAME_SIGN_STATION_COLOR = registerKcrNameSignBlock("kcr_name_sign_station_color", 4.0F, true);
    public static final DeferredBlock<Block> KCR_TRESPASS_SIGN = registerFacingLeftBlock("kcr_trespass_sign", 4.0F);
    public static final DeferredBlock<Block> LCD_PIDS = registerLcdPidsBlock("lcd_pids");
    public static final DeferredBlock<Block> LIGHT_BLOCK = registerBehaviorLightBlock("light_block", 1.0F);
    public static final DeferredBlock<Block> LIGHT_LANTERN = registerLightLanternBlock("light_lantern", 4.0F);
    public static final DeferredBlock<Block> LRT_INTER_CAR_BARRIER_LEFT = registerFacingBlock("lrt_inter_car_barrier_left", 4.0F);
    public static final DeferredBlock<Block> LRT_INTER_CAR_BARRIER_MIDDLE = registerFacingBlock("lrt_inter_car_barrier_middle", 4.0F);
    public static final DeferredBlock<Block> LRT_INTER_CAR_BARRIER_RIGHT = registerFacingBlock("lrt_inter_car_barrier_right", 4.0F);
    public static final DeferredBlock<Block> LRT_TRESPASS_SIGN = registerFacingHalfBlock("lrt_trespass_sign", 4.0F);
    public static final DeferredBlock<Block> MTR_ENQUIRY_MACHINE_WALL = registerMtrEnquiryMachineWallBlock("mtr_enquiry_machine_wall", 4.0F);
    public static final DeferredBlock<Block> MTR_ENQUIRY_MACHINE = registerMtrEnquiryMachineBlock("mtr_enquiry_machine", 4.0F);
    public static final DeferredBlock<Block> MTR_STAIRS = registerStairsBlock("mtr_stairs", 4.0F);
    public static final DeferredBlock<Block> MTR_TRESPASS_SIGN = registerFacingLeftBlock("mtr_trespass_sign", 4.0F);
    public static final DeferredBlock<Block> OPERATOR_BUTTON = registerOperatorButtonBlock("operator_button", 1.0F, 40);
    public static final DeferredBlock<Block> PIDS_1A = registerPids1ABlock("pids_1a");
    public static final DeferredBlock<Block> PIDS_PROJECTOR = registerPidsProjectorBlock("pids_projector");
    public static final DeferredBlock<Block> RV_PIDS = registerRvPidsBlock("rv_pids");
    public static final DeferredBlock<Block> RV_PIDS_POLE = registerRvPidsPoleBlock("rv_pids_pole");
    public static final DeferredBlock<Block> RV_PIDS_SIL_1 = registerRvPidsSil1Block("rv_pids_sil_1");
    public static final DeferredBlock<Block> RV_PIDS_SIL_2 = registerRvPidsSil2Block("rv_pids_sil_2");
    public static final DeferredBlock<Block> RV_ENQUIRY_MACHINE = registerRvEnquiryMachineBlock("rv_enquiry_machine", 4.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_BLUE = registerSignalLightBlock("signal_light_blue", 4.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_GREEN = registerSignalLightBlock("signal_light_green", 4.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_INVERTED_1 = registerSignalLightBlock("signal_light_inverted_1", 4.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_INVERTED_2 = registerSignalLightBlock("signal_light_inverted_2", 4.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_RED_1 = registerSignalLightBlock("signal_light_red_1", 4.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_RED_2 = registerSignalLightBlock("signal_light_red_2", 4.0F);
    public static final DeferredBlock<Block> SIL_EMG_STOP_BUTTON = registerFacingThirdBlock("sil_emg_stop_button", 4.0F);
    public static final DeferredBlock<Block> SOUND_LOOPER = registerSoundLooperBlock("sound_looper", 2.0F);
    public static final DeferredBlock<Block> SPOT_LAMP = register(
            "spot_lamp",
            () -> new SpotLampBlock(baseProperties(3.0F).lightLevel(state -> state.getValue(SpotLampBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<Block> STATION_CEILING_WRL = registerFacingLeftBlock("station_ceiling_wrl", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_POLE = registerFacingLeftSlabBlock("station_ceiling_wrl_pole", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_SINGLE = registerFacingBlock("station_ceiling_wrl_single", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_SINGLE_POLE = registerFacingSlabBlock("station_ceiling_wrl_single_pole", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_SINGLE_STATION_COLOR = registerFacingBlock("station_ceiling_wrl_single_station_color", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_STATION_COLOR = registerFacingLeftBlock("station_ceiling_wrl_station_color", 4.0F);
    public static final DeferredBlock<Block> STATION_NAME_STANDING = registerStationNameStandingBlock("station_name_standing", 4.0F);
    public static final DeferredBlock<Block> SUBSIDY_MACHINE = registerSubsidyMachineBlock("subsidy_machine", 4.0F);
    public static final DeferredBlock<Block> TCL_EMG_STOP_BUTTON = registerFacingBlock("tcl_emg_stop_button", 4.0F);
    public static final DeferredBlock<Block> THALES_TICKET_BARRIER_BARE = registerThalesTicketBarrierBareBlock("thales_ticket_barrier_bare", 4.0F);
    public static final DeferredBlock<Block> THALES_TICKET_BARRIER_ENTRANCE = registerThalesTicketBarrierBlock("thales_ticket_barrier_entrance", true);
    public static final DeferredBlock<Block> THALES_TICKET_BARRIER_EXIT = registerThalesTicketBarrierBlock("thales_ticket_barrier_exit", false);
    public static final DeferredBlock<Block> TML_EMG_STOP_BUTTON = registerFacingThirdBlock("tml_emg_stop_button", 4.0F);
    public static final DeferredBlock<Block> TRAIN_MODEL_E44 = registerFacingLeftBlock("train_model_e44", 0.5F);
    public static final DeferredBlock<Block> WATER_MACHINE = registerFacingHalfBlock("water_machine", 4.0F);

    private JCMBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(JCMBlocks::addCreativeTabItems);
    }

    private static DeferredBlock<Block> registerSimpleBlock(String name, float strength) {
        return register(name, () -> new Block(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingBlock(String name, float strength) {
        return register(name, () -> new FacingBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingLeftBlock(String name, float strength) {
        return register(name, () -> new FacingLeftBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingRightBlock(String name, float strength) {
        return register(name, () -> new FacingRightBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingHalfBlock(String name, float strength) {
        return register(name, () -> new FacingHalfBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingSideHalfBlock(String name, float strength) {
        return register(name, () -> new FacingSideHalfBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingSideHalfTouchingBlock(String name, float strength) {
        return register(name, () -> new FacingSideHalfTouchingBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingThirdBlock(String name, float strength) {
        return register(name, () -> new FacingThirdBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFareSaverBlock(String name, float strength) {
        return register(name, () -> new FareSaverBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFireAlarmBlock(String name, float strength) {
        return register(name, () -> new FireAlarmBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerLcdPidsBlock(String name) {
        return register(name, () -> new LCDPIDSBlock(baseProperties(2.0F).lightLevel(state -> 8)));
    }

    private static DeferredBlock<Block> registerKcrEnquiryMachineBlock(String name, float strength) {
        return register(name, () -> new KCREnquiryMachineBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerKcrNameSignBlock(String name, float strength, boolean stationColored) {
        return register(name, () -> new KCRStationNameSignBlock(baseProperties(strength), stationColored));
    }

    private static DeferredBlock<Block> registerOperatorButtonBlock(String name, float strength, int poweredDurationTicks) {
        return register(name, () -> new OperatorButtonBlock(baseProperties(strength), poweredDurationTicks));
    }

    private static DeferredBlock<Block> registerFacingSlabBlock(String name, float strength) {
        return register(name, () -> new FacingSlabBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingLeftSlabBlock(String name, float strength) {
        return register(name, () -> new FacingLeftSlabBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingExitOnLeftBlock(String name, float strength) {
        return register(name, () -> new FacingExitOnLeftBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerButterflyLightBlock(String name, float strength) {
        return register(name, () -> new ButterflyLightBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerCeilingBlock(String name, float strength) {
        return register(name, () -> new CeilingBooleanBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerBehaviorLightBlock(String name, float strength) {
        return register(name, () -> new LightBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerLightLanternBlock(String name, float strength) {
        return register(name, () -> new LightLanternBlock(baseProperties(strength).lightLevel(state -> state.getValue(LightLanternBlock.LIT) ? 15 : 0)));
    }

    private static DeferredBlock<Block> registerMtrEnquiryMachineBlock(String name, float strength) {
        return register(name, () -> new MTREnquiryMachineBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerDepartureTimerBlock(String name, float strength) {
        return register(name, () -> new DepartureTimerBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerMtrEnquiryMachineWallBlock(String name, float strength) {
        return register(name, () -> new MTREnquiryMachineWallBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerPids1ABlock(String name) {
        return register(name, () -> new PIDS1ABlock(baseProperties(2.0F).lightLevel(state -> 5)));
    }

    private static DeferredBlock<Block> registerPidsProjectorBlock(String name) {
        return register(name, () -> new PIDSProjectorBlock(baseProperties(2.0F).lightLevel(state -> 8)));
    }

    private static DeferredBlock<Block> registerRvPidsBlock(String name) {
        return register(name, () -> new RVPIDSBlock(baseProperties(2.0F).lightLevel(state -> 8)));
    }

    private static DeferredBlock<Block> registerRvPidsPoleBlock(String name) {
        return register(name, () -> new RVPIDSPole(baseProperties(2.0F)));
    }

    private static DeferredBlock<Block> registerRvPidsSil1Block(String name) {
        return register(name, () -> new RVPIDSSIL1Block(baseProperties(2.0F).lightLevel(state -> 8)));
    }

    private static DeferredBlock<Block> registerRvPidsSil2Block(String name) {
        return register(name, () -> new RVPIDSSIL2Block(baseProperties(2.0F).lightLevel(state -> 8)));
    }

    private static DeferredBlock<Block> registerSoundLooperBlock(String name, float strength) {
        return register(name, () -> new SoundLooperBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerRvEnquiryMachineBlock(String name, float strength) {
        return register(name, () -> new RVEnquiryMachineBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerSubsidyMachineBlock(String name, float strength) {
        return register(name, () -> new SubsidyMachineBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerStationNameStandingBlock(String name, float strength) {
        return register(name, () -> new StationNameStandingBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerLightBlock(String name, float strength, int lightLevel) {
        return register(name, () -> new Block(baseProperties(strength).lightLevel(state -> lightLevel)));
    }

    private static DeferredBlock<Block> registerDoorStateBlock(String name, float strength) {
        return register(name, () -> new DoorStateBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerAutoIronDoorBlock(String name, float strength) {
        return register(name, () -> new AutoIronDoorBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerStairsBlock(String name, float strength) {
        return register(name, () -> new MinimalStairsBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerSignalLightBlock(String name, float strength) {
        com.lx862.jcm.mod.block.SignalLightBlock.SignalLightType type = switch (name) {
            case "signal_light_inverted_1" -> com.lx862.jcm.mod.block.SignalLightBlock.SignalLightType.INVERTED_RED_ABOVE;
            case "signal_light_inverted_2" -> com.lx862.jcm.mod.block.SignalLightBlock.SignalLightType.INVERTED_RED_BELOW;
            case "signal_light_red_1" -> com.lx862.jcm.mod.block.SignalLightBlock.SignalLightType.RED_BELOW;
            case "signal_light_red_2" -> com.lx862.jcm.mod.block.SignalLightBlock.SignalLightType.RED_TOP;
            case "signal_light_green" -> com.lx862.jcm.mod.block.SignalLightBlock.SignalLightType.GREEN;
            default -> com.lx862.jcm.mod.block.SignalLightBlock.SignalLightType.BLUE;
        };
        return register(name, () -> new com.lx862.jcm.mod.block.SignalLightBlock(baseProperties(strength), type));
    }

    private static DeferredBlock<Block> registerThalesTicketBarrierBareBlock(String name, float strength) {
        return register(name, () -> new ThalesTicketBarrierBareBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerThalesTicketBarrierBlock(String name, boolean isEntrance) {
        return register(name, () -> new ThalesTicketBarrier(baseProperties(4.0F), isEntrance));
    }

    private static DeferredBlock<Block> register(String name, Supplier<Block> blockFactory) {
        DeferredBlock<Block> block = BLOCKS.register(name, blockFactory);
        DeferredItem<BlockItem> item = ITEMS.register(
                name,
                () -> new BlockItem(block.get(), new Item.Properties()));

        MVP_ITEMS.put(name, item);
        return block;
    }

    private static DeferredBlock<Block> registerBlockOnly(String name, Supplier<Block> blockFactory) {
        return BLOCKS.register(name, blockFactory);
    }

    private static BlockBehaviour.Properties baseProperties(float strength) {
        return BlockBehaviour.Properties.of()
                .strength(strength)
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            return;
        }

        addMainTabItems(event::accept);
    }

    static void addMainTabItems(Consumer<Item> consumer) {
        for (Supplier<? extends Item> item : MVP_ITEMS.values()) {
            consumer.accept(item.get());
        }
    }

    static void addPidsTabItems(Consumer<Item> consumer) {
        for (Map.Entry<String, DeferredItem<BlockItem>> entry : MVP_ITEMS.entrySet()) {
            if (PIDS_ITEM_IDS.contains(entry.getKey())) {
                consumer.accept(entry.getValue().get());
            }
        }
    }

    private static class FacingBlock extends HorizontalDirectionalBlock {
        private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        private final MapCodec<? extends FacingBlock> codec = MapCodec.unit(this);

        private FacingBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return codec;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
        }

        @Override
        protected BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        protected BlockState mirror(BlockState state, Mirror mirror) {
            return state.rotate(mirror.getRotation(state.getValue(FACING)));
        }
    }

    private static final class FacingHalfBlock extends FacingBlock {
        private FacingHalfBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(BlockStateProperties.DOUBLE_BLOCK_HALF);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockState state = super.getStateForPlacement(context);
            if (state == null || !context.getLevel().getBlockState(context.getClickedPos().above()).canBeReplaced(context)) {
                return null;
            }
            return state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        }

        @Override
        public void setPlacedBy(Level level, net.minecraft.core.BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (!level.isClientSide()) {
                level.setBlock(pos.above(), state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
            }
        }

        @Override
        public BlockState playerWillDestroy(Level level, net.minecraft.core.BlockPos pos, BlockState state, Player player) {
            if (!level.isClientSide()) {
                net.minecraft.core.BlockPos otherPos = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER
                        ? pos.above()
                        : pos.below();
                if (level.getBlockState(otherPos).is(this)) {
                    level.destroyBlock(otherPos, false);
                }
            }
            return super.playerWillDestroy(level, pos, state, player);
        }

        @Override
        protected BlockState updateShape(
                BlockState state,
                net.minecraft.core.Direction direction,
                BlockState neighborState,
                LevelAccessor level,
                net.minecraft.core.BlockPos pos,
                net.minecraft.core.BlockPos neighborPos) {
            DoubleBlockHalf half = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF);
            if ((half == DoubleBlockHalf.LOWER && direction == net.minecraft.core.Direction.UP)
                    || (half == DoubleBlockHalf.UPPER && direction == net.minecraft.core.Direction.DOWN)) {
                return neighborState.is(this) ? super.updateShape(state, direction, neighborState, level, pos, neighborPos)
                        : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
            }
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        }
    }

    private static final class FacingLeftBlock extends FacingBlock {
        private static final BooleanProperty LEFT = BooleanProperty.create("left");

        private FacingLeftBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(LEFT, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(LEFT);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(LEFT, true);
        }
    }

    private static final class FacingRightBlock extends FacingBlock {
        private static final BooleanProperty RIGHT = BooleanProperty.create("right");

        private FacingRightBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(RIGHT, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(RIGHT);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(RIGHT, true);
        }
    }

    private static final class FacingSlabBlock extends FacingBlock {
        private static final BooleanProperty IS_SLAB = BooleanProperty.create("is_slab");

        private FacingSlabBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(IS_SLAB, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(IS_SLAB);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(IS_SLAB, false);
        }
    }

    private static final class FacingLeftSlabBlock extends FacingBlock {
        private static final BooleanProperty LEFT = BooleanProperty.create("left");
        private static final BooleanProperty IS_SLAB = BooleanProperty.create("is_slab");

        private FacingLeftSlabBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(LEFT, true).setValue(IS_SLAB, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(LEFT, IS_SLAB);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context)
                    .setValue(LEFT, true)
                    .setValue(IS_SLAB, false);
        }
    }

    private static final class FacingExitOnLeftBlock extends FacingBlock {
        private static final BooleanProperty EXIT_ON_LEFT = BooleanProperty.create("exit_on_left");

        private FacingExitOnLeftBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(EXIT_ON_LEFT, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(EXIT_ON_LEFT);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(EXIT_ON_LEFT, true);
        }
    }

    private static final class FacingThirdBlock extends FacingBlock {
        private static final EnumProperty<ThirdPart> THIRD = EnumProperty.create("third", ThirdPart.class);

        private FacingThirdBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(THIRD, ThirdPart.LOWER));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(THIRD);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(THIRD, ThirdPart.LOWER);
        }
    }

    private static class FacingSideHalfBlock extends FacingBlock {
        private static final EnumProperty<SidePart> SIDE = EnumProperty.create("side", SidePart.class);

        private FacingSideHalfBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState()
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                    .setValue(SIDE, SidePart.SINGLE));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(BlockStateProperties.DOUBLE_BLOCK_HALF, SIDE);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context)
                    .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                    .setValue(SIDE, SidePart.SINGLE);
        }
    }

    private static final class FacingSideHalfTouchingBlock extends FacingSideHalfBlock {
        private static final EnumProperty<TouchingPart> TOUCHING_LEFT = EnumProperty.create("touching_left", TouchingPart.class);
        private static final EnumProperty<TouchingPart> TOUCHING_RIGHT = EnumProperty.create("touching_right", TouchingPart.class);

        private FacingSideHalfTouchingBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState()
                    .setValue(TOUCHING_LEFT, TouchingPart.AIR)
                    .setValue(TOUCHING_RIGHT, TouchingPart.AIR));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(TOUCHING_LEFT, TOUCHING_RIGHT);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context)
                    .setValue(TOUCHING_LEFT, TouchingPart.AIR)
                    .setValue(TOUCHING_RIGHT, TouchingPart.AIR);
        }
    }

    private static final class MinimalStairsBlock extends StairBlock {
        private MinimalStairsBlock(BlockBehaviour.Properties properties) {
            super(Blocks.SMOOTH_STONE.defaultBlockState(), properties);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockState state = super.getStateForPlacement(context);
            return state == null
                    ? null
                    : state.setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection());
        }
    }

    private static final class TicketBarrierTypeBlock extends FacingBlock {
        private static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");
        private static final EnumProperty<TicketBarrierType> TYPE = EnumProperty.create("type", TicketBarrierType.class);

        private TicketBarrierTypeBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState()
                    .setValue(FLIPPED, false)
                    .setValue(TYPE, TicketBarrierType.TYPE_0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(FLIPPED, TYPE);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context)
                    .setValue(FLIPPED, false)
                    .setValue(TYPE, TicketBarrierType.TYPE_0);
        }
    }

    private static final class TicketBarrierOpenBlock extends FacingBlock {
        private static final EnumProperty<TicketBarrierOpenState> OPEN = EnumProperty.create("open", TicketBarrierOpenState.class);

        private TicketBarrierOpenBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(defaultBlockState().setValue(OPEN, TicketBarrierOpenState.CLOSED));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(OPEN);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return super.getStateForPlacement(context).setValue(OPEN, TicketBarrierOpenState.CLOSED);
        }
    }

    private static final class CeilingBooleanBlock extends Block {
        private static final BooleanProperty CEILING = BooleanProperty.create("ceiling");
        private final MapCodec<? extends CeilingBooleanBlock> codec = MapCodec.unit(this);

        private CeilingBooleanBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(CEILING, false));
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return codec;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(CEILING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(CEILING, context.getClickedFace() == net.minecraft.core.Direction.DOWN);
        }
    }

    private static final class DoorStateBlock extends Block {
        private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        private static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
        private static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
        private static final BooleanProperty OPEN = BlockStateProperties.OPEN;
        private final MapCodec<? extends DoorStateBlock> codec = MapCodec.unit(this);

        private DoorStateBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any()
                    .setValue(FACING, net.minecraft.core.Direction.NORTH)
                    .setValue(HALF, DoubleBlockHalf.LOWER)
                    .setValue(HINGE, DoorHingeSide.LEFT)
                    .setValue(OPEN, false));
        }

        @Override
        protected MapCodec<? extends Block> codec() {
            return codec;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, HALF, HINGE, OPEN);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        }

        @Override
        protected BlockState rotate(BlockState state, Rotation rotation) {
            return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        protected BlockState mirror(BlockState state, Mirror mirror) {
            return state.rotate(mirror.getRotation(state.getValue(FACING)));
        }
    }

    private enum ThirdPart implements StringRepresentable {
        LOWER,
        MIDDLE,
        UPPER;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    private enum HalfPart implements StringRepresentable {
        TOP,
        BOTTOM;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    private enum StairShapePart implements StringRepresentable {
        STRAIGHT,
        INNER_LEFT,
        INNER_RIGHT,
        OUTER_LEFT,
        OUTER_RIGHT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    private enum SidePart implements StringRepresentable {
        LEFT,
        RIGHT,
        MIDDLE,
        SINGLE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    private enum TouchingPart implements StringRepresentable {
        AIR,
        SAME,
        DIFFERENT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    private enum TicketBarrierOpenState implements StringRepresentable {
        CLOSED,
        PENDING,
        OPEN,
        OPEN_CONCESSIONARY;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    private enum TicketBarrierType implements StringRepresentable {
        TYPE_0,
        TYPE_1,
        TYPE_2,
        TYPE_3,
        TYPE_4,
        TYPE_5,
        TYPE_6,
        TYPE_7,
        TYPE_8,
        TYPE_9,
        TYPE_10;

        @Override
        public String getSerializedName() {
            return name().substring("TYPE_".length());
        }
    }
}
