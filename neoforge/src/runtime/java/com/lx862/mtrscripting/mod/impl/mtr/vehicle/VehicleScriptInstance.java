package com.lx862.mtrscripting.mod.impl.mtr.vehicle;

import com.lx862.mtrscripting.core.primitive.ParsedScript;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import net.minecraft.client.Minecraft;
import org.mtr.client.MinecraftClientData;
import org.mtr.data.VehicleExtension;

import java.util.HashSet;
import java.util.Set;

public class VehicleScriptInstance extends ScriptInstance<VehicleWrapper> {
    private final VehicleExtension vehicleExtension;
    private final Set<Integer> renderedCarsThisFrame;
    private final Set<Long> renderedBogiesThisFrame;
    public final VehicleScriptCallsHolder.Captured capturedScriptCalls;

    public VehicleScriptInstance(VehicleScriptContext context, VehicleExtension vehicleExtension, ParsedScript script) {
        super(context, script);
        this.vehicleExtension = vehicleExtension;
        this.renderedCarsThisFrame = new HashSet<>();
        this.renderedBogiesThisFrame = new HashSet<>();
        this.capturedScriptCalls = new VehicleScriptCallsHolder.Captured();
    }

    public boolean shouldInvalidate() {
        boolean notInGame = Minecraft.getInstance().level == null;
        return notInGame || MinecraftClientData.getInstance().vehicles.stream().noneMatch(v -> v.getId() == vehicleExtension.getId());
    }

    public void beginRenderFrame() {
        renderedCarsThisFrame.clear();
        renderedBogiesThisFrame.clear();
    }

    public boolean markCarRendered(int carIndex) {
        return renderedCarsThisFrame.add(carIndex);
    }

    public boolean markBogieRendered(int carIndex, int bogieIndex) {
        long key = (((long) carIndex) << 32) | (bogieIndex & 0xffffffffL);
        return renderedBogiesThisFrame.add(key);
    }
}
