package software.ulpgc.kata3.transform;

import software.ulpgc.kata3.model.BookDto;
import software.ulpgc.kata3.model.BooksSummary;

import java.util.List;

public class BookSummaryTransformer {

    private final int minPublicationYear;

    public BookSummaryTransformer(int minPublicationYear) {
        if (minPublicationYear < 0) {
            throw new IllegalArgumentException("Minimum year must not be negative");
        }

        this.minPublicationYear = minPublicationYear;
    }

    public BooksSummary toSummary(List<BookDto> books) {
        if (books == null) {
            throw new IllegalArgumentException("Book list must not be null");
        }

        List<BookDto> filtered = books.stream()
                .filter(book -> book != null && book.year() >= minPublicationYear)
                .toList();

        List<String> titles = filtered.stream()
                .map(BookDto::title)
                .toList();

        int latestYear = filtered.stream()
                .mapToInt(BookDto::year)
                .max()
                .orElse(0);

        return new BooksSummary(titles, titles.size(), latestYear);
    }
}