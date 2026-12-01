package edu.swebok.restaurante.model;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
public record Pedido(long id,int idMesa,LocalDateTime fechaHora,List<DetallePedido> detalles,BigDecimal presupuesto) {}
