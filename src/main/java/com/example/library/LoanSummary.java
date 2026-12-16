package com.example.library;

import java.time.LocalDate;
import java.util.Optional;

/** JOIN結果：貸出履歴と蔵書情報の結合行 */
public record LoanSummary(
        long loanId,
        long bookId,
        String bookTitle,
        String borrowerName,
        LocalDate loanedOn,
        Optional<LocalDate> returnedOn
) {
    public boolean isReturned() {
        return returnedOn.isPresent();
    }
}