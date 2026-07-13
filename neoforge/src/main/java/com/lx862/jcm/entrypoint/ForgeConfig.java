package com.lx862.jcm.entrypoint;

import com.lx862.jcm.mod.render.gui.screen.ClientConfigScreen;
import org.mtr.mapping.holder.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class ForgeConfig {
    public static void registerConfig(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, (minecraft, screen) ->
                new ClientConfigScreen().withPreviousScreen(new Screen(screen))
        );
    }
}
