package com.lx862.jcm.entrypoint;

import com.lx862.jcm.mod.util.JCMUtil;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.ForgeRegistries;
import net.neoforged.neoforge.registries.MissingMappingsEvent;
import org.mtr.mapping.holder.Identifier;

public class MigrateMapping {
    @SubscribeEvent
    public void migrate(MissingMappingsEvent event) {
        event.getAllMappings(ForgeRegistries.BLOCKS.getRegistryKey()).forEach(entry -> {
            ResourceLocation newId = JCMUtil.getMigrationId(new Identifier(entry.getKey())).data;
            if(!newId.equals(entry.getKey())) {
                entry.remap(ForgeRegistries.BLOCKS.getValue(newId));
            }
        });
    }
}
