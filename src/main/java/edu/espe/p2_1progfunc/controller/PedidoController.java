package edu.espe.p2_1progfunc.controller;

import edu.espe.p2_1progfunc.model.Pedido;
import edu.espe.p2_1progfunc.service.PedidoService;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/** Expone las consultas de pedidos sobre HTTP con Spring WebFlux. */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public Flux<Pedido> listarTodos() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> listarAprobados() {
        return pedidoService.listarAprobadosConMinimo();
    }

    @GetMapping("/{id}")
    public Mono<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el pedido con id " + id)));
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Pedido>> emitirEventos() {
        return pedidoService.listarTodos()
                .delayElements(Duration.ofSeconds(1))
                .map(pedido -> ServerSentEvent.<Pedido>builder(pedido)
                        .id(pedido.getId().toString())
                        .event("pedido")
                        .build());
    }
}
