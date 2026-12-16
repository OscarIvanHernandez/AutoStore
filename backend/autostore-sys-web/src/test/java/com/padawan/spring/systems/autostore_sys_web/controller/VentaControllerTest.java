package com.padawan.spring.systems.autostore_sys_web.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    private Venta crearVenta() {
        Venta venta = new Venta();
        venta.setId(1L);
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

    private VentaRequestDTO crearRequestVenta() {
        ProductoVentaDTO producto = new ProductoVentaDTO();
        producto.setId(1L);
        producto.setCantidad(2);
        producto.setPrecioTipo("MOSTRADOR");

        VentaRequestDTO request = new VentaRequestDTO();
        request.setProductos(List.of(producto));
        request.setDescuento(BigDecimal.ZERO);
        request.setTipoVenta("CONTADO");
        request.setEfectivoRecibido(new BigDecimal("250.00"));
        return request;
    };

    // ==========================
    // Crear 
    // ==========================
    @Test 
    @DisplayName ("Debe regresar un estado 201 ante la creacion de una venta correctamente")
    void crear_Venta() {
        
        VentaRequestDTO request = crearRequestVenta();
        Venta venta = crearVenta();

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
    /*@Test 
    @DisplayName ("Debe retornar una lista de todos los productos existentes")
    void obtenerTodos_Productos() {
        ProductoCategoria categoria = new ProductoCategoria();
        categoria.setNombre("Filtros");
        ProductoMarca marca = new ProductoMarca();
        marca.setNombre("Gonher");
        ProductoCategoria categoria2 = new ProductoCategoria();
        categoria2.setNombre("Transmición");
        ProductoMarca marca2 = new ProductoMarca();
        marca2.setNombre("Motorcraft");

        Producto prod1 = crearProducto(1L, categoria, marca, "GP-01");
        Producto prod2 = crearProducto(2L, categoria, marca, "GP-11");
        Producto prod3 = crearProducto(3L, categoria2, marca2, "Automatica");
        prod3.setActivo(false);

        List<Producto> productos = Arrays.asList(prod1, prod2, prod3);

        when(productoService.listarTodos()).thenReturn(productos);

        List<Producto> respuesta = productoController.getAll();

        assertNotNull(respuesta);
        assertEquals(3, respuesta.size());
        assertEquals("GP-01", respuesta.get(0).getNombre());
        assertEquals("GP-11", respuesta.get(1).getNombre());
        assertEquals("Automatica", respuesta.get(2).getNombre());

        verify(productoService).listarTodos();
    };*/
    @Test 
    @DisplayName ("Debe regresar una lista de todas las ventas existentes no canceladas")
    void listar_VentasRealizadasOk(){
        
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

        VentaRequestDTO request = crearRequestVenta();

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
