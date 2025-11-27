package com.example.Gestion_Pedidos.dto;

import lombok.Data;
import java.util.List;

@Data
public class PedidoRequest {
    private String direccionEntrega;
    private String notas;
    private List<DetallePedidoRequest> detalles;
}