package com.example.wallet.dto;

import com.example.wallet.enums.TipoTransaccion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CrearTransaccionRequest {

    @NotNull
    @Positive(message = "El monto debe ser un número positivo")
    private BigDecimal monto;

    @NotNull
    private TipoTransaccion tipo;

    private String descripcion;

    @NotNull(message = "Debe especificar una categoría")
    private Long categoriaId;

    private Long grupoId;
}
