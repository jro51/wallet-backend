package com.example.wallet.services;

import com.example.wallet.dto.AgregarMiembroRequest;
import com.example.wallet.dto.CrearGrupoRequest;
import com.example.wallet.dto.GrupoDTO;
import com.example.wallet.dto.UsuarioDTO;
import com.example.wallet.entities.Grupo;
import com.example.wallet.entities.Usuario;
import com.example.wallet.repositories.GrupoRepository;
import com.example.wallet.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final UsuarioRepository usuarioRepository;

    public GrupoService(GrupoRepository grupoRepository, UsuarioRepository usuarioRepository) {
        this.grupoRepository = grupoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public GrupoDTO obtenerGrupoPorId(Long id) {
        Grupo grupo = grupoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grupo no encontrado"));
        return mapearADTO(grupo);
    }

    @Transactional
    public GrupoDTO crearGrupo(CrearGrupoRequest request, String emailCreador) {
        Usuario creador = usuarioRepository.findByEmail(emailCreador)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Usuario> usuariosDelGrupo = new ArrayList<>();
        usuariosDelGrupo.add(creador); // 1. Agregar al creador

        // 2. Agregar a los demás miembros (Karla, etc.) enviados desde Flutter
        if (request.getMiembrosEmails() != null && !request.getMiembrosEmails().isEmpty()) {
            for (String email : request.getMiembrosEmails()) {
                usuarioRepository.findByEmail(email).ifPresent(miembro -> {
                    if (!miembro.getId().equals(creador.getId())) {
                        usuariosDelGrupo.add(miembro);
                    }
                });
            }
        }

        Grupo grupo = Grupo.builder()
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .usuarios(usuariosDelGrupo) // Asignamos la lista con todos
                .build();

        Grupo guardado = grupoRepository.save(grupo);

        return mapearADTO(guardado);
    }

    public List<GrupoDTO> obtenerMisGrupos(String emailUsuario) {
        return grupoRepository.findByUsuarioEmail(emailUsuario)
                .stream()
                .map(this::mapearADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public GrupoDTO agregarMiembro(Long grupoId, AgregarMiembroRequest request, String emailSolicitante) {
        Grupo grupo = grupoRepository.findById(grupoId)
                .orElseThrow(() -> new RuntimeException("Grupo no encontrado"));

        // Validar que el usuario que intenta invitar pertenezca al grupo
        boolean esMiembro = grupo.getUsuarios().stream()
                .anyMatch(u -> u.getEmail().equals(emailSolicitante));

        if (!esMiembro) {
            throw new RuntimeException("No tienes permiso para agregar miembros a este grupo");
        }

        Usuario nuevoMiembro = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("El usuario a agregar no está registrado en la app"));

        if (grupo.getUsuarios().contains(nuevoMiembro)) {
            throw new RuntimeException("El usuario ya es miembro del grupo");
        }

        grupo.getUsuarios().add(nuevoMiembro);
        Grupo actualizado = grupoRepository.save(grupo);

        return mapearADTO(actualizado);
    }

    private GrupoDTO mapearADTO(Grupo grupo) {
        List<UsuarioDTO> miembros = grupo.getUsuarios().stream()
                .map(u -> UsuarioDTO.builder()
                        .id(u.getId())
                        .nombre(u.getNombre())
                        .email(u.getEmail())
                        .build())
                .collect(Collectors.toList());

        return GrupoDTO.builder()
                .id(grupo.getId())
                .nombre(grupo.getNombre())
                .descripcion(grupo.getDescripcion())
                .fechaCreacion(grupo.getFechaCreacion())
                .miembros(miembros)
                .build();
    }
}
