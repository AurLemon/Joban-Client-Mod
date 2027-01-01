package com.lx862.jcm.mod.blockentity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class SoundLooperBlockEntity extends BlockEntity {
    public static final SoundSource[] SOURCE_LIST = {
            SoundSource.MASTER,
            SoundSource.MUSIC,
            SoundSource.WEATHER,
            SoundSource.AMBIENT,
            SoundSource.PLAYERS,
            SoundSource.BLOCKS,
            SoundSource.VOICE
    };

    private String soundId = "";
    private BlockPos corner1 = BlockPos.ZERO;
    private BlockPos corner2 = BlockPos.ZERO;
    private int repeatTick = 20;
    private float volume = 1;
    private int soundCategory = 0;
    private boolean needRedstone = false;
    private boolean limitRange = false;

    public SoundLooperBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.SOUND_LOOPER.get(), pos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("repeat_tick", repeatTick);
        tag.putString("sound_id", soundId);
        tag.putInt("sound_category", soundCategory);
        tag.putFloat("volume", volume);
        tag.putBoolean("need_redstone", needRedstone);
        tag.putBoolean("limit_range", limitRange);
        tag.putLong("pos_1", corner1.asLong());
        tag.putLong("pos_2", corner2.asLong());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        repeatTick = tag.getInt("repeat_tick");
        soundId = tag.getString("sound_id");
        soundCategory = Math.floorMod(tag.getInt("sound_category"), SOURCE_LIST.length);
        volume = normalizeVolume(tag.getFloat("volume"));
        needRedstone = tag.getBoolean("need_redstone");
        limitRange = tag.getBoolean("limit_range");
        corner1 = BlockPos.of(tag.getLong("pos_1"));
        corner2 = BlockPos.of(tag.getLong("pos_2"));
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SoundLooperBlockEntity blockEntity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        if (blockEntity.repeatTick <= 0 || blockEntity.soundId == null || blockEntity.soundId.isBlank()) {
            return;
        }

        if (serverLevel.getGameTime() % blockEntity.repeatTick != 0) {
            return;
        }

        if (blockEntity.needRedstone && !serverLevel.hasNeighborSignal(pos)) {
            return;
        }

        ResourceLocation soundLocation = ResourceLocation.tryParse(blockEntity.soundId);
        if (soundLocation == null) {
            return;
        }

        // Resource-pack sounds need not have an entry in the server registry.
        SoundEvent soundEvent = BuiltInRegistries.SOUND_EVENT.getOptional(soundLocation)
                .orElseGet(() -> SoundEvent.createVariableRangeEvent(soundLocation));

        SoundSource soundSource = SOURCE_LIST[Math.floorMod(blockEntity.soundCategory, SOURCE_LIST.length)];

        if (!blockEntity.limitRange) {
            serverLevel.playSound(null, pos, soundEvent, soundSource, blockEntity.volume, 1);
            return;
        }

        AABB range = new AABB(blockEntity.corner1).minmax(new AABB(blockEntity.corner2));
        double fadeDistance = Math.max(0.001D, 16D * blockEntity.volume);
        for (Player player : serverLevel.players()) {
            if (!range.contains(player.position())) {
                continue;
            }

            double distance = Math.sqrt(player.blockPosition().distSqr(pos));
            float calculatedVolume = (float) Math.max(0, (1 - distance / fadeDistance) * blockEntity.volume);
            if (calculatedVolume > 0) {
                player.playNotifySound(soundEvent, soundSource, calculatedVolume, 1);
            }
        }
    }

    public void setData(
            String soundId,
            int soundCategory,
            int repeatTick,
            float volume,
            boolean needRedstone,
            boolean limitRange,
            BlockPos corner1,
            BlockPos corner2) {
        this.soundId = soundId == null ? "" : soundId.trim();
        this.soundCategory = Math.floorMod(soundCategory, SOURCE_LIST.length);
        this.repeatTick = Math.max(1, repeatTick);
        this.volume = normalizeVolume(volume);
        this.needRedstone = needRedstone;
        this.limitRange = limitRange;
        this.corner1 = corner1 == null ? BlockPos.ZERO : corner1;
        this.corner2 = corner2 == null ? BlockPos.ZERO : corner2;
        setChanged();
    }

    private static float normalizeVolume(float volume) {
        if (!Float.isFinite(volume)) {
            return 1.0F;
        }
        return Math.max(0.0F, Math.min(volume, 16.0F));
    }

    public String getSoundId() {
        return soundId;
    }

    public BlockPos getCorner1() {
        return corner1;
    }

    public BlockPos getCorner2() {
        return corner2;
    }

    public int getRepeatTick() {
        return repeatTick;
    }

    public float getVolume() {
        return volume;
    }

    public int getSoundCategory() {
        return soundCategory;
    }

    public boolean isNeedRedstone() {
        return needRedstone;
    }

    public boolean isLimitRange() {
        return limitRange;
    }
}
