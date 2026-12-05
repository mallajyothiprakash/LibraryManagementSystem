package com.library.dto;

import com.library.entity.Loan;

import java.time.LocalDate;

public record LoanResponseDTO(Long id, int bookId, String bookTitle,
                              Long memberId, String memberName,
                              LocalDate issuedAt, LocalDate dueDate,
                              LocalDate returnedAt, boolean overdue) {
    public static LoanResponseDTO from(Loan loan) {
        boolean overdue = loan.isActive() && loan.getDueDate().isBefore(LocalDate.now());
        return new LoanResponseDTO(loan.getId(), loan.getBook().getId(), loan.getBook().getTitle(),
                loan.getMember().getId(), loan.getMember().getFullName(), loan.getIssuedAt(),
                loan.getDueDate(), loan.getReturnedAt(), overdue);
    }
}
