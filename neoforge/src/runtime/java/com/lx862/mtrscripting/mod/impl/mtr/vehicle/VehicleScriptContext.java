package com.lx862.mtrscripting.mod.impl.mtr.vehicle;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.annotation.ValueNullable;
import com.lx862.mtrscripting.mod.impl.mtr.MTRScriptContext;
import com.lx862.mtrscripting.core.util.sound.ScriptSoundManager;
import com.lx862.mtrscripting.core.util.Matrices;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import com.lx862.mtrscripting.core.util.render.ScriptRenderManager;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.NotImplementedException;
import org.mtr.client.VehicleRidingMovement;
import org.mtr.data.VehicleExtension;

import java.util.ArrayList;
import java.util.List;

public class VehicleScriptContext extends MTRScriptContext {
    private final VehicleExtension vehicleExtension;
    private final VehicleScriptCallsHolder.Committer scriptCallsHolder;
    private final int[] myCars;
    private final String scriptEntryId;
    private volatile DataFetchMode dataFetchMode = DataFetchMode.ALL;

    @ApiInternal
    public VehicleScriptContext(VehicleExtension vehicleExtension, String scriptEntryId, int[] myCars, boolean fetchDataBeforeExecute) {
        super(scriptEntryId);
        this.vehicleExtension = vehicleExtension;
        this.myCars = myCars;
        this.scriptEntryId = scriptEntryId;
        this.scriptCallsHolder = new VehicleScriptCallsHolder.Committer();

        var vehiclePositions = vehicleExtension.getSmoothedVehicleCarsAndPositions(0);

        for(int i : myCars) {
            if (i < 0 || i >= vehiclePositions.size()) {
                continue;
            }
            scriptCallsHolder.carRenderManagers.put(i, new ScriptRenderManager());
            scriptCallsHolder.carSoundManagers.put(i, new ScriptSoundManager());

            List<ScriptRenderManager> carBogieRenderManagers = new ArrayList<>();
            var bogiePoses = vehiclePositions.get(i).right();
            for(int j = 0; j < bogiePoses.size(); j++) {
                carBogieRenderManagers.add(new ScriptRenderManager());
            }
            scriptCallsHolder.carBogieRenderers.put(i, carBogieRenderManagers);
        }

        String mode = com.lx862.mtrscripting.mod.resource.MTRContentResourceManager.fetchMode(scriptEntryId);
        if (mode != null) {
            dataFetchMode = DataFetchMode.valueOf(mode);
        } else if(fetchDataBeforeExecute) {
            dataFetchMode = DataFetchMode.MANDATORY;
        }
    }

    public void drawCarModel(Object model, int carIndex, @ValueNullable Matrices matrices) {
        ScriptRenderManager renderManager = getCarRenderManager(carIndex);
        if(renderManager == null) return;
        renderManager.drawModel(model, matrices);
    }

    @Deprecated
    public void drawConnModel(Object model, int carIndex, @ValueNullable Matrices matrices) {
        throw new NotImplementedException("Not implemented");
    }

    public void playCarSound(ResourceLocation sound, int carIndex, float x, float y, float z, float volume, float pitch) {
        if(!scriptCallsHolder.carSoundManagers.containsKey(carIndex)) return;
        scriptCallsHolder.carSoundManagers.get(carIndex).playSound(sound, new ScriptVector3f(x, y, z), volume, pitch);
    }

    public void playAnnSound(ResourceLocation sound, float volume, float pitch) {
        if(!scriptCallsHolder.carSoundManagers.containsKey(0)) return;

        if(VehicleRidingMovement.isRiding(vehicleExtension.getId())) {
            scriptCallsHolder.carSoundManagers.get(0).playLocalSound(sound, volume, pitch);
        }
    }

    public String getScriptEntryId() {
        return this.scriptEntryId;
    }

    public int[] getMyCars() {
        return this.myCars;
    }

    public @ValueNullable ScriptRenderManager getCarRenderManager(int car) {
        return scriptCallsHolder.carRenderManagers.get(car);
    }

    public @ValueNullable ScriptSoundManager getCarSoundManager(int car) {
        return scriptCallsHolder.carSoundManagers.get(car);
    }

    public @ValueNullable ScriptRenderManager getCarBogieRenderManager(int car, int bogieIndex) {
        List<ScriptRenderManager> bogieRenderManagers = scriptCallsHolder.carBogieRenderers.get(car);
        return bogieRenderManagers == null || bogieIndex < 0 || bogieIndex >= bogieRenderManagers.size() ? null : bogieRenderManagers.get(bogieIndex);
    }

    @ApiInternal
    public VehicleScriptCallsHolder.Committer getScriptCallsHolder() {
        return scriptCallsHolder;
    }

    @ApiInternal
    public DataFetchMode getDataFetchMode() {
        return dataFetchMode;
    }

    public void setDataFetchMode(String enumName) {
        this.dataFetchMode = DataFetchMode.valueOf(enumName);
    }

    @Override
    public void resetForNextRun() {
        scriptCallsHolder.reset();
    }

    public enum DataFetchMode {
        SKIP,
        MANDATORY,
        ALL
    }
}
