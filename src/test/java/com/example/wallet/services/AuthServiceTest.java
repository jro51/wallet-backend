package com.example.wallet.services;

import com.example.wallet.dto.AuthResponse;
import com.example.wallet.dto.LoginRequest;
import com.example.wallet.dto.RegistroRequest;
import com.example.wallet.entities.Usuario;
import com.example.wallet.repositories.UsuarioRepository;
import com.example.wallet.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private Usuario usuarioPrueba;

    @BeforeEach
    void setUp() {
        usuarioPrueba = Usuario.builder()
                .nombre("Julio")
                .email("julio@email.com")
                .password("encoded_password")
                .build();
    }

    @Nested
    @DisplayName("Pruebas de Registro")
    class RegistroTests {

        @Test
        @DisplayName("Registro exitoso de un nuevo usuario")
        void registrar_Exito() {
            RegistroRequest request = new RegistroRequest();
            request.setNombre("Julio");
            request.setEmail("julio@email.com");
            request.setPassword("123456");

            when(usuarioRepository.existsByEmail("julio@email.com")).thenReturn(false);
            when(passwordEncoder.encode("123456")).thenReturn("encoded_password");
            when(tokenProvider.generarToken("julio@email.com")).thenReturn("mocked_jwt_token");

            AuthResponse response = authService.registrar(request);

            assertNotNull(response);
            assertEquals("mocked_jwt_token", response.getToken());
            assertEquals("Julio", response.getNombre());
            assertEquals("julio@email.com", response.getEmail());

            verify(usuarioRepository, times(1)).save(any(Usuario.class));
        }

        @Test
        @DisplayName("Debe lanzar excepción si el email ya existe")
        void registrar_EmailExistente_LanzaExcepcion() {
            RegistroRequest request = new RegistroRequest();
            request.setEmail("julio@email.com");

            when(usuarioRepository.existsByEmail("julio@email.com")).thenReturn(true);

            RuntimeException exception = assertThrows(RuntimeException.class, () -> authService.registrar(request));

            assertEquals("El email ya está registrado", exception.getMessage());
            verify(usuarioRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Pruebas de Login")
    class LoginTests {

        @Test
        @DisplayName("Login exitoso con credenciales correctas")
        void login_Exito() {
            LoginRequest request = new LoginRequest();
            request.setEmail("julio@email.com");
            request.setPassword("123456");

            when(usuarioRepository.findByEmail("julio@email.com")).thenReturn(Optional.of(usuarioPrueba));
            when(passwordEncoder.matches("123456", "encoded_password")).thenReturn(true);
            when(tokenProvider.generarToken("julio@email.com")).thenReturn("mocked_jwt_token");

            AuthResponse response = authService.login(request);

            assertNotNull(response);
            assertEquals("mocked_jwt_token", response.getToken());
            assertEquals("Julio", response.getNombre());
        }

        @Test
        @DisplayName("Debe lanzar excepción si el usuario no existe")
        void login_UsuarioNoExiste_LanzaExcepcion() {
            LoginRequest request = new LoginRequest();
            request.setEmail("noexiste@email.com");

            when(usuarioRepository.findByEmail("noexiste@email.com")).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () -> authService.login(request));

            assertEquals("Credenciales inválidas", exception.getMessage());
        }

        @Test
        @DisplayName("Debe lanzar excepción si la contraseña es incorrecta")
        void login_PasswordIncorrecto_LanzaExcepcion() {
            LoginRequest request = new LoginRequest();
            request.setEmail("julio@email.com");
            request.setPassword("wrong_password");

            when(usuarioRepository.findByEmail("julio@email.com")).thenReturn(Optional.of(usuarioPrueba));
            when(passwordEncoder.matches("wrong_password", "encoded_password")).thenReturn(false);

            RuntimeException exception = assertThrows(RuntimeException.class, () -> authService.login(request));

            assertEquals("Credenciales inválidas", exception.getMessage());
        }
    }
}