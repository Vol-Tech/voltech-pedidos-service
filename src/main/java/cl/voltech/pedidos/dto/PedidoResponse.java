package cl.voltech.pedidos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
    int id,
    int usuarioId,
    String estado,
    BigDecimal total,
    LocalDateTime fechaCreacion,
    List<PedidoItemResponse> items) {
}
