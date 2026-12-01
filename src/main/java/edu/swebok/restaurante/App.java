package edu.swebok.restaurante;
import edu.swebok.restaurante.vista.FrmPedido;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
public class App {
 public static void main(String[] args){
  SwingUtilities.invokeLater(()->{
   try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}
   new FrmPedido().setVisible(true);
  });
 }
}
