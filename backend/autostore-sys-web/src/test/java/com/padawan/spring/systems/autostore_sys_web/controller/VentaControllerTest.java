package com.padawan.spring.systems.autostore_sys_web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.padawan.spring.systems.autostore_sys_web.model.EstadoPago;
import com.padawan.spring.systems.autostore_sys_web.model.EstadoVenta;
import com.padawan.spring.systems.autostore_sys_web.model.Producto;
import com.padawan.spring.systems.autostore_sys_web.model.ProductoCategoria;
import com.padawan.spring.systems.autostore_sys_web.model.ProductoMarca;
import com.padawan.spring.systems.autostore_sys_web.model.ProductoVentaDTO;
import com.padawan.spring.systems.autostore_sys_web.model.TipoMovimiento;
import com.padawan.spring.systems.autostore_sys_web.model.TipoVenta;
import com.padawan.spring.systems.autostore_sys_web.model.Venta;
import com.padawan.spring.systems.autostore_sys_web.model.VentaRequestDTO;
import com.padawan.spring.systems.autostore_sys_web.service.VentaService;

@ExtendWith (MockitoExtension.class)
public class VentaControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock 
    private VentaService ventaService;

    private VentaController ventaController;

    @BeforeEach 
    void setUp() {
        ventaController = new VentaController(ventaService);
        mockMvc = MockMvcBuilders.standaloneSetup(ventaController).build();
        objectMapper = new ObjectMapper();
    };

    private Venta crearVenta(Long id) {
        Venta venta = new Venta();
        venta.setId(id);
        venta.setFechaVenta(LocalDateTime.now());
        venta.setSubtotal(new BigDecimal("200.00"));
        venta.setDescuento(BigDecimal.ZERO);
        venta.setTotal(new BigDecimal("200.00"));
        venta.setEfectivoRecibido(new BigDecimal("250.00"));
        venta.setCambio(new BigDecimal("50.00"));
        venta.setTipoVenta(TipoVenta.CONTADO);
        venta.setEstado(EstadoVenta.COMPLETADA);
        venta.setEstadoPago(EstadoPago.PAGADO);
        venta.setSaldoPendiente(BigDecimal.ZERO);
        return venta;
    };

    private VentaRequestDTO crearRequestVentaContado(Long id) {
        return crearRequestVentaContado(id, new BigDecimal("250.00"));
    };

    private VentaRequestDTO crearRequestVentaContado(Long id, BigDecimal efectivoRecibido) {
        ProductoVentaDTO producto = new ProductoVentaDTO();
        producto.setId(id);
        producto.setCantidad(2);
        producto.setPrecioTipo("MOSTRADOR");

        VentaRequestDTO request = new VentaRequestDTO();
        request.setProductos(List.of(producto));
        request.setDescuento(BigDecimal.ZERO);
        request.setTipoVenta("CONTADO");
        request.setEfectivoRecibido(efectivoRecibido);
        return request;
    };

    private VentaRequestDTO crearRequestVentaCredito(Long id) {
        return crearRequestVentaCredito(id, 1L, BigDecimal.ZERO);
    };

    private VentaRequestDTO crearRequestVentaCredito(
            Long id,
            Long clienteId,
            BigDecimal efectivoRecibido
        ) {
        ProductoVentaDTO producto = new ProductoVentaDTO();
        producto.setId(id);
        producto.setCantidad(2);
        producto.setPrecioTipo("MOSTRADOR");

        VentaRequestDTO request = new VentaRequestDTO();
        request.setProductos(List.of(producto));
        request.setDescuento(BigDecimal.ZERO);
        request.setTipoVenta("CREDITO");
        request.setEfectivoRecibido(new BigDecimal("250.00"));
        return request;
    };

    // ==========================
    // Crear 
    // ==========================
    @Test 
    @DisplayName ("Debe regresar un estado 201 ante la creacion de una venta correctamente")
    void crear_Venta() {
        
        VentaRequestDTO request = crearRequestVentaContado(1L);
        Venta venta = crearVenta(1L);

        when(ventaService.crearVenta(any(VentaRequestDTO.class)))
        .thenReturn(venta);

        ResponseEntity<Venta> respuesta = ventaController.crearVenta(request);

        //Verificar que el body no sea nulo y tenga los datos correctos
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(respuesta.getBody().getId()).isEqualTo(1L);
        assertThat(respuesta.getBody().getEfectivoRecibido()).isEqualTo(venta.getEfectivoRecibido());
    };

    // ==========================
    // Listar 
    // ==========================
    @Test
    @DisplayName("GET /api/ventas - Debe regresar una lista de todas las ventas al contando existentes y HTTP 200")
    void listar_VentasContadoRealizadasOk() throws Exception {
        List<Venta> ventas = Arrays.asList(crearVenta(1L), crearVenta(2L), crearVenta(3L));

        when(ventaService.obtenerTodas()).thenReturn(ventas);

        mockMvc.perform(get("/api/ventas")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].id").value(1));
    };

    @Test
    @DisplayName("GET /api/ventas/search?tipoVenta=CREDITO - Debe listar ventas a crédito")
    void listar_VentasCreditoRealizadasOk() throws Exception {
        List<Venta> ventas = Arrays.asList(crearVenta(1L), crearVenta(2L));
        ventas.forEach(venta -> venta.setTipoVenta(TipoVenta.CREDITO));
    
        when(ventaService.buscarConEspecificacion(any())).thenReturn(ventas);
    
        mockMvc.perform(get("/api/ventas/search")
                .param("tipoVenta", "CREDITO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].tipoVenta").value("CREDITO"))
                .andExpect(jsonPath("$[1].tipoVenta").value("CREDITO"));
    
        verify(ventaService).buscarConEspecificacion(any());
    };

    @Test
    @DisplayName("GET /api/ventas/search?tipoVenta=CREDITO - Debe listar ventas a crédito y ventas con pago parcial")
    void listar_VentasCreditoRealizadasOk_ConParcial() throws Exception {
        List<Venta> ventas = Arrays.asList(crearVenta(1L), crearVenta(2L));
        ventas.forEach(venta -> venta.setTipoVenta(TipoVenta.CREDITO));
        ventas.get(0).setEfectivoRecibido(new BigDecimal(100));
        ventas.get(0).setEstadoPago(EstadoPago.PARCIAL);;
    
        when(ventaService.buscarConEspecificacion(any())).thenReturn(ventas);
    
        mockMvc.perform(get("/api/ventas/search")
                .param("tipoVenta", "CREDITO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].tipoVenta").value("CREDITO"))
                .andExpect(jsonPath("$[0].estadoPago").value("PARCIAL"))
                .andExpect(jsonPath("$[1].tipoVenta").value("CREDITO"));
    
        verify(ventaService).buscarConEspecificacion(any());
    };

    @Test
    @DisplayName("GET /api/ventas/search?estadoVenta=CANCELADA - Debe listar ventas canceladas")
    void listar_VentasCanceladas() throws Exception {
        List<Venta> ventas = Arrays.asList(crearVenta(1L), crearVenta(2L));
        ventas.forEach(venta -> venta.setEstado(EstadoVenta.CANCELADA));
    
        when(ventaService.buscarConEspecificacion(any())).thenReturn(ventas);
    
        mockMvc.perform(get("/api/ventas/search")
                .param("estadoVenta", "CANCELADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].estado").value("CANCELADA"))
                .andExpect(jsonPath("$[1].estado").value("CANCELADA"));
    
        verify(ventaService).buscarConEspecificacion(any());
    };

    @Test
    @DisplayName("GET /api/ventas/search?estadoVenta=DEVOLUCION_PARCIAL - Debe listar ventas con DEVOLUCION_PARCIAL")
    void listar_VentasDevueltas_Parcial() throws Exception {
        List<Venta> ventas = Arrays.asList(crearVenta(1L), crearVenta(2L));
        ventas.forEach(venta -> venta.setEstado(EstadoVenta.DEVOLUCION_PARCIAL));
    
        when(ventaService.buscarConEspecificacion(any())).thenReturn(ventas);
    
        mockMvc.perform(get("/api/ventas/search")
                .param("estadoVenta", "DEVOLUCION_PARCIAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].estado").value("DEVOLUCION_PARCIAL"))
                .andExpect(jsonPath("$[1].estado").value("DEVOLUCION_PARCIAL"));
    
        verify(ventaService).buscarConEspecificacion(any());
    };
    

    @Test
    @DisplayName("GET /api/ventas/search?estadoVenta=DEVOLUCION_TOTAL - Debe listar ventas con DEVOLUCION_TOTAL")
    void listar_VentasDevueltas_Total() throws Exception {
        List<Venta> ventas = Arrays.asList(crearVenta(1L), crearVenta(2L));
        ventas.forEach(venta -> venta.setEstado(EstadoVenta.DEVOLUCION_TOTAL));
    
        when(ventaService.buscarConEspecificacion(any())).thenReturn(ventas);
    
        mockMvc.perform(get("/api/ventas/search")
                .param("estadoVenta", "DEVOLUCION_TOTAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].estado").value("DEVOLUCION_TOTAL"))
                .andExpect(jsonPath("$[1].estado").value("DEVOLUCION_TOTAL"));
    
        verify(ventaService).buscarConEspecificacion(any());
    };
    
    @Test
    @DisplayName("GET /api/ventas - Debe regresar una lista de todas las ventas existentes con diferentes estados HTTP 200")
    void listar_VentasRealizadasConDiferentesEstados() throws Exception {
        List<Venta> ventas = Arrays.asList(crearVenta(1L), crearVenta(2L), crearVenta(3L), crearVenta(4L));
        ventas.get(1).setEstado(EstadoVenta.CANCELADA);
        ventas.get(2).setEstado(EstadoVenta.DEVOLUCION_PARCIAL);
        ventas.get(3).setEstado(EstadoVenta.DEVOLUCION_TOTAL);

        when(ventaService.obtenerTodas()).thenReturn(ventas);

        mockMvc.perform(get("/api/ventas")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].estado").value("COMPLETADA"))
                .andExpect(jsonPath("$[1].estado").value("CANCELADA"))
                .andExpect(jsonPath("$[2].estado").value("DEVOLUCION_PARCIAL"))
                .andExpect(jsonPath("$[3].estado").value("DEVOLUCION_TOTAL"));
    };
    
    @Test
    @DisplayName ("Debe verificar que el endpoint realmente a POST /ventas y el JSON correcto")
    void crearVenta_DebeRetornar201() throws Exception {

        Venta venta = new Venta();
        venta.setId(1L);

        when(ventaService.crearVenta(any(VentaRequestDTO.class)))
                .thenReturn(venta);

        mockMvc.perform(post("/api/ventas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "tipoVenta":"CONTADO",
                        "productos":[]
                    }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    };
    // ==========================
    // Regla de negocio 
    // ==========================
    @Test
    @DisplayName ("Debe verificar que el servicio lanza IllegalStateException")
    void manejarReglaDeNegocio() throws Exception {

        VentaRequestDTO request = crearRequestVentaContado(1L);

        String json = objectMapper.writeValueAsString(request);

        when(ventaService.crearVenta(any()))
                .thenThrow(new IllegalStateException("Stock insuficiente"));
        
        mockMvc.perform(post("/api/ventas")
        .contentType(MediaType.APPLICATION_JSON)
        .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.mensaje")
            .value("Stock insuficiente"));
    };
};
