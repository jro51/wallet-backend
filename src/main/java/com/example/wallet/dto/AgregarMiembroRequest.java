package com.example.wallet.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AgregarMiembroRequest {
    @NotBlank
    @Email(message = "Debe proporcionar un email válido")
    private String email;
}
