package com.library.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MemberRequestDTO {
    @NotBlank
    @Size(max = 120)
    private String fullName;

    @Email
    @Size(max = 254)
    private String email;

    @Size(max = 30)
    private String phone;

    public MemberRequestDTO() {}
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
