package cl.voltech.pedidos.dto;

import java.math.BigDecimal;

public record PedidoItemResponse(
    int productoId,
    String nombre,
    String imagenUrl,
    int cantidad,
    BigDecimal precioUnitario,
    BigDecimal subtotal) {
}
