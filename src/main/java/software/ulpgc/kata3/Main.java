package software.ulpgc.kata3;

import software.ulpgc.kata3.client.BookApiClient;
import software.ulpgc.kata3.client.HttpClientException;
import software.ulpgc.kata3.io.JsonSummaryWriter;
import software.ulpgc.kata3.model.BookDto;
import software.ulpgc.kata3.model.BooksSummary;
import software.ulpgc.kata3.server.LocalBookServer;
import software.ulpgc.kata3.transform.BookSummaryTransformer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public class Main {

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(1);
    private static final Path DEFAULT_OUTPUT = Path.of("output", "books-summary.json");
    private static final int MIN_PUBLICATION_YEAR = 2015;

    public static void main(String[] args) {
        BookApiClient client = new BookApiClient(DEFAULT_TIMEOUT);
        BookSummaryTransformer transformer = new BookSummaryTransformer(MIN_PUBLICATION_YEAR);
        JsonSummaryWriter writer = new JsonSummaryWriter();

        try (LocalBookServer server = new LocalBookServer()) {
            String targetUrl = resolveUrl(args, server.baseUrl());

            List<BookDto> books = client.fetchBooks(targetUrl);
            BooksSummary summary = transformer.toSummary(books);

            writer.write(summary, DEFAULT_OUTPUT);

            System.out.println("Summary saved to: " + DEFAULT_OUTPUT);
            System.out.println(Files.readString(DEFAULT_OUTPUT));

        } catch (HttpClientException e) {
            System.err.println("[" + e.errorType() + "] " + e.getMessage());
        } catch (IOException e) {
            System.err.println("[IO_ERROR] " + e.getMessage());
        }
    }

    private static String resolveUrl(String[] args, String baseUrl) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            String arg = args[0].trim();
            return arg.startsWith("http") ? arg : baseUrl + arg;
        }

        return baseUrl + "/books";
    }
}