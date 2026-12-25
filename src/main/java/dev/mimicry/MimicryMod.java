package dev.mimicry;

import dev.mimicry.command.SummonMimicCommand;
import dev.mimicry.config.MimicryConfig;
import dev.mimicry.mimic.MimicManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MimicryMod implements ModInitializer {
    public static final String MOD_ID = "mimicry";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        MimicryConfig.load();
        MimicManager.init(); // registra el Data Attachment antes de cargar mundos

        // Se dispara para mobs nuevos Y para los cargados desde disco:
        // es el único sitio donde hace falta instalar la IA.
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof PathAwareEntity mob) {
                MimicManager.installGoal(mob);
            }
        });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> SummonMimicCommand.register(dispatcher));
    }
}
