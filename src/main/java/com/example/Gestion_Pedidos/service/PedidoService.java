package com.example.Gestion_Pedidos.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Gestion_Pedidos.dto.DetallePedidoRequest;
import com.example.Gestion_Pedidos.dto.PedidoRequest;
import com.example.Gestion_Pedidos.entity.*;
import com.example.Gestion_Pedidos.repository.PedidoRepository;
import com.example.Gestion_Pedidos.repository.ProductoRepository;
import com.example.Gestion_Pedidos.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PedidoService {
    
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    
    public PedidoService(PedidoRepository pedidoRepository,
                        UsuarioRepository usuarioRepository,
                        ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }
    
    // Listar todos los pedidos (ordenados por fecha)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaPedidoDesc();
    }
    
    // Listar pedidos de un usuario específico
    public List<Pedido> listarPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);
    }
    
    // Listar mis pedidos (usuario autenticado)
    public List<Pedido> listarMisPedidos() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuario.getId());
    }
    
    // Obtener pedido por ID
    public Pedido obtenerPorId(Long id) {
        return pedidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado con id: " + id));
    }
    
    // Consultar pedido (incluye validación de permisos)
    public Pedido consultarPedido(Long id) {
        Pedido pedido = obtenerPorId(id);
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // Verificar que el usuario sea dueño del pedido o sea admin/vendedor
        boolean esAdmin = usuario.getRoles().stream()
            .anyMatch(rol -> rol.getNombre() == Rol.RolNombre.ROLE_ADMIN || 
                           rol.getNombre() == Rol.RolNombre.ROLE_VENDEDOR);
        
        if (!esAdmin && !pedido.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tiene permisos para ver este pedido");
        }
        
        return pedido;
    }
    
    // Crear pedido
    public Pedido crearPedido(PedidoRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setDireccionEntrega(request.getDireccionEntrega());
        pedido.setNotas(request.getNotas());
        pedido.setEstado(Pedido.EstadoPedido.PENDIENTE);
        pedido.setFechaPedido(LocalDateTime.now());
        
        BigDecimal total = BigDecimal.ZERO;
        
        for (DetallePedidoRequest detalleReq : request.getDetalles()) {
            Producto producto = productoRepository.findById(detalleReq.getProductoId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
            
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(detalleReq.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setNotas(detalleReq.getNotas());
            
            BigDecimal subtotal = producto.getPrecio()
                .multiply(BigDecimal.valueOf(detalleReq.getCantidad()));
            detalle.setSubtotal(subtotal);
            
            total = total.add(subtotal);
            pedido.getDetalles().add(detalle);
        }
        
        pedido.setTotal(total);
        return pedidoRepository.save(pedido);
    }
    
    // Actualizar estado del pedido
    public Pedido actualizarEstado(Long id, Pedido.EstadoPedido nuevoEstado) {
        Pedido pedido = obtenerPorId(id);
        Pedido.EstadoPedido estadoAnterior = pedido.getEstado();
        
        pedido.setEstado(nuevoEstado);
        
        // Actualizar fechas según el estado
        switch (nuevoEstado) {
            case CONFIRMADO:
                if (estadoAnterior == Pedido.EstadoPedido.PENDIENTE) {
                    pedido.setFechaConfirmacion(LocalDateTime.now());
                }
                break;
            case EN_PREPARACION:
                if (pedido.getFechaConfirmacion() == null) {
                    pedido.setFechaConfirmacion(LocalDateTime.now());
                }
                pedido.setFechaPreparacion(LocalDateTime.now());
                break;
            case ENVIADO:
                pedido.setFechaEnvio(LocalDateTime.now());
                break;
            case ENTREGADO:
                pedido.setFechaEntrega(LocalDateTime.now());
                break;
        }
        
        return pedidoRepository.save(pedido);
    }
    
    // Cancelar pedido
    public Pedido cancelarPedido(Long id) {
        Pedido pedido = obtenerPorId(id);
        
        // Solo se puede cancelar si está en PENDIENTE o CONFIRMADO
        if (pedido.getEstado() == Pedido.EstadoPedido.ENVIADO || 
            pedido.getEstado() == Pedido.EstadoPedido.ENTREGADO) {
            throw new RuntimeException("No se puede cancelar un pedido enviado o entregado");
        }
        
        pedido.setEstado(Pedido.EstadoPedido.CANCELADO);
        return pedidoRepository.save(pedido);
    }
    
    // Listar por estado
    public List<Pedido> listarPorEstado(Pedido.EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado);
    }
    
    // Historial de pedidos por usuario
    public List<Pedido> historialUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaPedidoDesc(usuarioId);
    }
}