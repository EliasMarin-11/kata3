package software.ulpgc.kata3.transform;

import software.ulpgc.kata3.model.BookDto;
import software.ulpgc.kata3.model.BooksSummary;

import java.util.List;

public class BookSummaryTransformer {

    public BooksSummary summarize(List<BookDto> books) {
        if (books == null) {
            throw new IllegalArgumentException("Book list must not be null");
        }

        List<String> titles = books.stream()
                .map(BookDto::title)
                .toList();

        return new BooksSummary(titles, titles.size());
    }
}