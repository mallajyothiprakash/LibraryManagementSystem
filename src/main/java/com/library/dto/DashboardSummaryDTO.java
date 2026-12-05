package com.library.dto;

public record DashboardSummaryDTO(long totalBooks, long availableBooks,
                                 long activeLoans, long overdueLoans,
                                 long activeMembers) {}
