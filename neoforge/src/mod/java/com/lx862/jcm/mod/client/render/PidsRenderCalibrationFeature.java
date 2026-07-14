package com.lx862.jcm.mod.client.render;

public final class PidsRenderCalibrationFeature {
    private static final String RESOURCE_PATH = "/assets/jsblock/render_calibration_enabled.flag";
    private static final boolean ENABLED = PidsRenderCalibrationFeature.class.getResource(RESOURCE_PATH) != null;

    private PidsRenderCalibrationFeature() {
    }

    public static boolean isEnabled() {
        return ENABLED;
    }
}
