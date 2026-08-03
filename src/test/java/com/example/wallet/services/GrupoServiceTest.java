package com.example.wallet.services;

import com.example.wallet.dto.CrearGrupoRequest;
import com.example.wallet.dto.GrupoDTO;
import com.example.wallet.entities.Grupo;
import com.example.wallet.entities.Usuario;
import com.example.wallet.repositories.GrupoRepository;
import com.example.wallet.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GrupoServiceTest {
    @Mock
    private GrupoRepository grupoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private GrupoService grupoService; // Inyecta automáticamente los mocks arriba declarados

    private Usuario usuarioCreador;

    @BeforeEach
    void setUp() {
        // Datos de prueba iniciales
        usuarioCreador = new Usuario();
        usuarioCreador.setId(1L);
        usuarioCreador.setNombre("Julio");
        usuarioCreador.setEmail("julio@email.com");
    }

    @Test
    @DisplayName("Debe crear un grupo exitosamente cuando el creador existe")
    void crearGrupo_Exito() {
        // 1. ARRANGE (Preparar el escenario)
        CrearGrupoRequest request = new CrearGrupoRequest();
        request.setNombre("Viaje a Cusco");
        request.setDescripcion("Gastos del viaje");
        request.setMiembrosEmails(List.of());

        // Simulamos que el repositorio encuentra al usuario
        when(usuarioRepository.findByEmail("julio@email.com"))
                .thenReturn(Optional.of(usuarioCreador));

        // Simulamos el guardado del grupo devolviendo el mismo objeto asignándole ID
        when(grupoRepository.save(any(Grupo.class))).thenAnswer(invocation -> {
            Grupo g = invocation.getArgument(0);
            g.setId(10L);
            return g;
        });

        // 2. ACT (Ejecutar el método a probar)
        GrupoDTO resultado = grupoService.crearGrupo(request, "julio@email.com");

        // 3. ASSERT (Verificar los resultados)
        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Viaje a Cusco", resultado.getNombre());
        assertEquals(1, resultado.getMiembros().size());

        // Verificar que los repositorios fueron llamados exactamente 1 vez
        verify(usuarioRepository, times(1)).findByEmail("julio@email.com");
        verify(grupoRepository, times(1)).save(any(Grupo.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si el usuario creador no existe")
    void crearGrupo_UsuarioNoEncontrado_LanzaExcepcion() {
        // 1. ARRANGE
        CrearGrupoRequest request = new CrearGrupoRequest();
        request.setNombre("Grupo Fallido");

        when(usuarioRepository.findByEmail("inexistente@email.com"))
                .thenReturn(Optional.empty());

        // 2 & 3. ACT & ASSERT
        RuntimeException excepcion = assertThrows(RuntimeException.class, () -> {
            grupoService.crearGrupo(request, "inexistente@email.com");
        });

        assertEquals("Usuario no encontrado", excepcion.getMessage());

        // Nos aseguramos que NUNCA intentó guardar en la BD
        verify(grupoRepository, never()).save(any());
    }
}