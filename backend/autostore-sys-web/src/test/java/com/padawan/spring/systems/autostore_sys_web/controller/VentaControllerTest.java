package com.padawan.spring.systems.autostore_sys_web.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.padawan.spring.systems.autostore_sys_web.model.EstadoPago;
import com.padawan.spring.systems.autostore_sys_web.model.EstadoVenta;
import com.padawan.spring.systems.autostore_sys_web.model.ProductoVentaDTO;
import com.padawan.spring.systems.autostore_sys_web.model.TipoVenta;
import com.padawan.spring.systems.autostore_sys_web.model.Venta;
import com.padawan.spring.systems.autostore_sys_web.model.VentaRequestDTO;
import com.padawan.spring.systems.autostore_sys_web.service.VentaService;

@ExtendWith (MockitoExtension.class)
public class VentaControllerTest {

    @Mock 
    private VentaService ventaService;

    private VentaController ventaController;

    @BeforeEach 
    void setUp() {
        ventaController = new VentaController(ventaService);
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
}
