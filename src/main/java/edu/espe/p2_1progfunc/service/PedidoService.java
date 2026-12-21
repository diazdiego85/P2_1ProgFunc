package edu.espe.p2_1progfunc.service;

import edu.espe.p2_1progfunc.model.Pedido;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Procesa pedidos en memoria con Streams y publicadores reactivos. */
@Service
public class PedidoService {

    private final List<Pedido> pedidos = List.of(
            new Pedido(1L, "Ana Torres", 120.00, "APROBADO"),
            new Pedido(2L, "Luis Pérez", 85.50, "PENDIENTE"),
            new Pedido(3L, "Ana Torres", 100.00, "APROBADO"),
            new Pedido(4L, "María López", 240.75, "PENDIENTE"),
            new Pedido(5L, "Carlos Ruiz", 175.00, "APROBADO"),
            new Pedido(6L, "María López", 60.00, "PENDIENTE")
    );

    private final Predicate<Pedido> aprobadoConMinimo = pedido ->
            "APROBADO".equalsIgnoreCase(pedido.getEstado()) && pedido.getTotal() >= 100.0;

    private final Function<Pedido, String> clienteEnMayusculas = pedido ->
            pedido.getCliente().toUpperCase(Locale.ROOT);

    private final Consumer<Pedido> mostrarResumenPedido = pedido ->
            System.out.printf("Pedido %d | cliente: %s | total: %.2f | estado: %s%n",
                    pedido.getId(), pedido.getCliente(), pedido.getTotal(), pedido.getEstado());

    private final Supplier<String> mensajeEstado = () ->
            "Consulta completada; los pedidos se encuentran en memoria.";

    public Flux<Pedido> listarTodos() {
        return Flux.fromIterable(pedidos);
    }

    public Flux<Pedido> listarAprobadosConMinimo() {
        return listarTodos().filter(aprobadoConMinimo);
    }

    public Mono<Pedido> buscarPorId(Long id) {
        return Mono.justOrEmpty(pedidos.stream()
                .filter(pedido -> pedido.getId().equals(id))
                .findFirst());
    }

    //Usa filter, map, distinct y sorted sin alterar la lista original.
    public List<String> nombresAprobadosOrdenadosSinDuplicados() {
        return pedidos.stream()
                .filter(aprobadoConMinimo)
                .map(clienteEnMayusculas)
                .distinct()
                .sorted()
                .toList();
    }

    /** Ejecuta el Consumer solicitado por la práctica para cada pedido. */
    public void imprimirResumenEnConsola() {
        pedidos.forEach(mostrarResumenPedido);
    }

    public String obtenerMensajeEstado() {
        return mensajeEstado.get();
    }

    public int cantidadPedidos() {
        return pedidos.size();
    }
}
