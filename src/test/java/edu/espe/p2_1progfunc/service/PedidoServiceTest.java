package edu.espe.p2_1progfunc.service;

import edu.espe.p2_1progfunc.model.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoServiceTest {

    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoService();
    }

    @Test
    void filtraPedidosAprobadosConTotalDesdeCien() {
        // Arrange
        var pedidosAprobados = pedidoService.listarAprobadosConMinimo();

        // Act / Assert: StepVerifier se suscribe y comprueba los valores y la finalización.
        StepVerifier.create(pedidosAprobados)
                .expectNextMatches(pedido -> pedido.getId().equals(1L) && pedido.getTotal() >= 100.0)
                .expectNextMatches(pedido -> pedido.getId().equals(3L) && pedido.getTotal() == 100.0)
                .expectNextMatches(pedido -> pedido.getId().equals(5L) && pedido.getTotal() >= 100.0)
                .verifyComplete();
    }

    @Test
    void excluyePedidosPendientesDelResultadoFiltrado() {
        // Arrange / Act / Assert
        StepVerifier.create(pedidoService.listarAprobadosConMinimo())
                .expectNextMatches(pedido -> pedido.getId().equals(1L))
                .expectNextMatches(pedido -> pedido.getId().equals(3L))
                .expectNextMatches(pedido -> pedido.getId().equals(5L))
                .verifyComplete();
    }

    @Test
    void ordenaNombresYEliminaDuplicadosSinCambiarLaCantidadOriginal() {
        // Arrange
        int cantidadOriginal = pedidoService.cantidadPedidos();

        // Act
        List<String> nombres = pedidoService.nombresAprobadosOrdenadosSinDuplicados();

        // Assert
        assertEquals(List.of("ANA TORRES", "CARLOS RUIZ"), nombres);
        assertEquals(cantidadOriginal, pedidoService.cantidadPedidos());
    }

    @Test
    void devuelveMonoVacioCuandoElIdentificadorNoExiste() {
        // Arrange / Act / Assert
        StepVerifier.create(pedidoService.buscarPorId(999L))
                .verifyComplete();
    }

    @Test
    void supplierProporcionaMensajeDeEstado() {
        assertTrue(pedidoService.obtenerMensajeEstado().contains("en memoria"));
    }

}
