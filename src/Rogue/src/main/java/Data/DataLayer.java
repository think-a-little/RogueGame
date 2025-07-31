package Data;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class DataLayer {
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private static final Path SAVES_DIR = Paths.get("saves");

    public static void saveGame(GameSave save) throws IOException {
        Files.createDirectories(SAVES_DIR);
        Path saveFile = SAVES_DIR.resolve(sanitizeFileName(save.getPlayerName()) + ".json");
        mapper.writeValue(saveFile.toFile(), save);
    }

    public static GameSave loadGame(String playerName) throws IOException {
        Path saveFile = SAVES_DIR.resolve(sanitizeFileName(playerName) + ".json");
        return mapper.readValue(saveFile.toFile(), GameSave.class);
    }

    public static List<GameSave> loadAllSaves() throws IOException {
        if (!Files.exists(SAVES_DIR)) return new ArrayList<>();

        return Files.list(SAVES_DIR)
                .filter(p -> p.toString().endsWith(".json"))
                .map(p -> {
                    try {
                        return mapper.readValue(p.toFile(), GameSave.class);
                    } catch (IOException e) {
                        System.err.println("Ошибка загрузки файла сохранения: " + p);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private static String sanitizeFileName(String name) {
        // Заменяем недопустимые символы в именах файлов
        return name.replaceAll("[^a-zA-Z0-9_-]", "_");
    }
}