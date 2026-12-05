package com.library.controller;

import com.library.dto.DashboardSummaryDTO;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final BookRepository books;
    private final LoanRepository loans;
    private final MemberRepository members;
    public DashboardController(BookRepository books, LoanRepository loans, MemberRepository members) {
        this.books = books; this.loans = loans; this.members = members;
    }

    @GetMapping("/summary")
    public DashboardSummaryDTO summary() {
        return new DashboardSummaryDTO(books.count(), books.countByStatus("Available"),
                loans.countByReturnedAtIsNull(), loans.countByReturnedAtIsNullAndDueDateBefore(LocalDate.now()),
                members.countByActiveTrue());
    }
}
