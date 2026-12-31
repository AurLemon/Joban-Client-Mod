package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.config.JCMClientConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Siding;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArraySet;
import org.mtr.widget.MapComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MapComponent.class, remap = false)
abstract class MapComponentMixin {
    @Shadow @Final private ObjectArraySet<Platform> hoverPlatforms;
    @Shadow @Final private ObjectArraySet<Siding> hoverSidings;

    @Inject(method = "draw", at = @At("TAIL"))
    private void jcmRailDetails(CallbackInfo callback) {
        if (!JCMClientConfig.INSTANCE.mtrPatch.showDashboardTooltip.value()) return;
        var screen = Minecraft.getInstance().screen;
        if (screen == null || hoverPlatforms.size() + hoverSidings.size() != 1) return;
        List<FormattedCharSequence> lines = new ArrayList<>();
        if (!hoverPlatforms.isEmpty()) {
            Platform platform = hoverPlatforms.iterator().next();
            lines.add(Component.translatable("gui.jsblock.map.platform", platform.getName(), platform.getDwellTime() / 1000D)
                    .withStyle(ChatFormatting.YELLOW).getVisualOrderText());
            for (var route : platform.routes) {
                if (route == null) continue;
                var name = Component.literal(route.getName().replace('|', ' ')).withColor(route.getColor() & 0xFFFFFF);
                if (route.getHidden()) name.append(Component.translatable("gui.jsblock.map.hidden").withStyle(ChatFormatting.GRAY));
                lines.add(name.getVisualOrderText());
            }
        } else {
            Siding siding = hoverSidings.iterator().next();
            lines.add(Component.translatable("gui.jsblock.map.siding", siding.getName(), Math.round(siding.getRailLength()))
                    .withStyle(ChatFormatting.YELLOW).getVisualOrderText());
            var cars = siding.getVehicleCars();
            lines.add(Component.translatable("gui.jsblock.map.cars", cars.size(), Math.round(Siding.getTotalVehicleLength(cars))).getVisualOrderText());
            lines.add(Component.translatable("gui.jsblock.map.limit", siding.getIsUnlimited() ? "∞" : siding.getMaxVehicles()).getVisualOrderText());
            if (siding.getIsManual()) lines.add(Component.translatable("gui.jsblock.map.manual").getVisualOrderText());
        }
        screen.setTooltipForNextRenderPass(lines);
    }
}
