package edu.swebok.restaurante.model;
public record Mesa(int id,int numero) {
 public Mesa {if(id<=0||numero<=0) throw new IllegalArgumentException("Mesa inválida");}
 @Override public String toString(){return "Mesa " + numero;}
}
