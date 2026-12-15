package cl.voltech.pedidos.exception;

public class PedidoNoEncontradoException extends RuntimeException {

    public PedidoNoEncontradoException(Integer id) {
        super("Pedido no encontrado: " + id);
    }
}
