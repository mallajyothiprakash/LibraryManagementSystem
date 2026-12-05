package com.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class BookRequestDTO {

    @NotBlank(message = "Title cannot be empty")
    @Size(max = 255, message = "Title must be 255 characters or fewer")
    private String title;

    @NotBlank(message = "Author cannot be empty")
    @Size(max = 255, message = "Author must be 255 characters or fewer")
    private String author;

    public BookRequestDTO() {
    }

    public BookRequestDTO(String title, String author) {
        this.title = title;
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
}
