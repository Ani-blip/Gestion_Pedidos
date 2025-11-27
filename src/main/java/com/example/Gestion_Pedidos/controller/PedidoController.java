package com.example.Gestion_Pedidos.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.Gestion_Pedidos.dto.PedidoRequest;
import com.example.Gestion_Pedidos.entity.Pedido;
import com.example.Gestion_Pedidos.service.PedidoService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Gestión de pedidos/órdenes")
@SecurityRequirement(name = "bearer-jwt")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PedidoController {
    
    private final PedidoService pedidoService;
    
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }
    
    @PostMapping
    @Operation(summary = "Crear nuevo pedido")
    public ResponseEntity<Pedido> crearPedido(@RequestBody PedidoRequest request) {
        return ResponseEntity.ok(pedidoService.crearPedido(request));
    }
    
    @GetMapping("/mis-pedidos")
    @Operation(summary = "Mis pedidos", description = "Historial de pedidos del usuario autenticado")
    public ResponseEntity<List<Pedido>> listarMisPedidos() {
        return ResponseEntity.ok(pedidoService.listarMisPedidos());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Consultar pedido por ID")
    public ResponseEntity<Pedido> consultarPedido(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.consultarPedido(id));
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Operation(summary = "Listar todos los pedidos", description = "Solo Admin/Vendedor")
    public ResponseEntity<List<Pedido>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }
    
    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Operation(summary = "Historial de pedidos por usuario", description = "Solo Admin/Vendedor")
    public ResponseEntity<List<Pedido>> historialUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(pedidoService.historialUsuario(usuarioId));
    }
    
    @GetMapping("/estado/{estado}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Operation(summary = "Listar pedidos por estado", description = "Solo Admin/Vendedor")
    public ResponseEntity<List<Pedido>> listarPorEstado(@PathVariable Pedido.EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.listarPorEstado(estado));
    }
    
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    @Operation(summary = "Actualizar estado del pedido", 
               description = "Estados: PENDIENTE, CONFIRMADO, EN_PREPARACION, ENVIADO, ENTREGADO, CANCELADO")
    public ResponseEntity<Pedido> actualizarEstado(
            @PathVariable Long id,
            @RequestParam Pedido.EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.actualizarEstado(id, estado));
    }
    
    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar pedido")
    public ResponseEntity<Pedido> cancelarPedido(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.cancelarPedido(id));
    }
}