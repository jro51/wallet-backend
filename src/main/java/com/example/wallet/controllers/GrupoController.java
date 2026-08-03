package com.example.wallet.controllers;

import com.example.wallet.dto.AgregarMiembroRequest;
import com.example.wallet.dto.CrearGrupoRequest;
import com.example.wallet.dto.GrupoDTO;
import com.example.wallet.services.GrupoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grupos")
@CrossOrigin("*")
public class GrupoController {

    private final GrupoService grupoService;

    public GrupoController(GrupoService grupoService) {
        this.grupoService = grupoService;
    }

    @PostMapping
    public ResponseEntity<GrupoDTO> crearGrupo(@Valid @RequestBody CrearGrupoRequest request, Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(grupoService.crearGrupo(request, email));
    }

    @GetMapping
    public ResponseEntity<List<GrupoDTO>> listarMisGrupos(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(grupoService.obtenerMisGrupos(email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrupoDTO> obtenerGrupoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(grupoService.obtenerGrupoPorId(id));
    }

    @PostMapping("/{id}/miembros")
    public ResponseEntity<GrupoDTO> agregarMiembro(@PathVariable Long id, @Valid @RequestBody AgregarMiembroRequest request, Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(grupoService.agregarMiembro(id, request, email));
    }
}
