package software.ulpgc.kata3.client;

import software.ulpgc.kata3.model.BookDto;

import java.time.Duration;
import java.util.List;

public class BookApiClient {

    private final Duration timeout;

    public BookApiClient(Duration timeout) {
        this.timeout = timeout;
    }

    public List<BookDto> fetchBooks(String url) throws HttpClientException {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}