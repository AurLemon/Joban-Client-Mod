package com.lx862.jcm.mod.event;

import com.lx862.jcm.mod.Constants;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import com.lx862.mtrscripting.core.primitive.UniqueKey;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.EyeCandyScriptContext;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.event.BlockUseEvent;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.mtr.block.BlockEyeCandy;
import org.mtr.registry.Items;

@EventBusSubscriber(modid = Constants.MOD_ID)
public final class EyeCandyInteractionEvents {
    private EyeCandyInteractionEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getItemStack().isEmpty() || event.getItemStack().is(Items.BRUSH.get())) {
            return;
        }

        if (!(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof BlockEyeCandy)
                || !(event.getLevel().getBlockEntity(event.getPos()) instanceof BlockEyeCandy.EyeCandyBlockEntity blockEntity)) {
            return;
        }

        if (event.getLevel().isClientSide()) {
            ScriptInstance<?> scriptInstance = MTRContentScripting.getScriptManager().getInstanceManager().getInstance(
                    new UniqueKey("eyecandy", blockEntity.getModelId(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ())
            );
            if (scriptInstance != null && scriptInstance.getContextObject() instanceof EyeCandyScriptContext eyeCandyScriptContext) {
                eyeCandyScriptContext.events().onBlockUse.trigger(new BlockUseEvent(event.getEntity(), event.getItemStack()));
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        } else {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }
}
