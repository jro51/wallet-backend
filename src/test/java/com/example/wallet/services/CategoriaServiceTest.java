package com.example.wallet.services;

import com.example.wallet.entities.Categoria;
import com.example.wallet.repositories.CategoriaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {
    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    @DisplayName("Debe listar todas las categorías correctamente")
    void obtenerTodas_Exito() {
        Categoria c1 = new Categoria();
        c1.setId(1L);
        c1.setNombre("Comida");

        Categoria c2 = new Categoria();
        c2.setId(2L);
        c2.setNombre("Transporte");

        when(categoriaRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Categoria> resultado = categoriaService.obtenerTodas();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(categoriaRepository, times(1)).findAll();
    }
}