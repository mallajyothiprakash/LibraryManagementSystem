package com.library.dto;

import jakarta.validation.constraints.NotNull;

public class LoanRequestDTO {
    @NotNull
    private Integer bookId;

    @NotNull
    private Long memberId;

    public LoanRequestDTO() {}
    public Integer getBookId() { return bookId; }
    public void setBookId(Integer bookId) { this.bookId = bookId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
}
