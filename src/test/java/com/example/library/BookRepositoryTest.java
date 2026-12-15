package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookRepositoryTest {

    private BookRepository repository;

    @BeforeEach
    void setUp() {
        String url = "jdbc:h2:mem:library_test;DB_CLOSE_DELAY=-1";
        repository = new BookRepository(url, "sa", "");
        repository.createTableIfNotExists();
    }

    @Test
    void saveAndFindById() {
        Book saved = repository.save(new Book(0L, "Effective Java", "Joshua Bloch", 2018, true));

        assertTrue(saved.id() > 0);

        Optional<Book> found = repository.findById(saved.id());
        assertTrue(found.isPresent());
        assertEquals("Effective Java", found.get().title());
        assertEquals("Joshua Bloch", found.get().author());
    }

    @Test
    void findAllReturnsSavedBooks() {
        repository.save(new Book(0L, "Book 1", "Author A", 2020, true));
        repository.save(new Book(0L, "Book 2", "Author B", 2021, false));

        List<Book> books = repository.findAll();

        assertTrue(books.size() >= 2);
    }
}