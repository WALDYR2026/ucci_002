package edu.swebok.restaurante;
import edu.swebok.restaurante.model.DetallePedido;
import edu.swebok.restaurante.service.PedidoService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class PedidoServiceTest {
 private final PedidoService servicio=new PedidoService();
 @Test void cp01DosPollos(){assertEquals(new BigDecimal("50.00"),servicio.calcularPresupuesto(List.of(new DetallePedido(1,2,new BigDecimal("25.00")))));}
 @Test void cp02PolloYJugo(){assertEquals(new BigDecimal("58.00"),servicio.calcularPresupuesto(List.of(new DetallePedido(1,2,new BigDecimal("25.00")),new DetallePedido(2,1,new BigDecimal("8.00")))));}
 @Test void cp03CantidadCero(){assertThrows(IllegalArgumentException.class,()->new DetallePedido(1,0,new BigDecimal("25.00")));}
 @Test void cp04CantidadNegativa(){assertThrows(IllegalArgumentException.class,()->new DetallePedido(1,-2,new BigDecimal("25.00")));}
 @Test void cp05PrecioNegativo(){assertThrows(IllegalArgumentException.class,()->new DetallePedido(1,1,new BigDecimal("-1")));}
 @Test void cp06PedidoVacio(){assertThrows(IllegalArgumentException.class,()->servicio.calcularPresupuesto(List.of()));}
 @Test void detalleNulo(){assertThrows(IllegalArgumentException.class,()->servicio.calcularPresupuesto(java.util.Arrays.asList((DetallePedido)null)));}
}
