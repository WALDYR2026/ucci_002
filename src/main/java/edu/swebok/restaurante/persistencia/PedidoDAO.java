package edu.swebok.restaurante.persistencia;
import edu.swebok.restaurante.model.*;
import edu.swebok.restaurante.service.PedidoService;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
public class PedidoDAO {
 private final PedidoService servicio=new PedidoService();
 public List<Mesa> listarMesas() throws SQLException {
  List<Mesa> r=new ArrayList<>();
  try(Connection c=Conexion.abrir();PreparedStatement ps=c.prepareStatement("SELECT id,numero FROM mesa ORDER BY numero");ResultSet rs=ps.executeQuery()){
   while(rs.next())r.add(new Mesa(rs.getInt(1),rs.getInt(2)));
  }return r;
 }
 public List<Plato> listarPlatos() throws SQLException {
  List<Plato> r=new ArrayList<>();
  try(Connection c=Conexion.abrir();PreparedStatement ps=c.prepareStatement("SELECT id,nombre,precio FROM plato ORDER BY nombre");ResultSet rs=ps.executeQuery()){
   while(rs.next())r.add(new Plato(rs.getInt(1),rs.getString(2),rs.getBigDecimal(3)));
  }return r;
 }
 /** No confía en precios procedentes de la UI: recupera el precio dentro de la transacción. */
 public Pedido registrar(int idMesa,Map<Integer,Integer> cantidades) throws SQLException {
  if(idMesa<=0||cantidades==null||cantidades.isEmpty()) throw new IllegalArgumentException("Mesa o pedido inválido");
  if(cantidades.values().stream().anyMatch(q->q==null||q<=0)) throw new IllegalArgumentException("Cantidad inválida");
  try(Connection c=Conexion.abrir()){
   c.setAutoCommit(false);
   try {
    try(PreparedStatement ps=c.prepareStatement("SELECT id FROM mesa WHERE id=?")){
     ps.setInt(1,idMesa);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new IllegalArgumentException("La mesa no existe");}
    }
    List<DetallePedido> detalles=new ArrayList<>();
    for(var e:cantidades.entrySet()){
     try(PreparedStatement ps=c.prepareStatement("SELECT precio FROM plato WHERE id=?")){
      ps.setInt(1,e.getKey());try(ResultSet rs=ps.executeQuery()){
       if(!rs.next())throw new IllegalArgumentException("El plato no existe: "+e.getKey());
       detalles.add(new DetallePedido(e.getKey(),e.getValue(),rs.getBigDecimal(1)));
      }
     }
    }
    BigDecimal presupuesto=servicio.calcularPresupuesto(detalles);
    LocalDateTime ahora=LocalDateTime.now();long id;
    try(PreparedStatement ps=c.prepareStatement("INSERT INTO pedido(mesa_id,fecha_hora,presupuesto) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
     ps.setInt(1,idMesa);ps.setTimestamp(2,Timestamp.valueOf(ahora));ps.setBigDecimal(3,presupuesto);ps.executeUpdate();
     try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("No se generó el ID del pedido");id=rs.getLong(1);}
    }
    try(PreparedStatement ps=c.prepareStatement("INSERT INTO detalle_pedido(pedido_id,plato_id,cantidad,precio_unitario,importe) VALUES(?,?,?,?,?)")){
     for(DetallePedido d:detalles){ps.setLong(1,id);ps.setInt(2,d.codigoPlato());ps.setInt(3,d.cantidad());ps.setBigDecimal(4,d.precioUnitario());ps.setBigDecimal(5,d.calcularImporte());ps.addBatch();}
     ps.executeBatch();
    }
    c.commit();return new Pedido(id,idMesa,ahora,List.copyOf(detalles),presupuesto);
   }catch(SQLException|RuntimeException ex){try{c.rollback();}catch(SQLException rb){ex.addSuppressed(rb);}throw ex;}
  }
 }
}
