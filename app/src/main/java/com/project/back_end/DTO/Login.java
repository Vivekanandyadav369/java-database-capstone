package com.project.back_end.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class Login {

  @NotBlank(message = "Email is required")
  @Email(message = "Enter a valid email address")
  private String email;

  @NotBlank(message = "Password is required")
  private String password;

  public Login() {
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}