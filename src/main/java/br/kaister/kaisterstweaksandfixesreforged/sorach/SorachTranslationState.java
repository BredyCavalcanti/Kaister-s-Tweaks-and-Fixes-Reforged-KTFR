package br.kaister.kaisterstweaksandfixesreforged.sorach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Client-local state and translations for the optional Myriad Legends Sorach wheel. */
public final class SorachTranslationState {
    private static final Path CONFIG = Path.of("config", "ktfr-sorach.properties");
    private static final Map<String, String> ENGLISH = Map.ofEntries(
            Map.entry("SKY", "Sky"), Map.entry("SELF", "I"), Map.entry("THOU", "Thou"),
            Map.entry("EARTH", "Earth"), Map.entry("COMERS", "Comers"), Map.entry("ALL", "All"),
            Map.entry("BURN", "Burn"), Map.entry("REND", "Rend"), Map.entry("HUSH", "Hush"),
            Map.entry("FALL", "Fall"), Map.entry("HALT", "Halt"), Map.entry("UTTERLY", "Utterly"),
            Map.entry("LASTING", "Lasting"), Map.entry("DISMISS", "Dismiss"), Map.entry("ALSO", "Also"),
            Map.entry("KNEEL", "Kneel"), Map.entry("ENGRAVE", "Engrave"), Map.entry("WARD", "Ward"),
            Map.entry("RETURN", "Return"), Map.entry("RESTORE", "Restore"), Map.entry("HEAR", "Hear"),
            Map.entry("HARMONY", "Harmony")
    );
    private static final Map<String, String> PORTUGUESE = Map.ofEntries(
            Map.entry("SKY", "Céu"), Map.entry("SELF", "Eu"), Map.entry("THOU", "Tu"),
            Map.entry("EARTH", "Terra"), Map.entry("COMERS", "Os que vêm"), Map.entry("ALL", "Todos"),
            Map.entry("BURN", "Queimar"), Map.entry("REND", "Rasgar"), Map.entry("HUSH", "Silenciar"),
            Map.entry("FALL", "Cair"), Map.entry("HALT", "Parar"), Map.entry("UTTERLY", "Por completo"),
            Map.entry("LASTING", "Duradouro"), Map.entry("DISMISS", "Desfazer"), Map.entry("ALSO", "Também"),
            Map.entry("KNEEL", "Ajoelhar"), Map.entry("ENGRAVE", "Gravar"), Map.entry("WARD", "Proteger"),
            Map.entry("RETURN", "Retornar"), Map.entry("RESTORE", "Restaurar"), Map.entry("HEAR", "Ouvir"),
            Map.entry("HARMONY", "Harmonia")
    );

    private static boolean loaded;
    private static boolean enabled;

    private SorachTranslationState() {}

    public static synchronized boolean toggle() {
        load();
        enabled = !enabled;
        save();
        return enabled;
    }

    public static synchronized boolean isEnabled() {
        load();
        return enabled;
    }

    public static String translate(String wordId, String original, String language) {
        if (!isEnabled()) return original;
        Map<String, String> dictionary = "pt_br".equalsIgnoreCase(language) ? PORTUGUESE : ENGLISH;
        return dictionary.getOrDefault(wordId, original);
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (Files.exists(CONFIG)) {
                for (String line : Files.readAllLines(CONFIG)) {
                    if (line.startsWith("enabled=")) {
                        enabled = Boolean.parseBoolean(line.substring("enabled=".length()).trim());
                        break;
                    }
                }
            }
        } catch (IOException ignored) {
            enabled = false;
        }
    }

    private static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Files.writeString(CONFIG, "enabled=" + enabled + System.lineSeparator());
        } catch (IOException ignored) {
            // The toggle remains active for this session if persistence is unavailable.
        }
    }
}
