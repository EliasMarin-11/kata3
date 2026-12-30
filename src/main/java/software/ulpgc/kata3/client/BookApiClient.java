package software.ulpgc.kata3.client;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import software.ulpgc.kata3.model.BookDto;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;

public class BookApiClient {

    private static final Type BOOK_LIST_TYPE =
            new TypeToken<List<BookDto>>() {}.getType();

    private final HttpClient httpClient;
    private final Gson gson;
    private final Duration timeout;

    public BookApiClient(Duration timeout) {
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("Timeout must be positive");
        }

        this.timeout = timeout;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
        this.gson = new Gson();
    }

    public List<BookDto> fetchBooks(String url) throws HttpClientException {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL must not be null or blank");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url.trim()))
                .timeout(timeout)
                .GET()
                .build();

        HttpResponse<String> response;

        try {
            response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
        } catch (HttpTimeoutException e) {
            throw new HttpClientException(
                    HttpClientException.ErrorType.CONNECTION_OR_TIMEOUT,
                    "Request timed out after " + timeout.toMillis() + " ms",
                    e
            );
        } catch (IOException e) {
            throw new HttpClientException(
                    HttpClientException.ErrorType.CONNECTION_OR_TIMEOUT,
                    "Connection error while calling " + url + ": " + e.getMessage(),
                    e
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HttpClientException(
                    HttpClientException.ErrorType.CONNECTION_OR_TIMEOUT,
                    "HTTP request was interrupted",
                    e
            );
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new HttpClientException(
                    HttpClientException.ErrorType.HTTP_STATUS,
                    "Unexpected HTTP status code: " + response.statusCode()
            );
        }

        try {
            List<BookDto> books = gson.fromJson(response.body(), BOOK_LIST_TYPE);

            if (books == null) {
                throw new HttpClientException(
                        HttpClientException.ErrorType.INVALID_JSON,
                        "Response body is empty or not a valid JSON array"
                );
            }

            return List.copyOf(books);

        } catch (JsonParseException e) {
            throw new HttpClientException(
                    HttpClientException.ErrorType.INVALID_JSON,
                    "Invalid JSON received from service: " + e.getMessage(),
                    e
            );
        }
    }
}