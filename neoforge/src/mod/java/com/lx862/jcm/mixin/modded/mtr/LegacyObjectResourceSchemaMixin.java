package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.config.JCMClientConfig;
import java.util.ArrayList;
import java.util.List;
import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.WriterBase;
import org.mtr.legacy.generated.resource.ObjectResourceSchema;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** MTR's legacy converter reads transform arrays from its own reserialized schema. */
@Mixin(value = ObjectResourceSchema.class, remap = false)
public abstract class LegacyObjectResourceSchemaMixin {
    @Unique private final List<Double> jsblock$translation = new ArrayList<>(3);
    @Unique private final List<Double> jsblock$rotation = new ArrayList<>(3);
    @Unique private final List<Double> jsblock$scale = new ArrayList<>(3);
    @Unique private final List<Boolean> jsblock$mirror = new ArrayList<>(3);

    @Inject(method = "updateData(Lorg/mtr/core/serializer/ReaderBase;)V", at = @At("TAIL"))
    private void jsblock$readTransforms(ReaderBase reader, CallbackInfo ci) {
        jsblock$readVector(reader, "translation", jsblock$translation, true);
        jsblock$readVector(reader, "rotation", jsblock$rotation, true);
        jsblock$readVector(reader, "scale", jsblock$scale, false);
        reader.iterateBooleanArray("mirror", jsblock$mirror::clear, value -> {
            if (jsblock$mirror.size() < 3) jsblock$mirror.add(value);
        });
    }

    @Unique
    private static void jsblock$readVector(ReaderBase reader, String key, List<Double> vector, boolean transformAxes) {
        reader.iterateDoubleArray(key, vector::clear, value -> {
            // Both upstream loaders read the same arrays. Only Forge also negates X.
            if (vector.size() >= 3) return;
            boolean negate = transformAxes && (!vector.isEmpty() || JCMClientConfig.INSTANCE.mtrPatch.legacyNteForgeAxes.value());
            vector.add(negate ? -value : value);
        });
    }

    @Inject(method = "serializeData(Lorg/mtr/core/serializer/WriterBase;)V", at = @At("TAIL"))
    private void jsblock$writeTransforms(WriterBase writer, CallbackInfo ci) {
        jsblock$writeVector(writer, "translation", jsblock$translation);
        jsblock$writeVector(writer, "rotation", jsblock$rotation);
        jsblock$writeVector(writer, "scale", jsblock$scale);
        if (jsblock$mirror.size() == 3) {
            var values = writer.writeArray("mirror");
            for (boolean value : jsblock$mirror) values.writeBoolean(value);
        }
    }

    @Unique
    private static void jsblock$writeVector(WriterBase writer, String key, List<Double> vector) {
        if (vector.size() != 3) return;
        var values = writer.writeArray(key);
        for (double value : vector) {
            values.writeDouble(value);
        }
    }
}
