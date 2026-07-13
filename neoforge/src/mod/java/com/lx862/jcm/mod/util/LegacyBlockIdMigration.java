package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.Constants;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class LegacyBlockIdMigration {
    private LegacyBlockIdMigration() {
    }

    public static ResourceLocation getMigrationId(@Nullable ResourceLocation id) {
        if (id == null || !Constants.MOD_ID.equals(id.getNamespace())) {
            return id;
        }

        return switch (id.getPath()) {
            case "bufferstop_1" -> Constants.id("buffer_stop");
            case "ceiling_1" -> Constants.id("ceiling_slanted");
            case "exit_sign_1" -> Constants.id("exit_sign_odd");
            case "exit_sign_1e" -> Constants.id("exit_sign_even");
            case "faresaver_1", "faresaver" -> Constants.id("fare_saver");
            case "helpline_3" -> Constants.id("helpline_standing_eal");
            case "helpline_4" -> Constants.id("helpline_standing");
            case "enquiry_machine_1" -> Constants.id("mtr_enquiry_machine");
            case "enquiry_machine_2" -> Constants.id("rv_enquiry_machine");
            case "enquiry_machine_3" -> Constants.id("mtr_enquiry_machine_wall");
            case "enquiry_machine_4" -> Constants.id("kcr_enquiry_machine");
            case "emg_stop_1" -> Constants.id("tcl_emg_stop_button");
            case "helpline_5" -> Constants.id("tml_emg_stop_button");
            case "helpline_6" -> Constants.id("sil_emg_stop_button");
            case "light_1" -> Constants.id("light_lantern");
            case "light_2" -> Constants.id("spot_lamp");
            case "mtr_stairs_1" -> Constants.id("mtr_stairs");
            case "op_button" -> Constants.id("operator_button");
            case "pids_lcd", "pids_4" -> Constants.id("lcd_pids");
            case "pids_rv" -> Constants.id("rv_pids");
            case "pids_rv_sil", "pids_rv_sil_1" -> Constants.id("rv_pids_sil_1");
            case "pids_rv_sil_2" -> Constants.id("rv_pids_sil_2");
            case "station_ceiling_1" -> Constants.id("station_ceiling_wrl");
            case "station_ceiling_1_station_color" -> Constants.id("station_ceiling_wrl_station_color");
            case "station_ceiling_pole" -> Constants.id("station_ceiling_wrl_pole");
            case "station_name_tall_stand" -> Constants.id("station_name_standing");
            case "ticket_barrier_1_entrance" -> Constants.id("thales_ticket_barrier_entrance");
            case "ticket_barrier_1_exit" -> Constants.id("thales_ticket_barrier_exit");
            case "ticket_barrier_1_bare" -> Constants.id("thales_ticket_barrier_bare");
            case "inter_car_barrier_1_left" -> Constants.id("lrt_inter_car_barrier_left");
            case "inter_car_barrier_1_middle" -> Constants.id("lrt_inter_car_barrier_middle");
            case "inter_car_barrier_1_right" -> Constants.id("lrt_inter_car_barrier_right");
            case "subsidy_machine_1" -> Constants.id("subsidy_machine");
            case "trespass_sign_1" -> Constants.id("mtr_trespass_sign");
            case "trespass_sign_2" -> Constants.id("kcr_trespass_sign");
            case "trespass_sign_3" -> Constants.id("lrt_trespass_sign");
            case "water_machine_1" -> Constants.id("water_machine");
            default -> id;
        };
    }
}
