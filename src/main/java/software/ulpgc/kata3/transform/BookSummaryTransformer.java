package software.ulpgc.kata3.transform;

import software.ulpgc.kata3.model.BookDto;
import software.ulpgc.kata3.model.BooksSummary;

import java.util.List;

public class BookSummaryTransformer {

    private final int minYear;

    public BookSummaryTransformer(int minYear) {
        if (minYear < 0) {
            throw new IllegalArgumentException("Minimum year must not be negative");
        }

        this.minYear = minYear;
    }

    public BooksSummary toSummary(List<BookDto> books) {
        if (books == null) {
            throw new IllegalArgumentException("Book list must not be null");
        }

        List<String> titles = books.stream()
                .filter(book -> book != null && book.year() >= minYear)
                .map(BookDto::title)
                .toList();

        return new BooksSummary(titles, titles.size());
    }
}