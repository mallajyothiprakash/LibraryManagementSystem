package com.library.service;

import com.library.dto.BookRequestDTO;
import com.library.dto.BookResponseDTO;
import com.library.entity.Book;
import com.library.exception.BookConflictException;
import com.library.exception.BookNotFoundException;
import com.library.repository.BookRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public Page<BookResponseDTO> getBooks(String search, String status, Pageable pageable) {
        String normalizedSearch = search == null || search.isBlank() ? null : search.trim();
        String normalizedStatus = status == null || status.isBlank() ? null : status.trim();
        return repository.search(normalizedSearch, normalizedStatus, pageable)
                .map(this::toResponse);
    }

    public BookResponseDTO getBookById(int id) {
        return toResponse(findBook(id));
    }

    public BookResponseDTO addBook(BookRequestDTO request) {
        if (repository.existsByTitleAndAuthor(request.getTitle(), request.getAuthor())) {
            throw new IllegalArgumentException("Book with the same title and author already exists");
        }

        Book book = new Book(request.getTitle().trim(), request.getAuthor().trim());
        return toResponse(repository.save(book));
    }

    public BookResponseDTO updateBook(int id, BookRequestDTO request) {
        Book existingBook = findBook(id);
        existingBook.setTitle(request.getTitle().trim());
        existingBook.setAuthor(request.getAuthor().trim());
        return toResponse(repository.save(existingBook));
    }

    public void deleteBook(int id) {
        repository.delete(findBook(id));
    }

    @Transactional
    public BookResponseDTO issueBook(int id, String borrowerName) {
        Book book = findBook(id);
        if (!"Available".equals(book.getStatus())) {
            throw new BookConflictException("Only an available book can be issued.");
        }

        LocalDate issueDate = LocalDate.now();
        book.setStatus("Issued");
        book.setBorrowerName(borrowerName.trim());
        book.setIssueDate(issueDate);
        book.setDueDate(issueDate.plusDays(7));
        book.setReturnDate(null);
        return toResponse(repository.save(book));
    }

    @Transactional
    public BookResponseDTO returnBook(int id) {
        Book book = findBook(id);
        if (!"Issued".equals(book.getStatus())) {
            throw new BookConflictException("Only an issued book can be returned.");
        }

        book.setStatus("Available");
        book.setReturnDate(LocalDate.now());
        return toResponse(repository.save(book));
    }

    private Book findBook(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book with ID " + id + " not found"));
    }

    private BookResponseDTO toResponse(Book book) {
        return new BookResponseDTO(book.getId(), book.getTitle(), book.getAuthor(),
                book.getStatus(), book.getBorrowerName(), book.getIssueDate(),
                book.getDueDate(), book.getReturnDate());
    }
}
