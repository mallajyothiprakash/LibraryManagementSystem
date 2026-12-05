package com.library.service;

import com.library.dto.BookRequestDTO;
import com.library.dto.BookResponseDTO;
import com.library.entity.Book;
import com.library.exception.BookConflictException;
import com.library.exception.BookNotFoundException;
import com.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository repository;

    @InjectMocks
    private BookService bookService;

    private Book book;

    @BeforeEach
    void setUp() {
        book = new Book("Clean Code", "Robert C. Martin");
        book.setId(1);
    }

    @Test
    void shouldReturnPagedBooksAsDtos() {
        var pageable = PageRequest.of(0, 5);
        when(repository.search(null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(book), pageable, 1));

        var result = bookService.getBooks(null, null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Clean Code", result.getContent().get(0).getTitle());
        verify(repository).search(null, null, pageable);
    }

    @Test
    void shouldGetBookById() {
        when(repository.findById(1)).thenReturn(Optional.of(book));

        BookResponseDTO result = bookService.getBookById(1);

        assertEquals("Clean Code", result.getTitle());
        assertEquals("Robert C. Martin", result.getAuthor());
    }

    @Test
    void shouldThrowWhenBookNotFound() {
        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.getBookById(99));
    }

    @Test
    void shouldAddBookWithAvailableStatus() {
        var request = new BookRequestDTO("  Clean Code ", " Robert C. Martin ");
        when(repository.existsByTitleAndAuthor("  Clean Code ", " Robert C. Martin "))
                .thenReturn(false);
        when(repository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookResponseDTO result = bookService.addBook(request);

        assertEquals("Clean Code", result.getTitle());
        assertEquals("Robert C. Martin", result.getAuthor());
        assertEquals("Available", result.getStatus());
    }

    @Test
    void shouldRejectDuplicateBook() {
        var request = new BookRequestDTO("Clean Code", "Robert C. Martin");
        when(repository.existsByTitleAndAuthor("Clean Code", "Robert C. Martin"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> bookService.addBook(request));
        verify(repository, never()).save(any(Book.class));
    }

    @Test
    void shouldUpdateMetadataWithoutChangingLoanState() {
        book.setStatus("Issued");
        book.setBorrowerName("Jyothi");
        book.setIssueDate(LocalDate.now().minusDays(2));
        book.setDueDate(LocalDate.now().plusDays(5));
        var request = new BookRequestDTO("Effective Java", "Joshua Bloch");
        when(repository.findById(1)).thenReturn(Optional.of(book));
        when(repository.save(book)).thenReturn(book);

        BookResponseDTO result = bookService.updateBook(1, request);

        assertEquals("Effective Java", result.getTitle());
        assertEquals("Issued", result.getStatus());
        assertEquals("Jyothi", result.getBorrowerName());
        assertEquals(book.getIssueDate(), result.getIssueDate());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingBook() {
        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class,
                () -> bookService.updateBook(99, new BookRequestDTO("A", "B")));
    }

    @Test
    void shouldDeleteExistingBook() {
        when(repository.findById(1)).thenReturn(Optional.of(book));
        bookService.deleteBook(1);
        verify(repository).delete(book);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingBook() {
        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(BookNotFoundException.class, () -> bookService.deleteBook(99));
    }

    @Test
    void shouldIssueAvailableBook() {
        when(repository.findById(1)).thenReturn(Optional.of(book));
        when(repository.save(book)).thenReturn(book);

        BookResponseDTO result = bookService.issueBook(1, " Jyothi ");

        assertEquals("Issued", result.getStatus());
        assertEquals("Jyothi", result.getBorrowerName());
        assertNotNull(result.getIssueDate());
        assertEquals(result.getIssueDate().plusDays(7), result.getDueDate());
        assertNull(result.getReturnDate());
    }

    @Test
    void shouldRejectIssuingUnavailableBook() {
        book.setStatus("Issued");
        when(repository.findById(1)).thenReturn(Optional.of(book));

        assertThrows(BookConflictException.class,
                () -> bookService.issueBook(1, "Jyothi"));
        verify(repository, never()).save(any(Book.class));
    }

    @Test
    void shouldReturnIssuedBook() {
        book.setStatus("Issued");
        book.setBorrowerName("Jyothi");
        when(repository.findById(1)).thenReturn(Optional.of(book));
        when(repository.save(book)).thenReturn(book);

        BookResponseDTO result = bookService.returnBook(1);

        assertEquals("Available", result.getStatus());
        assertNotNull(result.getReturnDate());
    }

    @Test
    void shouldRejectReturningAvailableBook() {
        when(repository.findById(1)).thenReturn(Optional.of(book));

        assertThrows(BookConflictException.class, () -> bookService.returnBook(1));
        verify(repository, never()).save(any(Book.class));
    }
}
