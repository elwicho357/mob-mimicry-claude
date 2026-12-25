package dev.mimicry.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.mimicry.MimicryMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** config/mimicry.json. Se crea con los valores por defecto si no existe. */
public class MimicryConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static MimicryConfig instance = new MimicryConfig();

    public double mimicChance = 0.15;
    public float villagerExplosionPower = 1.5f;
    public int sniperShotIntervalTicks = 20;
    public int chickenTntFuseTicks = 80;

    /** Qué tipos puede recibir cada especie (se elige uno al azar). */
    public Map<String, List<String>> typesByEntity = defaultTypes();

    private static Map<String, List<String>> defaultTypes() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("minecraft:cow", List.of("sniper_cow"));
        map.put("minecraft:villager", List.of("boom_villager"));
        map.put("minecraft:pig", List.of("loot_pig"));
        map.put("minecraft:chicken", List.of("tnt_chicken"));
        map.put("minecraft:sheep", List.of("sniper_cow", "tnt_chicken"));
        return map;
    }

    public static MimicryConfig get() {
        return instance;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("mimicry.json");
        try {
            if (Files.exists(path)) {
                MimicryConfig loaded = GSON.fromJson(Files.readString(path), MimicryConfig.class);
                if (loaded != null) instance = loaded;
            } else {
                Files.writeString(path, GSON.toJson(instance));
            }
        } catch (IOException | RuntimeException e) {
            MimicryMod.LOGGER.error("No se pudo leer {}; se usan los valores por defecto", path, e);
        }
        // Evita valores que romperían la lógica.
        instance.sniperShotIntervalTicks = Math.max(1, instance.sniperShotIntervalTicks);
        if (instance.typesByEntity == null) instance.typesByEntity = defaultTypes();
    }
}
