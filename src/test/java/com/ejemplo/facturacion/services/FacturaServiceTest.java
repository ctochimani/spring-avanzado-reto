package com.ejemplo.facturacion.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import com.ejemplo.facturacion.valueobjects.Articulo;
import com.ejemplo.facturacion.valueobjects.Factura;
import com.ejemplo.facturacion.valueobjects.Orden;

class FacturaServiceTest {

    @Test
    void generarFactura_calculaTotalesCorrectamente() throws InterruptedException {
        // Arrange: preparamos una orden de prueba
        FacturaService facturaService = new FacturaService();

        Orden orden = new Orden();
        orden.setArticulos(List.of(
                new Articulo("PANTALON", 2, new BigDecimal("4.55")),
                new Articulo("CAMISA", 3, new BigDecimal("7.88"))
        ));

        // Act: llamamos al método real
        Factura factura = facturaService.generarFactura(orden);

        // Assert: verificamos que los cálculos sean correctos
        assertNotNull(factura.getId());
        assertEquals(new BigDecimal("32.74"), factura.getSubtotal());
        assertEquals(new BigDecimal("5.24"), factura.getIva());
        assertEquals(new BigDecimal("37.98"), factura.getTotal());
    }


@Test
void iniciarFacturaAsincrona_regresaIdInmediatamenteYRegistraFacturaEnProceso() throws Exception {
    // Arrange
    FacturaService facturaService = new FacturaService();
    FacturaService mockAutoReferencia = mock(FacturaService.class);

    java.lang.reflect.Field campo = FacturaService.class.getDeclaredField("autoReferencia");
    campo.setAccessible(true);
    campo.set(facturaService, mockAutoReferencia);

    Orden orden = new Orden();
    orden.setArticulos(List.of(new Articulo("PANTALON", 2, new BigDecimal("4.55"))));

    // Act
    String idFactura = facturaService.iniciarFacturaAsincrona(orden);

    // Assert: el id existe, la factura queda "en proceso" de inmediato...
    assertNotNull(idFactura);
    assertEquals(Optional.empty(), facturaService.getFacturas().get(idFactura));

    // ...y confirmamos que sí se intentó delegar el trabajo pesado al método async
    verify(mockAutoReferencia).crearFacturaAsincrona(idFactura, orden);
}

@Test
void crearFacturaAsincrona_calculaYRegistraFacturaCompleta() throws Exception {
    // Arrange
    FacturaService facturaService = new FacturaService();
    String idFactura = "ID-DE-PRUEBA";
    facturaService.getFacturas().put(idFactura, Optional.empty());

    Orden orden = new Orden();
    orden.setArticulos(List.of(
            new Articulo("PANTALON", 2, new BigDecimal("4.55")),
            new Articulo("CAMISA", 3, new BigDecimal("7.88"))
    ));

    // Act
    facturaService.crearFacturaAsincrona(idFactura, orden);

    // Assert
    Optional<Factura> resultado = facturaService.getFacturas().get(idFactura);
    assertEquals(true, resultado.isPresent());
    assertEquals(new BigDecimal("32.74"), resultado.get().getSubtotal());
    assertEquals(new BigDecimal("37.98"), resultado.get().getTotal());
}

@Test
void obtenerFacturaAsincrona_facturaNoExiste_regresaNull() {
    FacturaService facturaService = new FacturaService();

    Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona("ID-QUE-NO-EXISTE");

    assertEquals(null, resultado);
}

@Test
void obtenerFacturaAsincrona_facturaEnProceso_regresaOptionalVacio() {
    FacturaService facturaService = new FacturaService();
    facturaService.getFacturas().put("ID-EN-PROCESO", Optional.empty());

    Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona("ID-EN-PROCESO");

    assertNotNull(resultado);
    assertEquals(Optional.empty(), resultado);
}

@Test
void obtenerFacturaAsincrona_facturaLista_regresaFacturaCompleta() {
    FacturaService facturaService = new FacturaService();
    Factura facturaEsperada = new Factura();
    facturaEsperada.setId("ID-LISTO");
    facturaService.getFacturas().put("ID-LISTO", Optional.of(facturaEsperada));

    Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona("ID-LISTO");

    assertEquals(true, resultado.isPresent());
    assertEquals("ID-LISTO", resultado.get().getId());
}

}