package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.Constants;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class LegacyBlockIdMigration {
    private static final Map<ResourceLocation, ResourceLocation> ALIASES = Map.ofEntries(
            Map.entry(Constants.id("bufferstop_1"), Constants.id("buffer_stop")),
            Map.entry(Constants.id("ceiling_1"), Constants.id("ceiling_slanted")),
            Map.entry(Constants.id("exit_sign_1"), Constants.id("exit_sign_odd")),
            Map.entry(Constants.id("exit_sign_1e"), Constants.id("exit_sign_even")),
            Map.entry(Constants.id("faresaver_1"), Constants.id("fare_saver")),
            Map.entry(Constants.id("faresaver"), Constants.id("fare_saver")),
            Map.entry(Constants.id("helpline_3"), Constants.id("helpline_standing_eal")),
            Map.entry(Constants.id("helpline_4"), Constants.id("helpline_standing")),
            Map.entry(Constants.id("enquiry_machine_1"), Constants.id("mtr_enquiry_machine")),
            Map.entry(Constants.id("enquiry_machine_2"), Constants.id("rv_enquiry_machine")),
            Map.entry(Constants.id("enquiry_machine_3"), Constants.id("mtr_enquiry_machine_wall")),
            Map.entry(Constants.id("enquiry_machine_4"), Constants.id("kcr_enquiry_machine")),
            Map.entry(Constants.id("emg_stop_1"), Constants.id("tcl_emg_stop_button")),
            Map.entry(Constants.id("helpline_5"), Constants.id("tml_emg_stop_button")),
            Map.entry(Constants.id("helpline_6"), Constants.id("sil_emg_stop_button")),
            Map.entry(Constants.id("light_1"), Constants.id("light_lantern")),
            Map.entry(Constants.id("light_2"), Constants.id("spot_lamp")),
            Map.entry(Constants.id("mtr_stairs_1"), Constants.id("mtr_stairs")),
            Map.entry(Constants.id("op_button"), Constants.id("operator_button")),
            Map.entry(Constants.id("pids_lcd"), Constants.id("lcd_pids")),
            Map.entry(Constants.id("pids_4"), Constants.id("lcd_pids")),
            Map.entry(Constants.id("pids_rv"), Constants.id("rv_pids")),
            Map.entry(Constants.id("pids_rv_sil"), Constants.id("rv_pids_sil_1")),
            Map.entry(Constants.id("pids_rv_sil_1"), Constants.id("rv_pids_sil_1")),
            Map.entry(Constants.id("pids_rv_sil_2"), Constants.id("rv_pids_sil_2")),
            Map.entry(Constants.id("station_ceiling_1"), Constants.id("station_ceiling_wrl")),
            Map.entry(Constants.id("station_ceiling_1_station_color"), Constants.id("station_ceiling_wrl_station_color")),
            Map.entry(Constants.id("station_ceiling_pole"), Constants.id("station_ceiling_wrl_pole")),
            Map.entry(Constants.id("station_name_tall_stand"), Constants.id("station_name_standing")),
            Map.entry(Constants.id("ticket_barrier_1_entrance"), Constants.id("thales_ticket_barrier_entrance")),
            Map.entry(Constants.id("ticket_barrier_1_exit"), Constants.id("thales_ticket_barrier_exit")),
            Map.entry(Constants.id("ticket_barrier_1_bare"), Constants.id("thales_ticket_barrier_bare")),
            Map.entry(Constants.id("inter_car_barrier_1_left"), Constants.id("lrt_inter_car_barrier_left")),
            Map.entry(Constants.id("inter_car_barrier_1_middle"), Constants.id("lrt_inter_car_barrier_middle")),
            Map.entry(Constants.id("inter_car_barrier_1_right"), Constants.id("lrt_inter_car_barrier_right")),
            Map.entry(Constants.id("subsidy_machine_1"), Constants.id("subsidy_machine")),
            Map.entry(Constants.id("trespass_sign_1"), Constants.id("mtr_trespass_sign")),
            Map.entry(Constants.id("trespass_sign_2"), Constants.id("kcr_trespass_sign")),
            Map.entry(Constants.id("trespass_sign_3"), Constants.id("lrt_trespass_sign")),
            Map.entry(Constants.id("water_machine_1"), Constants.id("water_machine")));

    private LegacyBlockIdMigration() {
    }

    public static String propertyName(ResourceLocation block, String key) {
        if (!Constants.MOD_ID.equals(block.getNamespace())) return key;
        return switch (block.getPath()) {
            case "light_block" -> key.equals("light_level") ? "level" : key;
            case "light_lantern", "spot_lamp" -> key.equals("lit") ? "powered" : key;
            default -> key;
        };
    }

    // Only process block state records. Some old block names are still valid block entity IDs.
    public static CompoundTag normalizeState(CompoundTag state) {
        String name = state.getString("Name");
        if (!name.startsWith("jsblock:")) return state;
        ResourceLocation original = ResourceLocation.tryParse(name);
        if (original == null) return state;
        ResourceLocation block = getMigrationId(original);
        String alias = switch (block.getPath()) {
            case "light_block" -> "light_level";
            case "light_lantern", "spot_lamp" -> "lit";
            default -> null;
        };
        boolean rename = alias != null && state.getCompound("Properties").contains(alias, Tag.TAG_STRING);
        if (!rename && block.equals(original)) return state;
        CompoundTag copy = state.copy();
        copy.putString("Name", block.toString());
        if (rename) {
            CompoundTag properties = copy.getCompound("Properties");
            String canonical = propertyName(block, alias);
            if (!properties.contains(canonical)) properties.putString(canonical, properties.getString(alias));
            properties.remove(alias);
        }
        return copy;
    }

    public static void registerAliases(BiConsumer<ResourceLocation, ResourceLocation> register) {
        ALIASES.forEach(register);
    }

    public static ResourceLocation getMigrationId(@Nullable ResourceLocation id) {
        return id == null ? null : ALIASES.getOrDefault(id, id);
    }
}
