package cl.voltech.pedidos.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import cl.voltech.pedidos.dto.CrearPedidoRequest;
import cl.voltech.pedidos.dto.ItemRequest;
import cl.voltech.pedidos.dto.PedidoItemResponse;
import cl.voltech.pedidos.dto.PedidoResponse;
import cl.voltech.pedidos.model.Pedido;
import cl.voltech.pedidos.model.PedidoItem;
import cl.voltech.pedidos.model.Producto;

@Component
public class PedidoMapper {

    public Pedido toPedidoModel(CrearPedidoRequest request, BigDecimal total) {
        Pedido pedido = new Pedido();
        pedido.setUsuarioId(request.usuarioId());
        pedido.setEstado("PENDIENTE");
        pedido.setTotal(total);
        return pedido;
    }

    public PedidoItem toPedidoItemModel(ItemRequest request, Producto producto) {
        PedidoItem item = new PedidoItem();
        item.setProductoId(producto.getId());
        item.setCantidad(request.cantidad());
        item.setPrecioUnitario(producto.getPrecio());
        return item;
    }

    public PedidoItemResponse toItemResponse(PedidoItem item, Producto producto) {
        BigDecimal subtotal = item.getPrecioUnitario()
            .multiply(BigDecimal.valueOf(item.getCantidad()));

        String nombre = producto == null
            ? "Producto " + item.getProductoId()
            : producto.getNombre();

        String imagenUrl = producto == null
            ? null
            : producto.getImagenUrl();

        return new PedidoItemResponse(
            item.getProductoId(),
            nombre,
            imagenUrl,
            item.getCantidad(),
            item.getPrecioUnitario(),
            subtotal
        );
    }

    public PedidoResponse toResponse(Pedido pedido, List<PedidoItemResponse> items) {
        return new PedidoResponse(
            pedido.getId(),
            pedido.getUsuarioId(),
            pedido.getEstado(),
            pedido.getTotal(),
            pedido.getFechaCreacion(),
            items
        );
    }
}
