package com.example.wallet.services;

import com.example.wallet.dto.CrearTransaccionRequest;
import com.example.wallet.dto.ResumenBalanceDTO;
import com.example.wallet.dto.TransaccionDTO;
import com.example.wallet.entities.Categoria;
import com.example.wallet.entities.Grupo;
import com.example.wallet.entities.Transaccion;
import com.example.wallet.entities.Usuario;
import com.example.wallet.enums.TipoTransaccion;
import com.example.wallet.repositories.CategoriaRepository;
import com.example.wallet.repositories.GrupoRepository;
import com.example.wallet.repositories.TransaccionRepository;
import com.example.wallet.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransaccionServiceTest {
    @Mock private TransaccionRepository transaccionRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private GrupoRepository grupoRepository;

    @InjectMocks
    private TransaccionService transaccionService;

    private Usuario usuario;
    private Categoria categoria;
    private Grupo grupo;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder().id(1L).email("julio@email.com").nombre("Julio").build();
        categoria = Categoria.builder().id(2L).nombre("Alimentación").icono("food_icon").build();
        grupo = Grupo.builder().id(3L).nombre("Viaje").usuarios(List.of(usuario)).build();
    }

    @Test
    @DisplayName("Crear transacción exitosamente asignando un grupo")
    void crearTransaccion_ConGrupo_Exito() {
        CrearTransaccionRequest request = new CrearTransaccionRequest();
        request.setMonto(BigDecimal.valueOf(50.0));
        request.setTipo(TipoTransaccion.GASTO);
        request.setDescripcion("Almuerzo");
        request.setCategoriaId(2L);
        request.setGrupoId(3L);

        when(usuarioRepository.findByEmail("julio@email.com")).thenReturn(Optional.of(usuario));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(categoria));
        when(grupoRepository.findById(3L)).thenReturn(Optional.of(grupo));

        when(transaccionRepository.save(any(Transaccion.class))).thenAnswer(i -> {
            Transaccion t = i.getArgument(0);
            t.setId(10L);
            return t;
        });

        TransaccionDTO result = transaccionService.crearTransaccion(request, "julio@email.com");

        assertNotNull(result);
        assertEquals(BigDecimal.valueOf(50.0), result.getMonto());
        assertEquals(3L, result.getGrupoId());
        verify(transaccionRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Obtener resumen de balance calcula la resta correctamente")
    void obtenerBalanceGeneral_Exito() {
        Object[] filaResumen = new Object[]{ new BigDecimal("1000.00"), new BigDecimal("300.00") };
        Object[] respuestaQuery = new Object[]{ filaResumen };

        when(transaccionRepository.obtenerResumenFinancieroPorEmail("julio@email.com")).thenReturn(respuestaQuery);

        ResumenBalanceDTO balance = transaccionService.obtenerBalanceGeneral("julio@email.com");

        assertNotNull(balance);
        assertEquals(new BigDecimal("1000.00"), balance.getTotalIngresos());
        assertEquals(new BigDecimal("300.00"), balance.getTotalGastos());
        assertEquals(new BigDecimal("700.00"), balance.getBalanceTotal());
    }

    @Test
    @DisplayName("Eliminar transacción lanza excepción si el usuario no es el propietario")
    void eliminarTransaccion_UsuarioDiferente_LanzaExcepcion() {
        Usuario otroUsuario = Usuario.builder().id(99L).email("otro@email.com").build();
        Transaccion t = Transaccion.builder().id(100L).usuario(otroUsuario).build();

        when(transaccionRepository.findById(100L)).thenReturn(Optional.of(t));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                transaccionService.eliminarTransaccion(100L, "julio@email.com")
        );

        assertEquals("No tienes permiso para eliminar esta transacción", exception.getMessage());
        verify(transaccionRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Obtener transacciones por grupo lanza excepción si el usuario no pertenece al grupo")
    void obtenerTransaccionesPorGrupo_NoMiembro_LanzaExcepcion() {
        Usuario ajeno = Usuario.builder().id(5L).email("ajeno@email.com").build();
        Grupo grupoSinJulio = Grupo.builder().id(3L).usuarios(List.of(ajeno)).build();

        when(grupoRepository.findById(3L)).thenReturn(Optional.of(grupoSinJulio));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                transaccionService.obtenerTransaccionesPorGrupo(3L, "julio@email.com")
        );

        assertEquals("No tienes acceso a los gastos de este grupo", exception.getMessage());
    }
}