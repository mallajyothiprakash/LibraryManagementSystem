package com.library.repository;

import com.library.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.time.LocalDate;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    Optional<Loan> findFirstByBook_IdAndReturnedAtIsNull(int bookId);
    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findByReturnedAtIsNull(Pageable pageable);
    @EntityGraph(attributePaths = {"book", "member"})
    Page<Loan> findAll(Pageable pageable);
    Page<Loan> findByMember_Id(Long memberId, Pageable pageable);
    long countByReturnedAtIsNull();
    long countByReturnedAtIsNullAndDueDateBefore(LocalDate date);
}
