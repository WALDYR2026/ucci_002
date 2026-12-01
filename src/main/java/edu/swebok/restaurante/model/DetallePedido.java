package edu.swebok.restaurante.model;
import java.math.BigDecimal;
import java.util.Objects;
public record DetallePedido(int codigoPlato,int cantidad,BigDecimal precioUnitario) {
 public DetallePedido {
  if(codigoPlato<=0||cantidad<=0) throw new IllegalArgumentException("Plato o cantidad inválida");
  Objects.requireNonNull(precioUnitario,"Precio obligatorio");
  if(precioUnitario.signum()<0) throw new IllegalArgumentException("Precio inválido");
 }
 public BigDecimal calcularImporte(){return precioUnitario.multiply(BigDecimal.valueOf(cantidad));}
}
