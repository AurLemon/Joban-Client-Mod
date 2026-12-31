package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import com.lx862.mtrscripting.core.primitive.UniqueKey;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.EyeCandyScriptContext;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.event.BlockUseEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.BlockEyeCandy;
import org.mtr.block.BlockWaterloggable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockEyeCandy.class, remap = false)
public abstract class BlockEyecandyMixin extends BlockWaterloggable {
    protected BlockEyecandyMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "getCollisionShape", at = @At("RETURN"), cancellable = true)
    private void jsblock$getCollisionShape(
            BlockState state,
            net.minecraft.world.level.BlockGetter world,
            BlockPos pos,
            CollisionContext context,
            CallbackInfoReturnable<VoxelShape> cir
    ) {
        if (!(world instanceof net.minecraft.client.multiplayer.ClientLevel) || !MTRContentScripting.isReady()) return;
        if (!(world.getBlockEntity(pos) instanceof BlockEyeCandy.EyeCandyBlockEntity blockEntity)) {
            return;
        }

        ScriptInstance<?> scriptInstance = MTRContentScripting.getScriptManager().getInstanceManager().getInstance(
                new UniqueKey("eyecandy", blockEntity.getModelId(), pos.getX(), pos.getY(), pos.getZ())
        );
        if (scriptInstance != null && scriptInstance.getContextObject() instanceof EyeCandyScriptContext eyeCandyScriptContext) {
            VoxelShape shape = eyeCandyScriptContext.getCollisionShape();
            if (shape != null) {
                cir.setReturnValue(shape);
            }
        }
    }

    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, CollisionContext context) {
        if (world instanceof net.minecraft.client.multiplayer.ClientLevel && MTRContentScripting.isReady()
                && world.getBlockEntity(pos) instanceof BlockEyeCandy.EyeCandyBlockEntity blockEntity) {
            ScriptInstance<?> scriptInstance = MTRContentScripting.getScriptManager().getInstanceManager().getInstance(
                    new UniqueKey("eyecandy", blockEntity.getModelId(), pos.getX(), pos.getY(), pos.getZ())
            );
            if (scriptInstance != null && scriptInstance.getContextObject() instanceof EyeCandyScriptContext eyeCandyScriptContext) {
                VoxelShape shape = eyeCandyScriptContext.getOutlineShape();
                if (shape != null) {
                    return shape;
                }
            }
        }
        return super.getShape(state, world, pos, context);
    }

    @Inject(method = "useWithoutItem", at = @At("RETURN"), cancellable = true)
    private void jsblock$onUseWithoutItem(
            BlockState state,
            Level world,
            BlockPos pos,
            Player player,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (cir.getReturnValue() == InteractionResult.SUCCESS) {
            return;
        }

        if (world.isClientSide() && MTRContentScripting.isReady() && world.getBlockEntity(pos) instanceof BlockEyeCandy.EyeCandyBlockEntity blockEntity) {
            ScriptInstance<?> scriptInstance = MTRContentScripting.getScriptManager().getInstanceManager().getInstance(
                    new UniqueKey("eyecandy", blockEntity.getModelId(), pos.getX(), pos.getY(), pos.getZ())
            );
            if (scriptInstance != null && scriptInstance.getContextObject() instanceof EyeCandyScriptContext eyeCandyScriptContext) {
                eyeCandyScriptContext.events().onBlockUse.trigger(new BlockUseEvent(player, player.getMainHandItem()));
                cir.setReturnValue(InteractionResult.SUCCESS);
            }

        }
    }
}
