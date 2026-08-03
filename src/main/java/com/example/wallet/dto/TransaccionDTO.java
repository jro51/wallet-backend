package com.example.wallet.dto;

import com.example.wallet.enums.TipoTransaccion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransaccionDTO {
    private Long id;
    private BigDecimal monto;
    private TipoTransaccion tipo;
    private String descripcion;
    private LocalDateTime fecha;
    private Long categoriaId;
    private String categoriaNombre;
    private String categoriaIcono;
    private Long grupoId;
}
