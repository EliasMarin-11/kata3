package software.ulpgc.kata3.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.kata3.model.BooksSummary;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonSummaryWriter {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public void write(BooksSummary summary, Path outputPath) throws IOException {
        if (summary == null) {
            throw new IllegalArgumentException("Summary must not be null");
        }

        if (outputPath == null) {
            throw new IllegalArgumentException("Output path must not be null");
        }

        Path parent = outputPath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        String json = gson.toJson(summary);

        Files.writeString(outputPath, json, StandardCharsets.UTF_8);
    }
}