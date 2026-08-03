package com.example.wallet.controllers;

import com.example.wallet.dto.CrearTransaccionRequest;
import com.example.wallet.dto.ResumenBalanceDTO;
import com.example.wallet.dto.TransaccionDTO;
import com.example.wallet.services.TransaccionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transacciones")
@CrossOrigin("*")
public class TransaccionController {

    private final TransaccionService transaccionService;

    public TransaccionController(TransaccionService transaccionService) {
        this.transaccionService = transaccionService;
    }

    @PostMapping
    public ResponseEntity<TransaccionDTO> crear(@Valid @RequestBody CrearTransaccionRequest request, Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(transaccionService.crearTransaccion(request, email));
    }

    @GetMapping("/grupo/{grupoId}")
    public ResponseEntity<List<TransaccionDTO>> listarPorGrupo(@PathVariable Long grupoId, Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(transaccionService.obtenerTransaccionesPorGrupo(grupoId, email));
    }

    @GetMapping
    public ResponseEntity<List<TransaccionDTO>> listarMisTransacciones(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(transaccionService.obtenerMisTransacciones(email));
    }

    @GetMapping("/balance")
    public ResponseEntity<ResumenBalanceDTO> obtenerBalance(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(transaccionService.obtenerBalanceGeneral(email));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        transaccionService.eliminarTransaccion(id, email);
        return ResponseEntity.noContent().build();
    }
}
