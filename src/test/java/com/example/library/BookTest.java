package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BookTest {

    @Test
    void borrowChangesAvailableToFalseAndKeepsOriginalImmutable() {
        Book original = new Book(1L, "Clean Code", "Robert C. Martin", 2008, true);

        Book borrowed = original.borrow();

        assertTrue(original.available());
        assertFalse(borrowed.available());
        assertEquals(original.id(), borrowed.id());
    }

    @Test
    void borrowThrowsWhenAlreadyBorrowed() {
        Book borrowedBook = new Book(1L, "Clean Code", "Robert C. Martin", 2008, false);

        assertThrows(IllegalStateException.class, borrowedBook::borrow);
    }

    @Test
    void invalidTitleThrowsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Book(1L, "   ", "Author", 2020, true)
        );
    }

    @Test
    void countAvailableByAuthorAggregatesOnlyAvailableBooks() {
        List<Book> books = List.of(
                new Book(1L, "Book A", "Alice", 2020, true),
                new Book(2L, "Book B", "Alice", 2021, false),
                new Book(3L, "Book C", "Bob", 2022, true)
        );

        Map<String, Long> counts = Book.countAvailableByAuthor(books);

        assertEquals(1L, counts.get("Alice"));
        assertEquals(1L, counts.get("Bob"));
        assertFalse(counts.containsKey("Charlie"));
    }
}