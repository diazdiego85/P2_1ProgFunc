package edu.espe.p2_1progfunc.controller;

import edu.espe.p2_1progfunc.model.Pedido;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureWebTestClient
class PedidoControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void endpointTodosResponde200ConSeisPedidos() {
        webTestClient.get()
                .uri("/api/pedidos")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Pedido.class)
                .hasSize(6);
    }

    @Test
    void endpointAprobadosResponde200SoloConPedidosValidos() {
        webTestClient.get()
                .uri("/api/pedidos/aprobados")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Pedido.class)
                .value(pedidos -> {
                    assertEquals(3, pedidos.size());
                    assertTrue(pedidos.stream().allMatch(pedido ->
                            "APROBADO".equals(pedido.getEstado()) && pedido.getTotal() >= 100.0));
                });
    }

    @Test
    void endpointPedidoInexistenteResponde404() {
        webTestClient.get()
                .uri("/api/pedidos/999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void endpointPedidoExistenteResponde200ConElPedidoSolicitado() {
        webTestClient.get()
                .uri("/api/pedidos/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Pedido.class)
                .value(pedido -> {
                    assertEquals(1L, pedido.getId());
                    assertEquals("Ana Torres", pedido.getCliente());
                });
    }

    @Test
    void endpointEventosEmiteSeisEventosSseYCompleta() {
        var eventos = webTestClient.get()
                .uri("/api/pedidos/eventos")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(new ParameterizedTypeReference<ServerSentEvent<Pedido>>() {});

        StepVerifier.create(eventos.getResponseBody())
                .expectNextCount(6)
                .expectComplete()
                .verify(Duration.ofSeconds(10));
    }
}
