package com.kioscopay.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kioscopay.dto.ProductoRequest;
import com.kioscopay.dto.ProductoResponse;
import com.kioscopay.exception.RecursoNoEncontradoException;
import com.kioscopay.security.JwtService;
import com.kioscopay.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integración del controlador (capa web) con @MockitoBean, sucesor de @MockBean visto en clase.
 * Verifica códigos HTTP y el formato de error del GlobalExceptionHandler. Filtros de seguridad desactivados.
 */
@WebMvcTest(ProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductoControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private ProductoService productoService;
    @MockitoBean private JwtService jwtService;
    @MockitoBean private UserDetailsService userDetailsService;

    @Test
    void crearProductoValidoDevuelve201() throws Exception {
        ProductoRequest request = new ProductoRequest(1, "Plátano", new BigDecimal("1.00"), 40, 0);
        when(productoService.crear(any(ProductoRequest.class)))
                .thenReturn(new ProductoResponse(1L, 1, "Frutas", "Plátano", new BigDecimal("1.00"), 40, 0, true, true));

        mockMvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.esSaludable").value(true));
    }

    @Test
    void crearProductoConPrecioCeroDevuelve400ConDetalle() throws Exception {
        ProductoRequest request = new ProductoRequest(1, "Plátano", new BigDecimal("0.00"), 40, 0);

        mockMvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.estado").value(400))
                .andExpect(jsonPath("$.detalles.precio").value("El precio debe ser mayor a 0"));
        verifyNoInteractions(productoService);
    }

    @Test
    void obtenerProductoInexistenteDevuelve404() throws Exception {
        when(productoService.obtener(99L)).thenThrow(new RecursoNoEncontradoException("Producto no encontrado"));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Producto no encontrado"))
                .andExpect(jsonPath("$.ruta").value("/api/productos/99"));
    }
}
