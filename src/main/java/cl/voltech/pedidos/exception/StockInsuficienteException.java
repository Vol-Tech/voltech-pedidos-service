package cl.voltech.pedidos.exception;

public class StockInsuficienteException extends RuntimeException {

    public StockInsuficienteException(String nombre) {
        super("Stock insuficiente para: " + nombre);
    }
}
