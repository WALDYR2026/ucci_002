package edu.swebok.restaurante.model;
import java.math.BigDecimal;
public record Plato(int id, String nombre, BigDecimal precio) {
 public Plato {if(id<=0 || nombre==null || nombre.isBlank() || precio==null || precio.signum()<0) throw new IllegalArgumentException("Plato inválido");}
 @Override public String toString(){return nombre+" — S/ "+precio.toPlainString();}
}
