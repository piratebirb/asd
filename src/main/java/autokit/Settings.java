package autokit;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** The firework toggle. The setting is on unless the marker file exists. */
final class Settings {
    private static final Path OFF = FabricLoader.getInstance().getConfigDir().resolve("autokit-ignore-duration");
    static boolean checkDuration = !Files.exists(OFF);

    private static final Path ENCHANTS = FabricLoader.getInstance().getConfigDir().resolve("autokit-enchants.txt");
    /** Registry names of the enchantments that are compared. */
    static final Set<String> enchants = load();

    private static Set<String> load() {
        try {
            if (Files.exists(ENCHANTS)) {
                Set<String> saved = new HashSet<>(Files.readAllLines(ENCHANTS));
                saved.remove("");
                return saved;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        Set<String> start = new HashSet<>();
        for (String id : new String[] {"unbreaking", "mending", "wind_burst", "breach", "density",
                "blast_protection", "lunge"}) start.add("minecraft:" + id);
        return start;
    }

    static void saveEnchants() {
        try {
            Files.write(ENCHANTS, enchants);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void toggleDuration() {
        checkDuration = !checkDuration;
        try {
            if (checkDuration) Files.deleteIfExists(OFF);
            else Files.writeString(OFF, "");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
