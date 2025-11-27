package com.example.Gestion_Pedidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestionPedidosApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GestionPedidosApplication.class, args);
        System.out.println("\n" +
            "╔═══════════════════════════════════════════════════════╗\n" +
            "║   🚀 Backend Gestión de Pedidos Iniciado             ║\n" +
            "║   📦 Estados: PENDIENTE → CONFIRMADO → EN_PREPARACION║\n" +
            "║            → ENVIADO → ENTREGADO                      ║\n" +
            "║   📚 Swagger: http://localhost:8080/swagger-ui.html  ║\n" +
            "╚═══════════════════════════════════════════════════════╝\n");
    }
}