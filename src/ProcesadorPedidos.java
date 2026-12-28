import java.util.Locale;

public class ProcesadorPedidos {
    private static final double TASA_DESCUENTO_VIP = 0.15;
    private static final double TASA_DESCUENTO_MAYOREO = 0.08;
    private static final double TASA_IVA = 0.15;
    private static final int CANTIDAD_MINIMA_MAYOREO = 5;

    public String procesar(Pedido pedido) {
        double subtotal = calcularSubtotal(pedido);
        double descuento = calcularDescuento(pedido, subtotal);
        double subtotalConDescuento = subtotal - descuento;
        double iva = subtotalConDescuento * TASA_IVA;
        double totalFinal = subtotalConDescuento + iva;
        return formatearResumen(pedido, totalFinal);
    }

    private double calcularSubtotal(Pedido pedido) {
        return pedido.getCantidad() * pedido.getPrecioUnitario();
    }

    private double calcularDescuento(Pedido pedido, double subtotal) {
        if (pedido.isEsVip()) {
            return subtotal * TASA_DESCUENTO_VIP;
        }
        if (pedido.getCantidad() >= CANTIDAD_MINIMA_MAYOREO) {
            return subtotal * TASA_DESCUENTO_MAYOREO;
        }
        return 0.0;
    }

    private String formatearResumen(Pedido pedido, double totalFinal) {
        return String.format(
            Locale.US,
            "Pedido %s (%s) -> Total=%.2f",
            pedido.getCodigo(),
            pedido.getCliente(),
            totalFinal
        );
    }
}
