package com.library.dto;

import java.time.LocalDate;

public class BookResponseDTO {
    private final int id;
    private final String title;
    private final String author;
    private final String status;
    private final String borrowerName;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;

    public BookResponseDTO(int id, String title, String author, String status,
                           String borrowerName, LocalDate issueDate,
                           LocalDate dueDate, LocalDate returnDate) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.status = status;
        this.borrowerName = borrowerName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getStatus() { return status; }
    public String getBorrowerName() { return borrowerName; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
}
