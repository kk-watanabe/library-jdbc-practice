package com.example.library;

/** 集約結果：本ごとの貸出回数と現在の貸出中数 */
public record BookLoanStats(
        long bookId,
        String bookTitle,
        long totalLoans,
        long activeLoans
) {}