
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class GameStorage {

    // Store the save file in the project directory, rather than inside src
    private static final Path SAVE_FILE = Path.of("data", "games.json");

    // Pretty printing makes the JSON file easier to inspect and edit manually.
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static void saveGames(List<String> games) throws IOException {
        String json = gson.toJson(games);

        Files.writeString(SAVE_FILE, json, StandardCharsets.UTF_8);
    }

    public static List<String> loadGames() throws IOException {
        if (!Files.exists(SAVE_FILE)) {
            return new ArrayList<>();
        }

        // Gson needs the generic List<String> type so it knows what to deserialize.
        Type listType = new TypeToken<List<String>>() {}.getType();

        try {
            String json = Files.readString(SAVE_FILE, StandardCharsets.UTF_8);

            List<String> games = gson.fromJson(json, listType);

            // An empty JSON file or JSON null should result in an empty backlog.
            return games == null ? new ArrayList<>() : games;

        } catch (JsonParseException e) {
            throw new IOException("The save file contains invalid JSON.", e);
        }
    }
}
