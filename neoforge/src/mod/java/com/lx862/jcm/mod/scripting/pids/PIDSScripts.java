package com.lx862.jcm.mod.scripting.pids;

import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.jcm.mod.client.screen.PidsPresetCatalog.PresetDefinition;
import com.lx862.mtrscripting.core.api.ScriptConfigAccess;
import com.lx862.mtrscripting.core.primitive.ParsedScript;
import com.lx862.mtrscripting.core.primitive.ScriptContent;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class PIDSScripts {
    private static final Map<String, Optional<ParsedScript>> SCRIPTS = new HashMap<>();
    private static final Map<PIDSBlockEntity, PIDSScriptInstance> INSTANCES = new IdentityHashMap<>();

    private PIDSScripts() {}

    private static Optional<ParsedScript> parse(PresetDefinition preset) {
        try {
            var manager = MTRContentScripting.getScriptManager();
            if (manager == null) return Optional.empty();
            var contents = new ArrayList<ScriptContent>();
            for (String text : preset.scriptTexts()) {
                contents.add(new ScriptContent(ResourceLocation.fromNamespaceAndPath("jsblock", "internal/pids/" + contents.size()), text));
            }
            for (String file : preset.scriptFiles()) {
                ResourceLocation id = ResourceLocation.parse(file);
                try (var stream = Minecraft.getInstance().getResourceManager().open(id)) {
                    String source = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                    if (!source.isBlank()) contents.add(new ScriptContent(id, source));
                } catch (IOException error) {
                    org.slf4j.LoggerFactory.getLogger(PIDSScripts.class).warn("Cannot read {} for PIDS preset {}", id, preset.id(), error);
                }
            }
            if (contents.isEmpty()) return Optional.empty();
            return Optional.ofNullable(manager.parseScript(preset.id() + " (pids)", "pids", contents));
        } catch (RuntimeException error) {
            org.slf4j.LoggerFactory.getLogger(PIDSScripts.class).warn("Cannot load PIDS preset {}", preset.id(), error);
            return Optional.empty();
        }
    }

    public static boolean render(PresetDefinition preset, PIDSBlockEntity entity, LongArrayList platforms,
            ObjectArrayList<ArrivalResponse> arrivals, float width, float height, Font font,
            Matrix4f matrix, Matrix4f face, net.minecraft.core.Direction facing, MultiBufferSource buffers, int light) {
        if (ScriptConfigAccess.skipScriptParsing()) return false;
        var script = SCRIPTS.computeIfAbsent(preset.id(), ignored -> parse(preset)).orElse(null);
        if (script == null || script.duringFailCooldown()) return false;
        var instance = INSTANCES.get(entity);
        if (instance == null || instance.getScript() != script) {
            if (instance != null) instance.dispose();
            instance = new PIDSScriptInstance(entity, script);
            INSTANCES.put(entity, instance);
        }
        if (instance.scriptTask == null || instance.scriptTask.isDone()) {
            instance.setWrapperObject(new PIDSWrapper(entity, platforms, arrivals, Math.round(width), Math.round(height)));
            instance.context.setPanel(instance.getWrapperObject());
            script.invokeRenderFunctions(instance, instance.context::publish);
        }
        instance.context.readySounds.invoke(entity.getLevel(), new com.lx862.mtrscripting.core.util.ScriptVector3f(entity.getBlockPos()));
        var frame = instance.context.frame();
        for (var command : frame.commands()) command.render(font, matrix, buffers, light);
        var pos = entity.getBlockPos();
        var worldTransform = new org.mtr.render.StoredMatrixTransformations(pos.getX(), pos.getY(), pos.getZ());
        Matrix4f local = new Matrix4f(face).scale(96);
        worldTransform.add(stack -> stack.mulPose(local));
        frame.renderer().invoke(entity.getLevel(), worldTransform, facing, light);
        return true;
    }

    public static void tick() {
        INSTANCES.values().removeIf(instance -> {
            if (!instance.shouldInvalidate()) return false;
            instance.dispose();
            return true;
        });
    }

    public static void collectDebugInstances(Map<String, com.lx862.mtrscripting.core.primitive.ScriptInstance<?>> output) {
        INSTANCES.forEach((entity, instance) -> output.put(instance.preset + " " + entity.getBlockPos().toShortString(), instance));
    }

    public static void clear() {
        INSTANCES.values().forEach(PIDSScriptInstance::dispose);
        INSTANCES.clear();
        SCRIPTS.clear();
    }
}
