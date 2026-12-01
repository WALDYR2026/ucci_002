package edu.swebok.restaurante.vista;
import edu.swebok.restaurante.model.*;
import edu.swebok.restaurante.persistencia.PedidoDAO;
import edu.swebok.restaurante.service.PedidoService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;
import java.util.List;
/** Ventana educativa: la IO se ejecuta con SwingWorker para no bloquear el EDT. */
public class FrmPedido extends JFrame {
 private final PedidoDAO dao=new PedidoDAO();
 private final PedidoService servicio=new PedidoService();
 private final JComboBox<Mesa> mesas=new JComboBox<>();
 private final JComboBox<Plato> platos=new JComboBox<>();
 private final JSpinner cantidad=new JSpinner(new SpinnerNumberModel(1,1,999,1));
 private final DefaultTableModel tabla=new DefaultTableModel(new Object[]{"Código", "Plato", "Cantidad", "Precio", "Importe"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
 private final JLabel total=new JLabel("Presupuesto: S/ 0.00");
 private final JButton registrar=new JButton("Registrar pedido");
 private final JButton agregar=new JButton("Agregar plato");
 private final JButton limpiar=new JButton("Limpiar");
 private final java.util.LinkedHashMap<Integer,Linea> lineas=new java.util.LinkedHashMap<>();
 private record Linea(Plato plato,int cantidad){}
 public FrmPedido(){
  super("SWEBOK - Restaurante - Registro de pedidos");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(760,490);setLocationRelativeTo(null);
  JPanel top=new JPanel(new GridLayout(2,3,8,8));top.add(new JLabel("Mesa"));top.add(new JLabel("Plato"));top.add(new JLabel("Cantidad"));top.add(mesas);top.add(platos);top.add(cantidad);
  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.add(agregar);actions.add(limpiar);actions.add(registrar);
  JPanel bottom=new JPanel(new BorderLayout());bottom.add(actions,BorderLayout.NORTH);bottom.add(total,BorderLayout.SOUTH);
  JPanel root=new JPanel(new BorderLayout(10,10));root.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));root.add(top,BorderLayout.NORTH);root.add(new JScrollPane(new JTable(tabla)),BorderLayout.CENTER);root.add(bottom,BorderLayout.SOUTH);setContentPane(root);
  agregar.addActionListener(e->agregar());limpiar.addActionListener(e->{lineas.clear();redibujar();});registrar.addActionListener(e->guardar());
  cargarCatalogos();
 }
 private void cargarCatalogos(){
  agregar.setEnabled(false);registrar.setEnabled(false);
  new SwingWorker<List<Object>,Void>(){
   protected List<Object> doInBackground() throws Exception {return List.of(dao.listarMesas(),dao.listarPlatos());}
   @SuppressWarnings("unchecked") protected void done(){try{
    var r=get();for(Mesa m:(List<Mesa>)r.get(0))mesas.addItem(m);for(Plato p:(List<Plato>)r.get(1))platos.addItem(p);
    agregar.setEnabled(true);registrar.setEnabled(true);
   }catch(Exception ex){error("No se pudo cargar MySQL. Verifique el script SQL y las variables DB_*: "+ex.getMessage());}}
  }.execute();
 }
 private void agregar(){
  Plato p=(Plato)platos.getSelectedItem();if(p==null)return;
  int q=((Number)cantidad.getValue()).intValue();
  Linea previo=lineas.get(p.id());int nueva=(previo==null?0:previo.cantidad())+q;
  if(nueva>999){error("Cantidad máxima por plato: 999");return;}
  lineas.put(p.id(),new Linea(p,nueva));redibujar();
 }
 private void redibujar(){
  tabla.setRowCount(0);List<DetallePedido> detalles=new ArrayList<>();
  for(Linea linea:lineas.values()){
   var p=linea.plato();int q=linea.cantidad();BigDecimal importe=p.precio().multiply(BigDecimal.valueOf(q));
   tabla.addRow(new Object[]{p.id(),p.nombre(),q,p.precio(),importe});detalles.add(new DetallePedido(p.id(),q,p.precio()));
  }
  total.setText("Presupuesto: S/ "+(detalles.isEmpty()?"0.00":servicio.calcularPresupuesto(detalles).toPlainString()));
 }
 private void guardar(){
  Mesa mesa=(Mesa)mesas.getSelectedItem();if(mesa==null||lineas.isEmpty()){error("Seleccione una mesa y agregue platos");return;}
  Map<Integer,Integer> cantidades=new LinkedHashMap<>();lineas.forEach((id,l)->cantidades.put(id,l.cantidad()));
  registrar.setEnabled(false);
  new SwingWorker<Pedido,Void>(){
   protected Pedido doInBackground() throws SQLException {return dao.registrar(mesa.id(),cantidades);}
   protected void done(){registrar.setEnabled(true);try{
    Pedido p=get();JOptionPane.showMessageDialog(FrmPedido.this,"Pedido #"+p.id()+" guardado a las "+p.fechaHora()+". Total: S/ "+p.presupuesto());lineas.clear();redibujar();
   }catch(Exception ex){error("No se pudo guardar: "+ex.getMessage());}}
  }.execute();
 }
 private void error(String m){JOptionPane.showMessageDialog(this,m,"Aviso",JOptionPane.ERROR_MESSAGE);}
}
