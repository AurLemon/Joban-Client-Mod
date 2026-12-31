package com.lx862.jcm.mod.client.screen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.PngInfo;

/** A vertical strip can be shared by the display and both preview screens. */
public final class PidsAnimation {
    private static final Map<ResourceLocation, PidsAnimation> CACHE = new HashMap<>();
    private static final Frame STILL = new Frame(0, 1, 1);
    private static final PidsAnimation STATIC = new PidsAnimation(new Frame[]{STILL});
    private final Frame[] frames;

    private PidsAnimation(Frame[] frames) { this.frames = frames; }

    public record Frame(int index, int count, long end) {
        public float top() { return (float) index / count; }
        public float bottom() { return (index + 1F) / count; }
    }

    static void clear() { CACHE.clear(); }

    public static Frame current(ResourceLocation texture) {
        PidsAnimation animation = CACHE.computeIfAbsent(texture, PidsAnimation::load);
        var level = Minecraft.getInstance().level;
        if (animation == STATIC || level == null) return animation.frames[0];
        Frame[] frames = animation.frames;
        long tick = Math.floorMod(level.getGameTime(), frames[frames.length - 1].end);
        int low = 0, high = frames.length - 1;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (tick < frames[middle].end) high = middle;
            else low = middle + 1;
        }
        return frames[low];
    }

    static void preview(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        Frame frame = current(texture);
        graphics.blit(texture, x, y, 0, 0F, (float) height * frame.index, width, height, width, height * frame.count);
    }

    private static PidsAnimation load(ResourceLocation texture) {
        var resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) return STATIC;
        try {
            var metadata = resource.get().metadata().getSection(AnimationMetadataSection.SERIALIZER);
            if (metadata.isEmpty()) return STATIC;
            var animation = metadata.get();
            PngInfo png;
            try (var stream = resource.get().open()) {
                png = PngInfo.fromStream(stream);
            }
            var size = animation.calculateFrameSize(png.width(), png.height());
            if (size.width() != png.width() || png.height() % size.height() != 0) return STATIC;
            int count = png.height() / size.height();
            if (count < 2 || count > 32768) return STATIC;
            var frames = new ArrayList<Frame>();
            animation.forEachFrame((index, duration) -> {
                if (index < 0 || index >= count || duration < 1) throw new IllegalArgumentException("Invalid frame");
                frames.add(new Frame(index, count, (frames.isEmpty() ? 0L : frames.getLast().end) + duration));
            });
            if (frames.isEmpty()) {
                long duration = Math.max(1, animation.getDefaultFrameTime());
                for (int i = 0; i < count; i++) frames.add(new Frame(i, count, (i + 1) * duration));
            }
            return new PidsAnimation(frames.toArray(Frame[]::new));
        } catch (IOException | RuntimeException error) {
            org.slf4j.LoggerFactory.getLogger(PidsAnimation.class).warn("Invalid PIDS animation {}", texture, error);
            return STATIC;
        }
    }
}
