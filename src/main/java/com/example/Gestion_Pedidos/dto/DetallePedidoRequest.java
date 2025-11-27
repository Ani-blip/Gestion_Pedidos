package com.example.Gestion_Pedidos.dto;

import lombok.Data;

@Data
public class DetallePedidoRequest {
    private Long productoId;
    private Integer cantidad;
    private String notas;
}