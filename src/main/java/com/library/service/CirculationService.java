package com.library.service;

import com.library.dto.LoanRequestDTO;
import com.library.dto.LoanResponseDTO;
import com.library.entity.Book;
import com.library.entity.Loan;
import com.library.entity.Member;
import com.library.exception.BookConflictException;
import com.library.exception.BookNotFoundException;
import com.library.exception.MemberNotFoundException;
import com.library.exception.LoanNotFoundException;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class CirculationService {
    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;

    public CirculationService(BookRepository books, MemberRepository members, LoanRepository loans) {
        this.books = books;
        this.members = members;
        this.loans = loans;
    }

    @Transactional(readOnly = true)
    public Page<LoanResponseDTO> getLoans(boolean activeOnly, Pageable pageable) {
        Page<Loan> page = activeOnly ? loans.findByReturnedAtIsNull(pageable) : loans.findAll(pageable);
        return page.map(LoanResponseDTO::from);
    }

    @Transactional
    public LoanResponseDTO checkoutByBorrowerName(int bookId, String borrowerName) {
        Member member = members.findFirstByFullNameIgnoreCase(borrowerName.trim())
                .orElseGet(() -> members.save(new Member(borrowerName.trim(), null, null)));
        LoanRequestDTO request = new LoanRequestDTO();
        request.setBookId(bookId);
        request.setMemberId(member.getId());
        return checkout(request);
    }

    @Transactional
    public LoanResponseDTO returnCurrentLoan(int bookId) {
        Loan loan = loans.findFirstByBook_IdAndReturnedAtIsNull(bookId)
                .orElseThrow(() -> new BookConflictException("There is no active loan for this book."));
        return returnLoan(loan.getId());
    }

    @Transactional
    public LoanResponseDTO checkout(LoanRequestDTO request) {
        Book book = books.findByIdForUpdate(request.getBookId())
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + request.getBookId() + " not found"));
        Member member = members.findById(request.getMemberId())
                .orElseThrow(() -> new MemberNotFoundException("Member with ID " + request.getMemberId() + " not found"));
        if (!member.isActive()) throw new BookConflictException("This member account is inactive.");
        if (!"Available".equals(book.getStatus())) throw new BookConflictException("Only an available book can be checked out.");

        LocalDate issuedAt = LocalDate.now();
        Loan loan = loans.save(new Loan(book, member, issuedAt, issuedAt.plusDays(14)));
        book.setStatus("Issued");
        book.setBorrowerName(member.getFullName());
        book.setIssueDate(issuedAt);
        book.setDueDate(issuedAt.plusDays(14));
        book.setReturnDate(null);
        books.save(book);
        return LoanResponseDTO.from(loan);
    }

    @Transactional
    public LoanResponseDTO returnLoan(long loanId) {
        Loan loan = loans.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan with ID " + loanId + " not found"));
        Book book = books.findByIdForUpdate(loan.getBook().getId())
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + loan.getBook().getId() + " not found"));
        if (!loan.isActive() || !"Issued".equals(book.getStatus())) {
            throw new BookConflictException("This loan has already been returned.");
        }
        LocalDate returnedAt = LocalDate.now();
        loan.setReturnedAt(returnedAt);
        book.setStatus("Available");
        book.setReturnDate(returnedAt);
        book.setBorrowerName(null);
        return LoanResponseDTO.from(loan);
    }
}
