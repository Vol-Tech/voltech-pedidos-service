package cl.voltech.pedidos.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.voltech.pedidos.dto.CambiarEstadoRequest;
import cl.voltech.pedidos.dto.CrearPedidoRequest;
import cl.voltech.pedidos.dto.ItemRequest;
import cl.voltech.pedidos.dto.PedidoItemResponse;
import cl.voltech.pedidos.dto.PedidoResponse;
import cl.voltech.pedidos.exception.EstadoPedidoInvalidoException;
import cl.voltech.pedidos.exception.PedidoInvalidoException;
import cl.voltech.pedidos.exception.PedidoNoEncontradoException;
import cl.voltech.pedidos.exception.ProductoNoEncontradoException;
import cl.voltech.pedidos.exception.StockInsuficienteException;
import cl.voltech.pedidos.mapper.PedidoMapper;
import cl.voltech.pedidos.model.Pedido;
import cl.voltech.pedidos.model.PedidoItem;
import cl.voltech.pedidos.model.Producto;
import cl.voltech.pedidos.repository.PedidoItemRepo;
import cl.voltech.pedidos.repository.PedidoRepo;
import cl.voltech.pedidos.repository.ProductoRepo;

@Service
public class PedidoService {

    private final PedidoRepo pedidoRepo;
    private final PedidoItemRepo pedidoItemRepo;
    private final ProductoRepo productoRepo;
    private final PedidoMapper pedidoMapper;

    public PedidoService(
            PedidoRepo pedidoRepo,
            PedidoItemRepo pedidoItemRepo,
            ProductoRepo productoRepo,
            PedidoMapper pedidoMapper) {
        this.pedidoRepo = pedidoRepo;
        this.pedidoItemRepo = pedidoItemRepo;
        this.productoRepo = productoRepo;
        this.pedidoMapper = pedidoMapper;
    }

    @Transactional
    public PedidoResponse crearPedido(CrearPedidoRequest request) {
        List<PedidoItem> items = new ArrayList<>();
        Set<Integer> productosVistos = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ItemRequest solicitado : request.items()) {
            if (productosVistos.contains(solicitado.productoId())) {
                throw new PedidoInvalidoException(
                    "El producto " + solicitado.productoId() + " está repetido"
                );
            }

            productosVistos.add(solicitado.productoId());

            Producto producto = productoRepo
                .findById(solicitado.productoId())
                .orElseThrow(() ->
                    new ProductoNoEncontradoException(solicitado.productoId())
                );

            if (solicitado.cantidad() > producto.getStock()) {
                throw new StockInsuficienteException(producto.getNombre());
            }

            PedidoItem item = pedidoMapper.toPedidoItemModel(solicitado, producto);
            items.add(item);

            BigDecimal subtotal = producto.getPrecio()
                .multiply(BigDecimal.valueOf(solicitado.cantidad()));

            total = total.add(subtotal);
        }

        Pedido pedido = pedidoMapper.toPedidoModel(request, total);
        pedido = pedidoRepo.saveAndFlush(pedido);

        for (PedidoItem item : items) {
            item.setPedidoId(pedido.getId());
        }

        pedidoItemRepo.saveAllAndFlush(items);
        return convertirARespuesta(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodosPedidos() {
        List<PedidoResponse> respuestas = new ArrayList<>();

        for (Pedido pedido : pedidoRepo.findAll()) {
            respuestas.add(convertirARespuesta(pedido));
        }

        return respuestas;
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtenerPedidoPorId(Integer id) {
        Pedido pedido = pedidoRepo.findById(id)
            .orElseThrow(() -> new PedidoNoEncontradoException(id));

        return convertirARespuesta(pedido);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPedidosDeUsuario(Integer usuarioId) {
        List<PedidoResponse> respuestas = new ArrayList<>();

        for (Pedido pedido : pedidoRepo.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId)) {
            respuestas.add(convertirARespuesta(pedido));
        }

        return respuestas;
    }

    @Transactional
    public PedidoResponse cambiarEstado(Integer id, CambiarEstadoRequest request) {
        Pedido pedido = pedidoRepo.findById(id)
            .orElseThrow(() -> new PedidoNoEncontradoException(id));

        if ("PAGADO".equals(pedido.getEstado()) && !"PAGADO".equals(request.estado())) {
            throw new EstadoPedidoInvalidoException("Un pedido pagado no puede cambiar de estado");
        }

        pedido.setEstado(request.estado());
        pedidoRepo.saveAndFlush(pedido);
        return convertirARespuesta(pedido);
    }

    private PedidoResponse convertirARespuesta(Pedido pedido) {
        List<PedidoItemResponse> respuestasItems = new ArrayList<>();
        List<PedidoItem> items = pedidoItemRepo.findByPedidoId(pedido.getId());

        for (PedidoItem item : items) {
            Producto producto = productoRepo
                .findById(item.getProductoId())
                .orElse(null);

            PedidoItemResponse respuestaItem = pedidoMapper
                .toItemResponse(item, producto);

            respuestasItems.add(respuestaItem);
        }

        return pedidoMapper.toResponse(pedido, respuestasItems);
    }
}
