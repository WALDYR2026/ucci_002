package edu.swebok.restaurante;
import edu.swebok.restaurante.persistencia.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import static org.junit.jupiter.api.Assertions.*;
/** Ejecutar solo con DB_TEST_ENABLED=true y base de datos preparada. */
@EnabledIfEnvironmentVariable(named="DB_TEST_ENABLED",matches="true")
class PedidoDAOIT {
 @Test void cp08GuardaCabeceraYDetalles() throws Exception {
  PedidoDAO dao=new PedidoDAO();var pedido=dao.registrar(3,Map.of(1,2,2,1));
  assertEquals(new BigDecimal("58.00"),pedido.presupuesto());
  assertNotNull(pedido.fechaHora());
  try(Connection c=Conexion.abrir();PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM detalle_pedido WHERE pedido_id=?")){
   ps.setLong(1,pedido.id());try(ResultSet rs=ps.executeQuery()){assertTrue(rs.next());assertEquals(2,rs.getInt(1));}
  }
 }
 @Test void cp07MesaInexistenteYRollback() throws Exception {
  PedidoDAO dao=new PedidoDAO();assertThrows(IllegalArgumentException.class,()->dao.registrar(999999,Map.of(1,1)));
 }
 @Test void cp09PlatoInexistenteNoCreaCabecera() throws Exception {
  PedidoDAO dao=new PedidoDAO();long antes=count();
  assertThrows(IllegalArgumentException.class,()->dao.registrar(3,Map.of(1,1,999999,1)));
  assertEquals(antes,count());
 }
 private long count() throws Exception {
  try(Connection c=Conexion.abrir();PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM pedido");ResultSet rs=ps.executeQuery()){rs.next();return rs.getLong(1);}
 }
}
