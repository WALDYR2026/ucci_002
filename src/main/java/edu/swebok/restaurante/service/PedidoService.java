package edu.swebok.restaurante.service;
import edu.swebok.restaurante.model.DetallePedido;
import java.math.BigDecimal;
import java.util.List;
public class PedidoService {
 public BigDecimal calcularPresupuesto(List<DetallePedido> detalles) {
  if(detalles==null||detalles.isEmpty()) throw new IllegalArgumentException("El pedido debe contener platos");
  BigDecimal total=BigDecimal.ZERO;
  for(DetallePedido d:detalles){if(d==null) throw new IllegalArgumentException("Detalle nulo");total=total.add(d.calcularImporte());}
  return total;
 }
}
