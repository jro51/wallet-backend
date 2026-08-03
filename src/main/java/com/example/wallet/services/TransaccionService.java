package com.example.wallet.services;

import com.example.wallet.dto.CrearTransaccionRequest;
import com.example.wallet.dto.ResumenBalanceDTO;
import com.example.wallet.dto.TransaccionDTO;
import com.example.wallet.entities.Categoria;
import com.example.wallet.entities.Grupo;
import com.example.wallet.entities.Transaccion;
import com.example.wallet.entities.Usuario;
import com.example.wallet.repositories.CategoriaRepository;
import com.example.wallet.repositories.GrupoRepository;
import com.example.wallet.repositories.TransaccionRepository;
import com.example.wallet.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final GrupoRepository grupoRepository;

    public TransaccionService(TransaccionRepository transaccionRepository,
                              UsuarioRepository usuarioRepository,
                              CategoriaRepository categoriaRepository, GrupoRepository grupoRepository) {
        this.transaccionRepository = transaccionRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.grupoRepository = grupoRepository;
    }

    public TransaccionDTO crearTransaccion(CrearTransaccionRequest request, String emailUsuario) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        Grupo grupo = null;
        if (request.getGrupoId() != null) {
            grupo = grupoRepository.findById(request.getGrupoId())
                    .orElseThrow(() -> new RuntimeException("Grupo no encontrado"));
        }

        Transaccion transaccion = Transaccion.builder()
                .monto(request.getMonto())
                .tipo(request.getTipo())
                .descripcion(request.getDescripcion())
                .usuario(usuario)
                .categoria(categoria)
                .grupo(grupo)
                .build();

        Transaccion guardada = transaccionRepository.save(transaccion);
        return mapearADTO(guardada);
    }

    public List<TransaccionDTO> obtenerMisTransacciones(String emailUsuario) {
        return transaccionRepository.findByUsuarioEmailOrderByFechaDesc(emailUsuario)
                .stream()
                .map(this::mapearADTO)
                .collect(Collectors.toList());
    }

    public ResumenBalanceDTO obtenerBalanceGeneral(String emailUsuario) {
        Object[] resultado = transaccionRepository.obtenerResumenFinancieroPorEmail(emailUsuario);
        Object[] fila = (Object[]) resultado[0];

        BigDecimal totalIngresos = (BigDecimal) fila[0];
        BigDecimal totalGastos = (BigDecimal) fila[1];
        BigDecimal balanceTotal = totalIngresos.subtract(totalGastos);

        return ResumenBalanceDTO.builder()
                .totalIngresos(totalIngresos)
                .totalGastos(totalGastos)
                .balanceTotal(balanceTotal)
                .build();
    }

    public void eliminarTransaccion(Long id, String emailUsuario) {
        Transaccion transaccion = transaccionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        if (!transaccion.getUsuario().getEmail().equals(emailUsuario)) {
            throw new RuntimeException("No tienes permiso para eliminar esta transacción");
        }

        transaccionRepository.delete(transaccion);
    }

    public List<TransaccionDTO> obtenerTransaccionesPorGrupo(Long grupoId, String emailUsuario) {
        // Verificar que el usuario pertenezca al grupo antes de mostrar los gastos
        Grupo grupo = grupoRepository.findById(grupoId)
                .orElseThrow(() -> new RuntimeException("Grupo no encontrado"));

        boolean esMiembro = grupo.getUsuarios().stream()
                .anyMatch(u -> u.getEmail().equals(emailUsuario));

        if (!esMiembro) {
            throw new RuntimeException("No tienes acceso a los gastos de este grupo");
        }

        return transaccionRepository.findByGrupoIdOrderByFechaDesc(grupoId)
                .stream()
                .map(this::mapearADTO)
                .collect(Collectors.toList());
    }

    private TransaccionDTO mapearADTO(Transaccion transaccion) {
        return TransaccionDTO.builder()
                .id(transaccion.getId())
                .monto(transaccion.getMonto())
                .tipo(transaccion.getTipo())
                .descripcion(transaccion.getDescripcion())
                .fecha(transaccion.getFecha())
                .categoriaId(transaccion.getCategoria().getId())
                .categoriaNombre(transaccion.getCategoria().getNombre())
                .categoriaIcono(transaccion.getCategoria().getIcono())
                .grupoId(transaccion.getGrupo() != null ? transaccion.getGrupo().getId() : null) // <-- Mapeo de grupo
                .build();
    }
}
