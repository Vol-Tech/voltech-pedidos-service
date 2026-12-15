package cl.voltech.pedidos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.voltech.pedidos.dto.CambiarEstadoRequest;
import cl.voltech.pedidos.dto.CrearPedidoRequest;
import cl.voltech.pedidos.dto.PedidoResponse;
import cl.voltech.pedidos.service.PedidoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoController {

    private final PedidoService pedidoServ;

    public PedidoController(PedidoService pedidoServ) {
        this.pedidoServ = pedidoServ;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> agregarPedido(@Valid @RequestBody CrearPedidoRequest request) {
        PedidoResponse pedido = pedidoServ.crearPedido(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponse>> listarPedidos() {
        return ResponseEntity.ok(pedidoServ.listarTodosPedidos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> obtenerPedidoPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(pedidoServ.obtenerPedidoPorId(id));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<PedidoResponse>> listarPedidosDeUsuario(@PathVariable Integer usuarioId) {
        return ResponseEntity.ok(pedidoServ.listarPedidosDeUsuario(usuarioId));
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<PedidoResponse> cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return ResponseEntity.ok(pedidoServ.cambiarEstado(id, request));
    }
}
