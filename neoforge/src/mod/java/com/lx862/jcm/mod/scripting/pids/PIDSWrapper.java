package com.lx862.jcm.mod.scripting.pids;

import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import com.lx862.mtrscripting.mod.impl.mtr.pids.ArrivalsWrapper;
import org.mtr.MTRClient;
import org.mtr.core.data.Station;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongImmutableList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class PIDSWrapper {
    final long tick, dayTime;
    final String weather;
    public final String type;
    public final int rows, width, height;
    private final boolean key, hidePlatform;
    private final ScriptVector3f pos;
    private final Station station;
    private final String[] messages;
    private final boolean[] hidden;
    private final LongImmutableList platforms;
    private final ArrivalsWrapper arrivals;

    PIDSWrapper(PIDSBlockEntity entity, LongArrayList ids, ObjectArrayList<ArrivalResponse> responses, int width, int height) {
        this.width = width;
        this.height = height;
        type = entity.getPIDSType();
        var level = java.util.Objects.requireNonNull(entity.getLevel());
        tick = level.getGameTime();
        dayTime = level.getDayTime();
        weather = level.isThundering() ? "Thunder" : level.isRaining() ? "Rainy" : "Sunny";
        rows = entity.getRowAmount();
        pos = new ScriptVector3f(entity.getBlockPos());
        station = MTRClient.findStation(entity.getBlockPos());
        key = entity.isKeyBlock();
        hidePlatform = entity.platformNumberHidden();
        messages = entity.getCustomMessages().clone();
        hidden = entity.getRowHidden().clone();
        platforms = new LongImmutableList(ids.toLongArray());
        arrivals = new ArrivalsWrapper(responses);
    }

    public LongImmutableList getTargetPlatformIds() { return platforms; }
    public ScriptVector3f blockPos() { return pos; }
    public boolean isKeyBlock() { return key; }
    public boolean isRowHidden(int i) { return i >= 0 && i < hidden.length && hidden[i]; }
    public String getCustomMessage(int i) { return i >= 0 && i < messages.length ? messages[i] : null; }
    public boolean isPlatformNumberHidden() { return hidePlatform; }
    public Station station() { return station; }
    public ArrivalsWrapper arrivals() { return arrivals; }
}
