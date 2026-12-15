package com.example.library;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public record Book(
    long id,
    String title,
    String author,
    int publishedYear,
    boolean available
) {
    public Book {
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(author, "author must not be null");
        if (title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (publishedYear < 1400 || publishedYear > Year.now().getValue()) {
            throw new IllegalArgumentException("invalid publishedYear: " + publishedYear);
        }
    }

    // 貸出処理を行い、状態を変えた新しいBookを返す
    public Book borrow() {
        if (!available) {
            throw new IllegalStateException("Book is already borrowed: id=" + id);
        }
        return new Book(id, title, author, publishedYear, false);
    }

    // 返却処理を行い、貸出可能に戻した新しいBookを返す
    public Book returnBook() {
        if (available) {
            throw new IllegalStateException("Book is not borrowed: id=" + id);
        }
        return new Book(id, title, author, publishedYear, true);
    }

    // 著者ごとの貸出可能冊数を集計する
    public static Map<String, Long> countAvailableByAuthor(List<Book> books) {
        return books.stream()
                .filter(Book::available)
                .collect(Collectors.groupingBy(Book::author, Collectors.counting()));
    }
}