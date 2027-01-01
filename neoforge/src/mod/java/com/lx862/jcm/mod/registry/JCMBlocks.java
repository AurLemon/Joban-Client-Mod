package com.lx862.jcm.mod.registry;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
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
import com.lx862.jcm.mod.util.LegacyBlockIdMigration;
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
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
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
    private static final float LIGHT_STRENGTH = 1.5F;

    public static final DeferredBlock<Block> APG_DOOR_DRL = registerBlockOnly("apg_door_drl", () -> new APGDoorDRLBlock(baseProperties(3.0F).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> APG_GLASS_DRL = registerBlockOnly("apg_glass_drl", () -> new APGGlassDRLBlock(baseProperties(3.0F).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> APG_GLASS_END_DRL = registerBlockOnly("apg_glass_end_drl", () -> new APGGlassEndDRLBlock(baseProperties(3.0F).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> AUTO_IRON_DOOR = registerAutoIronDoorBlock("auto_iron_door", 4.0F);
    public static final DeferredBlock<Block> BUFFER_STOP = register("buffer_stop", () -> new FacingBlock(baseProperties(4.0F).lightLevel(state -> 8)));
    public static final DeferredBlock<Block> BUTTERFLY_LIGHT = registerButterflyLightBlock("butterfly_light", 3.0F);
    public static final DeferredBlock<Block> CEILING_SLANTED = registerFacingBlock("ceiling_slanted", 2.0F);
    public static final DeferredBlock<Block> CIRCLE_WALL_1 = registerCircleWall(1);
    public static final DeferredBlock<Block> CIRCLE_WALL_2 = registerCircleWall(2);
    public static final DeferredBlock<Block> CIRCLE_WALL_3 = registerCircleWall(3);
    public static final DeferredBlock<Block> CIRCLE_WALL_4 = registerCircleWall(4);
    public static final DeferredBlock<Block> CIRCLE_WALL_5 = registerCircleWall(5);
    public static final DeferredBlock<Block> CIRCLE_WALL_6 = registerCircleWall(6);
    public static final DeferredBlock<Block> CIRCLE_WALL_7 = registerCircleWall(7);
    public static final DeferredBlock<Block> DEPARTURE_POLE = registerFacingBlock("departure_pole", 3.0F);
    public static final DeferredBlock<Block> DEPARTURE_TIMER = registerDepartureTimerBlock("departure_timer", 3.0F);
    public static final DeferredBlock<Block> EXIT_SIGN_EVEN = register("exit_sign_even", () -> new FacingLeftBlock(baseProperties(LIGHT_STRENGTH).lightLevel(state -> 15), HorizontalSupport.CEILING));
    public static final DeferredBlock<Block> EXIT_SIGN_ODD = register("exit_sign_odd", () -> new CeilingSign(baseProperties(LIGHT_STRENGTH).lightLevel(state -> 15)));
    public static final DeferredBlock<Block> FARE_SAVER = registerFareSaverBlock("fare_saver", 4.0F);
    public static final DeferredBlock<Block> FIRE_ALARM = registerFireAlarmBlock("fire_alarm", LIGHT_STRENGTH);
    public static final DeferredBlock<Block> HELPLINE_1 = register("helpline_1", () -> new PulseBlock(baseProperties(LIGHT_STRENGTH)));
    public static final DeferredBlock<Block> HELPLINE_2 = register("helpline_2", () -> new PulseBlock(baseProperties(LIGHT_STRENGTH)));
    public static final DeferredBlock<Block> HELPLINE_HKWK = register("helpline_hkwk", () -> new PulseBlock(baseProperties(4.0F)));
    public static final DeferredBlock<Block> HELPLINE_STANDING = register("helpline_standing", () -> new PulseThirdBlock(baseProperties(4.0F).lightLevel(state -> 15)));
    public static final DeferredBlock<Block> HELPLINE_STANDING_EAL = register("helpline_standing_eal", () -> new PulseHalfBlock(baseProperties(4.0F).lightLevel(state -> 15)));
    public static final DeferredBlock<Block> HELPLINE_STANDING_TKL = register("helpline_standing_tkl", () -> new PulseThirdBlock(baseProperties(4.0F).lightLevel(state -> 15)));
    public static final DeferredBlock<Block> KCR_EMG_STOP_SIGN = registerFacingRightBlock("kcr_emg_stop_sign", 4.0F);
    public static final DeferredBlock<Block> KCR_ENQUIRY_MACHINE = registerKcrEnquiryMachineBlock("kcr_enquiry_machine", 4.0F);
    public static final DeferredBlock<Block> KCR_NAME_SIGN = registerKcrNameSignBlock("kcr_name_sign", 4.0F, false);
    public static final DeferredBlock<Block> KCR_NAME_SIGN_STATION_COLOR = registerKcrNameSignBlock("kcr_name_sign_station_color", 4.0F, true);
    public static final DeferredBlock<Block> KCR_TRESPASS_SIGN = registerFacingLeftBlock("kcr_trespass_sign", 4.0F, HorizontalSupport.WALL);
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
    public static final DeferredBlock<Block> SIGNAL_LIGHT_BLUE = registerSignalLightBlock("signal_light_blue", 1.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_GREEN = registerSignalLightBlock("signal_light_green", 1.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_INVERTED_1 = registerSignalLightBlock("signal_light_inverted_1", 1.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_INVERTED_2 = registerSignalLightBlock("signal_light_inverted_2", 1.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_RED_1 = registerSignalLightBlock("signal_light_red_1", 1.0F);
    public static final DeferredBlock<Block> SIGNAL_LIGHT_RED_2 = registerSignalLightBlock("signal_light_red_2", 1.0F);
    public static final DeferredBlock<Block> SIL_EMG_STOP_BUTTON = register("sil_emg_stop_button", () -> new PulseThirdBlock(baseProperties(4.0F).lightLevel(state -> 10)));
    public static final DeferredBlock<Block> SOUND_LOOPER = registerSoundLooperBlock("sound_looper", 3.0F);
    public static final DeferredBlock<Block> SPOT_LAMP = register(
            "spot_lamp",
            () -> new SpotLampBlock(baseProperties(3.0F).lightLevel(state -> state.getValue(SpotLampBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<Block> STATION_CEILING_WRL = registerFacingLeftBlock("station_ceiling_wrl", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_POLE = registerFacingLeftSlabBlock("station_ceiling_wrl_pole", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_SINGLE = registerFacingBlock("station_ceiling_wrl_single", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_SINGLE_POLE = registerFacingSlabBlock("station_ceiling_wrl_single_pole", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_SINGLE_STATION_COLOR = registerFacingBlock("station_ceiling_wrl_single_station_color", 4.0F);
    public static final DeferredBlock<Block> STATION_CEILING_WRL_STATION_COLOR = registerFacingLeftBlock("station_ceiling_wrl_station_color", 4.0F);
    public static final DeferredBlock<Block> STATION_NAME_STANDING = registerStationNameStandingBlock("station_name_standing", 3.0F);
    public static final DeferredBlock<Block> SUBSIDY_MACHINE = registerSubsidyMachineBlock("subsidy_machine", 3.0F);
    public static final DeferredBlock<Block> TCL_EMG_STOP_BUTTON = register("tcl_emg_stop_button", () -> new PulseBlock(baseProperties(4.0F)));
    public static final DeferredBlock<Block> THALES_TICKET_BARRIER_BARE = registerThalesTicketBarrierBareBlock("thales_ticket_barrier_bare", 4.0F);
    public static final DeferredBlock<Block> THALES_TICKET_BARRIER_ENTRANCE = registerThalesTicketBarrierBlock("thales_ticket_barrier_entrance", true);
    public static final DeferredBlock<Block> THALES_TICKET_BARRIER_EXIT = registerThalesTicketBarrierBlock("thales_ticket_barrier_exit", false);
    public static final DeferredBlock<Block> TML_EMG_STOP_BUTTON = register("tml_emg_stop_button", () -> new PulseThirdBlock(baseProperties(4.0F).lightLevel(state -> 15)));
    public static final DeferredBlock<Block> TRAIN_MODEL_E44 = register("train_model_e44", () -> new FacingLeftBlock(solidProperties(0.5F), HorizontalSupport.NONE));
    public static final DeferredBlock<Block> WATER_MACHINE = register("water_machine", () -> new WaterMachine(baseProperties(4.0F)));

    private JCMBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        // Block entity IDs such as faresaver_1 must remain unchanged.
        LegacyBlockIdMigration.registerAliases(BLOCKS::addAlias);
        LegacyBlockIdMigration.registerAliases(ITEMS::addAlias);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(JCMBlocks::addCreativeTabItems);
    }

    private static DeferredBlock<Block> registerSimpleBlock(String name, float strength) {
        return register(name, () -> new Block(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerCircleWall(int index) {
        String name = "circle_wall_" + index;
        BlockBehaviour.Properties properties = solidProperties(8.0F);
        if (index == 7) properties.noOcclusion();
        DeferredBlock<Block> block = BLOCKS.register(name, () -> new CircleWall(properties));
        MVP_ITEMS.put(name, ITEMS.register(name, () -> new CircleWallItem(block.get())));
        return block;
    }

    private static DeferredBlock<Block> registerFacingBlock(String name, float strength) {
        return register(name, () -> new FacingBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerFacingLeftBlock(String name, float strength) {
        return registerFacingLeftBlock(name, strength, HorizontalSupport.NONE);
    }

    private static DeferredBlock<Block> registerFacingLeftBlock(String name, float strength, HorizontalSupport support) {
        return register(name, () -> new FacingLeftBlock(baseProperties(strength), support));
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
        return register(name, () -> new FareSaverBlock(baseProperties(strength).lightLevel(state -> 15)));
    }

    private static DeferredBlock<Block> registerFireAlarmBlock(String name, float strength) {
        return register(name, () -> new FireAlarmBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerLcdPidsBlock(String name) {
        return register(name, () -> new LCDPIDSBlock(baseProperties(2.0F).lightLevel(state -> 8)));
    }

    private static DeferredBlock<Block> registerKcrEnquiryMachineBlock(String name, float strength) {
        return register(name, () -> new KCREnquiryMachineBlock(baseProperties(strength).lightLevel(state -> 4)));
    }

    private static DeferredBlock<Block> registerKcrNameSignBlock(String name, float strength, boolean stationColored) {
        return register(name, () -> new KCRStationNameSignBlock(baseProperties(strength).lightLevel(state -> 15), stationColored));
    }

    private static DeferredBlock<Block> registerOperatorButtonBlock(String name, float strength, int poweredDurationTicks) {
        return register(name, () -> new OperatorButtonBlock(baseProperties(strength).lightLevel(state -> 5), poweredDurationTicks));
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
        return register(name, () -> new DepartureTimerBlock(baseProperties(strength).lightLevel(state -> 4)));
    }

    private static DeferredBlock<Block> registerMtrEnquiryMachineWallBlock(String name, float strength) {
        return register(name, () -> new MTREnquiryMachineWallBlock(baseProperties(strength).lightLevel(state -> 4)));
    }

    private static DeferredBlock<Block> registerPids1ABlock(String name) {
        return register(name, () -> new PIDS1ABlock(baseProperties(3.0F).pushReaction(PushReaction.BLOCK).lightLevel(state -> 5)));
    }

    private static DeferredBlock<Block> registerPidsProjectorBlock(String name) {
        return register(name, () -> new PIDSProjectorBlock(baseProperties(2.0F)));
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
        return register(name, () -> new SoundLooperBlock(solidProperties(strength)));
    }

    private static DeferredBlock<Block> registerRvEnquiryMachineBlock(String name, float strength) {
        return register(name, () -> new RVEnquiryMachineBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerSubsidyMachineBlock(String name, float strength) {
        return register(name, () -> new SubsidyMachineBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerStationNameStandingBlock(String name, float strength) {
        return register(name, () -> new StationNameStandingBlock(baseProperties(strength).pushReaction(PushReaction.BLOCK)));
    }

    private static DeferredBlock<Block> registerLightBlock(String name, float strength, int lightLevel) {
        return register(name, () -> new Block(baseProperties(strength).lightLevel(state -> lightLevel)));
    }

    private static DeferredBlock<Block> registerDoorStateBlock(String name, float strength) {
        return register(name, () -> new DoorStateBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerAutoIronDoorBlock(String name, float strength) {
        return register(name, () -> new AutoIronDoorBlock(baseProperties(strength).pushReaction(PushReaction.BLOCK)));
    }

    private static DeferredBlock<Block> registerStairsBlock(String name, float strength) {
        return register(name, () -> new MinimalStairsBlock(solidProperties(strength)));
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
        return register(name, () -> new com.lx862.jcm.mod.block.SignalLightBlock(solidProperties(strength), type));
    }

    private static DeferredBlock<Block> registerThalesTicketBarrierBareBlock(String name, float strength) {
        return register(name, () -> new ThalesTicketBarrierBareBlock(baseProperties(strength)));
    }

    private static DeferredBlock<Block> registerThalesTicketBarrierBlock(String name, boolean isEntrance) {
        return register(name, () -> new ThalesTicketBarrier(solidProperties(3.0F).pushReaction(PushReaction.BLOCK), isEntrance));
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
        return solidProperties(strength).noOcclusion();
    }

    // MTR 4.0.5 BlockHelper.createBlockSettings(pushBlocked, true) used the default stone sound.
    private static BlockBehaviour.Properties solidProperties(float strength) {
        return BlockBehaviour.Properties.of().strength(strength).forceSolidOn();
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            return;
        }

        addMainTabItems(event::accept);
    }

    static void addMainTabItems(Consumer<Item> consumer) {
        // Keep the NeoForge item registered for old inventories, but offer only MTR's replacement.
        MVP_ITEMS.forEach((id, item) -> {
            if (!id.equals("station_name_standing")) consumer.accept(item.get());
        });
    }

    static void addPidsTabItems(Consumer<Item> consumer) {
        for (Map.Entry<String, DeferredItem<BlockItem>> entry : MVP_ITEMS.entrySet()) {
            if (PIDS_ITEM_IDS.contains(entry.getKey())) {
                consumer.accept(entry.getValue().get());
            }
        }
    }

    private static final BooleanProperty UNPOWERED = BooleanProperty.create("unpowered");

    private interface PulseButton {}

    private static final class CircleWall extends FacingBlock {
        CircleWall(BlockBehaviour.Properties properties) {
            super(properties);
        }

        @Override
        protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
            return org.mtr.block.IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 16, 15,
                    state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        }

        @Override
        protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
            return false;
        }
    }

    private static final class CircleWallItem extends BlockItem {
        CircleWallItem(Block block) {
            super(block, new Item.Properties());
        }

        @Override
        public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
            Player player = context.getPlayer();
            if (player == null) return context;
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            BlockState below = level.getBlockState(pos.below());
            Direction facing = context.getHorizontalDirection();
            BlockPos target;
            if (below.is(CIRCLE_WALL_1.get()) && getBlock() == CIRCLE_WALL_2.get()) {
                target = pos.relative(facing);
            } else if ((below.is(CIRCLE_WALL_4.get()) && getBlock() == CIRCLE_WALL_5.get())
                    || (below.is(CIRCLE_WALL_5.get()) && getBlock() == CIRCLE_WALL_6.get())) {
                target = pos.relative(facing.getOpposite());
            } else {
                return context;
            }
            if (!level.getWorldBorder().isWithinBounds(target) || !level.hasChunkAt(target)) return null;
            if (!level.getBlockState(target).isAir()) return context;
            if (!level.mayInteract(player, target) || !player.mayUseItemAt(target, context.getClickedFace(), context.getItemInHand())) {
                return null;
            }
            // Redirect vanilla placement to retain collision checks, sound and item consumption.
            return BlockPlaceContext.at(context, target, context.getClickedFace());
        }
    }

    private static class AttachedBlock extends FacingBlock {
        AttachedBlock(BlockBehaviour.Properties properties) { super(properties); }

        Direction support(BlockState state) {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            Direction direction = support(state);
            BlockPos wall = pos.relative(direction);
            return direction == Direction.UP ? !level.getBlockState(wall).isAir()
                    : level.getBlockState(wall).isFaceSturdy(level, wall, direction.getOpposite());
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockState state = super.getStateForPlacement(context);
            if (this instanceof PulseButton) {
                Direction face = context.getClickedFace();
                if (face.getAxis().isVertical()) return null;
                state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, face.getOpposite());
            }
            return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
        }

        @Override
        protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
            if (direction == support(state) && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
            return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
        }
    }

    private static final class CeilingSign extends AttachedBlock {
        CeilingSign(BlockBehaviour.Properties properties) { super(properties); }
        @Override
        Direction support(BlockState state) { return Direction.UP; }
    }

    private static final class PulseBlock extends AttachedBlock implements PulseButton {
        PulseBlock(BlockBehaviour.Properties properties) { super(properties); }
    }

    private static final class PulseHalfBlock extends FacingHalfBlock implements PulseButton {
        PulseHalfBlock(BlockBehaviour.Properties properties) { super(properties); }
    }

    private static final class PulseThirdBlock extends FacingThirdBlock implements PulseButton {
        PulseThirdBlock(BlockBehaviour.Properties properties) { super(properties); }
    }

    private static final class WaterMachine extends FacingHalfBlock {
        WaterMachine(BlockBehaviour.Properties properties) { super(properties); }

        @Override
        protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                Player player, InteractionHand hand, BlockHitResult hit) {
            if (!stack.is(Items.GLASS_BOTTLE) && !stack.is(Items.BUCKET)) {
                return super.useItemOn(stack, state, level, pos, player, hand, hit);
            }
            if (!level.isClientSide()) {
                boolean bottle = stack.is(Items.GLASS_BOTTLE);
                ItemStack filled = bottle ? PotionContents.createItemStack(Items.POTION, Potions.WATER)
                        : new ItemStack(Items.WATER_BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
                level.playSound(null, pos, bottle ? net.minecraft.sounds.SoundEvents.BOTTLE_FILL
                        : net.minecraft.sounds.SoundEvents.BUCKET_FILL, net.minecraft.sounds.SoundSource.BLOCKS);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
    }

    private static class FacingBlock extends HorizontalDirectionalBlock {
        private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
        private final MapCodec<? extends FacingBlock> codec = MapCodec.unit(this);

        private FacingBlock(BlockBehaviour.Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
            if (this instanceof PulseButton) registerDefaultState(defaultBlockState().setValue(UNPOWERED, true));
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            VoxelShape shape = JCMShapes.outline(BuiltInRegistries.BLOCK.getKey(this).getPath(), state, state.getValue(FACING));
            return shape != null ? shape : super.getShape(state, level, pos, context);
        }

        @Override
        protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            VoxelShape shape = JCMShapes.collision(BuiltInRegistries.BLOCK.getKey(this).getPath(), state.getValue(FACING));
            return shape != null ? shape : super.getCollisionShape(state, level, pos, context);
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return codec;
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
            if (this instanceof PulseButton) builder.add(UNPOWERED);
        }

        private static int partIndex(BlockState state) {
            if (state.hasProperty(THIRD)) return state.getValue(THIRD).ordinal();
            return state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                    && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? 1 : 0;
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!(this instanceof PulseButton)) return super.useWithoutItem(state, level, pos, player, hit);
            if (!level.isClientSide()) {
                BlockPos base = pos.below(partIndex(state));
                int height = state.hasProperty(THIRD) ? 3 : state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) ? 2 : 1;
                for (int i = 0; i < height; i++) {
                    BlockPos target = base.above(i);
                    BlockState part = level.getBlockState(target);
                    if (part.is(this) && partIndex(part) == i && part.getValue(FACING) == state.getValue(FACING)) {
                        setPulse(level, target, part, true);
                        level.scheduleTick(target, this, 20);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        private void setPulse(Level level, BlockPos pos, BlockState state, boolean active) {
            level.setBlock(pos, state.setValue(UNPOWERED, !active), UPDATE_ALL);
            if (this instanceof PulseBlock) {
                level.updateNeighborsAt(pos.relative(state.getValue(FACING)), this);
            } else {
                for (Direction direction : Direction.values()) level.updateNeighborsAt(pos.relative(direction), this);
            }
        }

        @Override
        protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (this instanceof PulseButton && !state.getValue(UNPOWERED)) setPulse(level, pos, state, false);
        }

        @Override
        protected boolean isSignalSource(BlockState state) {
            return this instanceof PulseButton;
        }

        @Override
        protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return this instanceof PulseButton && !state.getValue(UNPOWERED) ? 15 : 0;
        }

        @Override
        protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return getSignal(state, level, pos, direction);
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

    private static class FacingHalfBlock extends FacingBlock {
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
            if (state == null || context.getLevel().isOutsideBuildHeight(context.getClickedPos().above())
                    || (context.getPlayer() != null && !context.getLevel().mayInteract(context.getPlayer(), context.getClickedPos().above()))
                    || !context.getLevel().getBlockState(context.getClickedPos().above()).canBeReplaced(context)) {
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
            // Removing a non-owner first can destroy the lower half through
            // updateShape, which does not inherit UPDATE_SUPPRESS_DROPS.
            if (!level.isClientSide() && player.isCreative()
                    && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                BlockPos otherPos = pos.below();
                BlockState other = level.getBlockState(otherPos);
                if (other.is(this) && other.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)
                        && other.getValue(BlockStateProperties.HORIZONTAL_FACING) == state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                    level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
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
                if (!neighborState.is(this) || neighborState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == half
                        || neighborState.getValue(FacingBlock.FACING) != state.getValue(FacingBlock.FACING)) {
                    return Blocks.AIR.defaultBlockState();
                }
            }
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        }
    }

    private static boolean isTopSlab(BlockState state) {
        return state.hasProperty(BlockStateProperties.SLAB_TYPE)
                && state.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.TOP;
    }

    private static boolean shouldExtendForSlab(LevelReader level, BlockPos pos) {
        return isTopSlab(level.getBlockState(pos.above()));
    }

    private enum HorizontalSupport {
        NONE,
        CEILING,
        WALL
    }

    private static final class FacingLeftBlock extends FacingBlock {
        private final HorizontalSupport support;

        private FacingLeftBlock(BlockBehaviour.Properties properties, HorizontalSupport support) {
            super(properties);
            this.support = support;
            registerDefaultState(defaultBlockState().setValue(LEFT, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(LEFT);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            BlockState baseState = super.getStateForPlacement(context);
            if (baseState == null) {
                return null;
            }
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            Direction facing = baseState.getValue(FacingBlock.FACING);
            BlockPos secondaryPos = pos.relative(facing.getClockWise());
            if (!level.getWorldBorder().isWithinBounds(secondaryPos) || !level.hasChunkAt(secondaryPos)
                    || (context.getPlayer() != null && !level.mayInteract(context.getPlayer(), secondaryPos))
                    || !level.getBlockState(pos).canBeReplaced(context)
                    || !level.getBlockState(secondaryPos).canBeReplaced(context)) {
                return null;
            }
            if (!hasSupport(level, pos, facing) || !hasSupport(level, secondaryPos, facing)) {
                return null;
            }
            return baseState.setValue(LEFT, true);
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (!level.isClientSide() && state.getValue(LEFT)) {
                Direction facing = state.getValue(FacingBlock.FACING);
                level.setBlock(pos.relative(facing.getClockWise()), state.setValue(LEFT, false), Block.UPDATE_ALL);
            }
        }

        @Override
        public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            if (!level.isClientSide() && player.isCreative() && !state.getValue(LEFT)) {
                Direction facing = state.getValue(FacingBlock.FACING);
                BlockPos leftPos = pos.relative(facing.getCounterClockWise());
                BlockState leftState = level.getBlockState(leftPos);
                if (isMatchingPartner(leftState, facing, true)) {
                    level.setBlock(leftPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                    level.levelEvent(player, 2001, leftPos, Block.getId(leftState));
                }
            }
            return super.playerWillDestroy(level, pos, state, player);
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return hasSupport(level, pos, state.getValue(FacingBlock.FACING));
        }

        @Override
        protected BlockState updateShape(
                BlockState state,
                Direction direction,
                BlockState neighborState,
                LevelAccessor level,
                BlockPos pos,
                BlockPos neighborPos) {
            Direction facing = state.getValue(FacingBlock.FACING);
            boolean isLeft = state.getValue(LEFT);
            Direction partnerDirection = isLeft ? facing.getClockWise() : facing.getCounterClockWise();
            if (direction == partnerDirection && !isMatchingPartner(neighborState, facing, !isLeft)) {
                return Blocks.AIR.defaultBlockState();
            }
            if (!hasSupportAfterUpdate(level, pos, facing, direction, neighborState, neighborPos)) {
                return Blocks.AIR.defaultBlockState();
            }
            return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        }

        @Override
        protected BlockState mirror(BlockState state, Mirror mirror) {
            return mirror == Mirror.NONE ? state : super.mirror(state, mirror).cycle(LEFT);
        }

        private boolean isMatchingPartner(BlockState candidate, Direction facing, boolean expectedLeft) {
            return candidate.is(this)
                    && candidate.getValue(LEFT) == expectedLeft
                    && candidate.getValue(FacingBlock.FACING) == facing;
        }

        private boolean hasSupport(LevelReader level, BlockPos pos, Direction facing) {
            return switch (support) {
                case NONE -> true;
                case CEILING -> !level.getBlockState(pos.above()).isAir();
                case WALL -> {
                    BlockPos wallPos = pos.relative(facing);
                    yield level.getBlockState(wallPos).isFaceSturdy(level, wallPos, facing.getOpposite());
                }
            };
        }

        private boolean hasSupportAfterUpdate(
                LevelReader level,
                BlockPos pos,
                Direction facing,
                Direction direction,
                BlockState neighborState,
                BlockPos neighborPos) {
            return switch (support) {
                case NONE -> true;
                case CEILING -> direction == Direction.UP
                        ? !neighborState.isAir()
                        : !level.getBlockState(pos.above()).isAir();
                case WALL -> direction == facing
                        ? neighborState.isFaceSturdy(level, neighborPos, facing.getOpposite())
                        : hasSupport(level, pos, facing);
            };
        }
    }

    private static final class FacingRightBlock extends AttachedBlock {
        @Override
        Direction support(BlockState state) { return super.support(state).getCounterClockWise(); }

        private static final BooleanProperty RIGHT = BooleanProperty.create("right");

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            return org.mtr.block.IBlock.checkHoldingBrush(level, player, () -> {
                if (!player.mayBuild() || !level.mayInteract(player, pos)) return;
                level.setBlock(pos, state.cycle(RIGHT), UPDATE_ALL);
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("hud.jsblock.kcr_emg_stop_sign.success"), true);
            });
        }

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
            BlockState state = super.getStateForPlacement(context);
            return state == null ? null : state.setValue(RIGHT, true);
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
            BlockPos pos = context.getClickedPos();
            Level level = context.getLevel();
            BlockState belowState = level.getBlockState(pos.below());
            if (!canPlaceOn(belowState)) {
                return null;
            }
            Direction facing = belowState.hasProperty(FacingBlock.FACING)
                    ? belowState.getValue(FacingBlock.FACING)
                    : context.getHorizontalDirection();
            return defaultBlockState()
                    .setValue(FacingBlock.FACING, facing)
                    .setValue(IS_SLAB, shouldExtendForSlab(level, pos));
        }

        @Override
        protected BlockState updateShape(
                BlockState state,
                Direction direction,
                BlockState neighborState,
                LevelAccessor level,
                BlockPos pos,
                BlockPos neighborPos) {
            boolean isSlab = direction == Direction.UP
                    ? isTopSlab(neighborState)
                    : shouldExtendForSlab(level, pos);
            return super.updateShape(
                    state.setValue(IS_SLAB, isSlab),
                    direction,
                    neighborState,
                    level,
                    pos,
                    neighborPos);
        }

        private boolean canPlaceOn(BlockState belowState) {
            return belowState.is(STATION_CEILING_WRL_SINGLE.get())
                    || belowState.is(STATION_CEILING_WRL_SINGLE_STATION_COLOR.get())
                    || belowState.is(this);
        }
    }

    private static final class FacingLeftSlabBlock extends FacingBlock {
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
            BlockPos pos = context.getClickedPos();
            Level level = context.getLevel();
            BlockState belowState = level.getBlockState(pos.below());
            if (!canPlaceOn(belowState)) {
                return null;
            }
            Direction facing = belowState.hasProperty(FacingBlock.FACING)
                    ? belowState.getValue(FacingBlock.FACING)
                    : context.getHorizontalDirection();
            boolean isLeft = !belowState.hasProperty(LEFT) || belowState.getValue(LEFT);
            return defaultBlockState()
                    .setValue(FacingBlock.FACING, facing)
                    .setValue(LEFT, isLeft)
                    .setValue(IS_SLAB, shouldExtendForSlab(level, pos));
        }

        @Override
        protected BlockState updateShape(
                BlockState state,
                Direction direction,
                BlockState neighborState,
                LevelAccessor level,
                BlockPos pos,
                BlockPos neighborPos) {
            boolean isSlab = direction == Direction.UP
                    ? isTopSlab(neighborState)
                    : shouldExtendForSlab(level, pos);
            return super.updateShape(
                    state.setValue(IS_SLAB, isSlab),
                    direction,
                    neighborState,
                    level,
                    pos,
                    neighborPos);
        }

        @Override
        protected BlockState mirror(BlockState state, Mirror mirror) {
            return mirror == Mirror.NONE ? state : super.mirror(state, mirror).cycle(LEFT);
        }

        private boolean canPlaceOn(BlockState belowState) {
            return belowState.is(STATION_CEILING_WRL.get())
                    || belowState.is(STATION_CEILING_WRL_STATION_COLOR.get())
                    || belowState.is(this);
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

    private static class FacingThirdBlock extends FacingBlock {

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
            BlockPos pos = context.getClickedPos();
            Level level = context.getLevel();
            if (level.isOutsideBuildHeight(pos.above(2))
                    || (context.getPlayer() != null && (!level.mayInteract(context.getPlayer(), pos.above())
                            || !level.mayInteract(context.getPlayer(), pos.above(2))))
                    || !level.getBlockState(pos.above()).canBeReplaced(context)
                    || !level.getBlockState(pos.above(2)).canBeReplaced(context)) {
                return null;
            }
            return super.getStateForPlacement(context).setValue(THIRD, ThirdPart.LOWER);
        }

        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            if (!level.isClientSide()) {
                level.setBlock(pos.above(), state.setValue(THIRD, ThirdPart.MIDDLE), Block.UPDATE_ALL);
                level.setBlock(pos.above(2), state.setValue(THIRD, ThirdPart.UPPER), Block.UPDATE_ALL);
            }
        }

        @Override
        public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
            // Only the lower segment owns loot. Let the game remove a clicked owner.
            if (!level.isClientSide() && player.isCreative() && state.getValue(THIRD) != ThirdPart.LOWER) {
                BlockPos base = pos.below(state.getValue(THIRD).ordinal());
                BlockState lower = level.getBlockState(base);
                if (lower.is(this) && lower.getValue(THIRD) == ThirdPart.LOWER
                        && lower.getValue(FacingBlock.FACING) == state.getValue(FacingBlock.FACING)) {
                    level.setBlock(base, Blocks.AIR.defaultBlockState(),
                            Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
            return super.playerWillDestroy(level, pos, state, player);
        }

        @Override
        protected BlockState updateShape(BlockState state, net.minecraft.core.Direction direction, BlockState neighbor,
                LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
            ThirdPart part = state.getValue(THIRD);
            if (direction == net.minecraft.core.Direction.UP && part != ThirdPart.UPPER
                    || direction == net.minecraft.core.Direction.DOWN && part != ThirdPart.LOWER) {
                int offset = direction.getStepY();
                if (!neighbor.is(this) || neighbor.getValue(THIRD).ordinal() != part.ordinal() + offset
                        || neighbor.getValue(FacingBlock.FACING) != state.getValue(FacingBlock.FACING)) {
                    return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
                }
            }
            return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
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

    static final BooleanProperty LEFT = BooleanProperty.create("left");
    static final EnumProperty<ThirdPart> THIRD = EnumProperty.create("third", ThirdPart.class);

    enum ThirdPart implements StringRepresentable {
        LOWER,
        MIDDLE,
        UPPER;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private enum HalfPart implements StringRepresentable {
        TOP,
        BOTTOM;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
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
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private enum SidePart implements StringRepresentable {
        LEFT,
        RIGHT,
        MIDDLE,
        SINGLE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private enum TouchingPart implements StringRepresentable {
        AIR,
        SAME,
        DIFFERENT;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private enum TicketBarrierOpenState implements StringRepresentable {
        CLOSED,
        PENDING,
        OPEN,
        OPEN_CONCESSIONARY;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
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
