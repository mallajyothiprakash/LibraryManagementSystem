package com.library.controller;

import com.library.dto.BookRequestDTO;
import com.library.dto.BookResponseDTO;
import com.library.service.BookService;
import com.library.service.CirculationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;
    private final CirculationService circulationService;

    public BookController(BookService service, CirculationService circulationService) {
        this.service = service;
        this.circulationService = circulationService;
    }

    @GetMapping
    public Page<BookResponseDTO> getAllBooks(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {
        return service.getBooks(search, status, pageable);
    }

    @GetMapping("/{id}")
    public BookResponseDTO getBookById(@PathVariable int id) {
        return service.getBookById(id);
    }

    @PostMapping
    public BookResponseDTO addBook(@Valid @RequestBody BookRequestDTO book) {
        return service.addBook(book);
    }

    @PutMapping("/{id}")
    public BookResponseDTO updateBook(
            @PathVariable int id,
            @Valid @RequestBody BookRequestDTO book) {

        return service.updateBook(id, book);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable int id) {
        service.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/issue/{id}")
    public BookResponseDTO issueBook(
            @PathVariable int id,
            @RequestParam @NotBlank @Size(max = 255) String borrowerName) {

        circulationService.checkoutByBorrowerName(id, borrowerName);
        return service.getBookById(id);
    }

    @PutMapping("/return/{id}")
    public BookResponseDTO returnBook(@PathVariable int id) {
        circulationService.returnCurrentLoan(id);
        return service.getBookById(id);
    }
}
