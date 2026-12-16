package com.example.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoanRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:mem:library_loan_test;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private BookRepository bookRepository;
    private LoanRepository loanRepository;

    @BeforeEach
    void setUp() throws SQLException {
        // 外部キー制約があるため、毎回 loans -> books の順で落として作り直す
        try (Connection conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS loans");
            stmt.execute("DROP TABLE IF EXISTS books");
        }

        bookRepository = new BookRepository(JDBC_URL, USER, PASSWORD);
        loanRepository = new LoanRepository(JDBC_URL, USER, PASSWORD);

        bookRepository.createTableIfNotExists();
        loanRepository.createTableIfNotExists();
    }

    @Test
    void findSummariesByBorrowerJoinsBooksAndLoansAndHandlesOptionalReturnDate() {
        Book ddd = bookRepository.save(new Book(0L, "Domain-Driven Design", "Eric Evans", 2003, false));
        Book refactoring = bookRepository.save(new Book(0L, "Refactoring", "Martin Fowler", 2018, true));

        // 1件目：未返却（returned_on = NULL）
        loanRepository.insertLoan(ddd.id(), "Sato", LocalDate.of(2026, 12, 1));
        // 2件目：返却済み（returned_on に日付あり）
        long secondLoanId = loanRepository.insertLoan(refactoring.id(), "Sato", LocalDate.of(2026, 11, 10));
        markReturned(secondLoanId, LocalDate.of(2026, 11, 20));
        // 別利用者の貸出（Sato の検索結果には混ざらないことを確認する用）
        loanRepository.insertLoan(ddd.id(), "Suzuki", LocalDate.of(2026, 12, 5));

        List<LoanSummary> summaries = loanRepository.findSummariesByBorrower("Sato");

        assertEquals(2, summaries.size());

        // ORDER BY loaned_on DESC, id DESC なので 12/01 の未返却データが先頭に来る
        LoanSummary latest = summaries.get(0);
        assertEquals("Domain-Driven Design", latest.bookTitle());
        assertEquals(LocalDate.of(2026, 12, 1), latest.loanedOn());
        assertTrue(latest.returnedOn().isEmpty());
        assertFalse(latest.isReturned());

        LoanSummary older = summaries.get(1);
        assertEquals("Refactoring", older.bookTitle());
        assertEquals(LocalDate.of(2026, 11, 10), older.loanedOn());
        assertTrue(older.returnedOn().isPresent());
        assertEquals(LocalDate.of(2026, 11, 20), older.returnedOn().get());
        assertTrue(older.isReturned());
    }

    @Test
    void aggregateLoanStatsByBookCountsTotalAndActiveLoansIncludingZero() {
        Book book1 = bookRepository.save(new Book(0L, "Book One", "Author A", 2020, false));
        Book book2 = bookRepository.save(new Book(0L, "Book Two", "Author B", 2021, true));
        Book book3 = bookRepository.save(new Book(0L, "Book Three", "Author C", 2022, true)); // 貸出0件

        // Book One：計2回借りられ、1回返却済み・1回貸出中
        long loan1 = loanRepository.insertLoan(book1.id(), "Sato", LocalDate.of(2026, 10, 1));
        markReturned(loan1, LocalDate.of(2026, 10, 10));
        loanRepository.insertLoan(book1.id(), "Suzuki", LocalDate.of(2026, 12, 1));

        // Book Two：計1回借りられ、返却済み（貸出中は0件）
        long loan2 = loanRepository.insertLoan(book2.id(), "Tanaka", LocalDate.of(2026, 11, 1));
        markReturned(loan2, LocalDate.of(2026, 11, 5));

        // Book Three は貸出なし

        List<BookLoanStats> stats = loanRepository.aggregateLoanStatsByBook();
        System.out.println("DEBUG stats = " + stats);
        assertEquals(3, stats.size());

        // ORDER BY total_loans DESC, b.id ASC の順になる
        assertEquals("Book One", stats.get(0).bookTitle());
        assertEquals(2L, stats.get(0).totalLoans());
        assertEquals(1L, stats.get(0).activeLoans());

        assertEquals("Book Two", stats.get(1).bookTitle());
        assertEquals(1L, stats.get(1).totalLoans());
        assertEquals(0L, stats.get(1).activeLoans());

        assertEquals("Book Three", stats.get(2).bookTitle());
        assertEquals(0L, stats.get(2).totalLoans());
        assertEquals(0L, stats.get(2).activeLoans());
    }

    private void markReturned(long loanId, LocalDate returnedOn) {
        String sql = "UPDATE loans SET returned_on = ? WHERE id = ?";
        try (var conn = DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
             var ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(returnedOn));
            ps.setLong(2, loanId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to mark loan returned: " + loanId, e);
        }
    }
}