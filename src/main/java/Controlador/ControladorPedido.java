package Controlador;

import Modelo.ClsUsuario;
import Modelo.ClsOrden;
import Modelo.ClsPedido;
import ModeloDAO.ClsOrdenDAO;
import ModeloDAO.ClsPedidoDAO;
import ModeloDAO.ClsRepartidorDAO;
import Servicios.TrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import javax.servlet.http.HttpSession;

/**
 * Controlador para la gestión de pedidos individuales
 * Maneja la edición, eliminación y cambio de estados de pedidos
 * Incluye lógica para auto-completar órdenes cuando todos sus pedidos están entregados
 */
@Controller
@RequestMapping("/pedido")
public class ControladorPedido 
{
    // ===========================
    // DEPENDENCIAS
    // ===========================

    @Autowired
    private ClsPedidoDAO pedidoDAO;
    
    @Autowired
    private ClsOrdenDAO ordenDAO;
    
    @Autowired
    private ClsRepartidorDAO repartidorDAO;
    
    @Autowired
    private TrackingService trackingService;
    
    // ===========================
    // MÉTODOS DE GESTIÓN
    // ===========================
    
    /**
     * Elimina un pedido específico de una orden
     * Solo accesible para personal de Central y Administradores
     * Valida que la orden esté en estado RECIBIDO y que queden al menos 2 pedidos
     */
    @PostMapping("/eliminar")
    public String eliminarPedido(
            @RequestParam("idpedido") int idpedido,
            @RequestParam("idorden") int idorden,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado.");
            return "error";
        }
        
        // Validar que la orden esté en estado RECIBIDO
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);
        
        if (!"RECIBIDO".equals(orden.getEstado()))
        {
            model.addAttribute("error", "Solo se pueden eliminar pedidos de órdenes en estado RECIBIDO (antes de asignar repartidor)");
            return "redirect:/orden/detalle?idorden=" + idorden;
        }
        
        // Validar que haya al menos 2 pedidos
        int cantidadPedidos = pedidoDAO.contarPedidosPorOrden(idorden);
        
        if (cantidadPedidos <= 1)
        {
            model.addAttribute("error", "No se puede eliminar el único pedido restante. Si deseas cancelar, usa 'Cancelar Orden Completa'.");
            return "redirect:/orden/detalle?idorden=" + idorden;
        }
        
        // Eliminar pedido (el trigger de BD recalculará automáticamente el total)
        boolean esEliminado = pedidoDAO.eliminarPedido(idpedido);
        
        if (!esEliminado)
        {
            model.addAttribute("error", "Error al eliminar el pedido");
        }
        
        return "redirect:/orden/detalle?idorden=" + idorden;
    }
    
    /**
     * Muestra el formulario de edición de pedido
     * Solo accesible para personal de Central y Administradores
     * Valida que la orden esté en estado RECIBIDO
     */
    @GetMapping("/editar")
    public String mostrarEditar(
            @RequestParam("idpedido") int idpedido,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado.");
            return "error";
        }
        
        // Obtener información del pedido
        ClsPedido pedido = pedidoDAO.obtenerPedidoPorId(idpedido);
        
        if (pedido == null)
        {
            model.addAttribute("error", "Pedido no encontrado");
            return "error";
        }
        
        // Validar que la orden esté en estado RECIBIDO
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(pedido.getIdorden());
        
        if (!"RECIBIDO".equals(orden.getEstado()))
        {
            model.addAttribute("error", "Solo se pueden editar pedidos de órdenes en estado RECIBIDO");
            return "redirect:/orden/detalle?idorden=" + orden.getIdorden();
        }
        
        // Pasar datos a la vista
        model.addAttribute("pedido", pedido);
        model.addAttribute("orden", orden);
        
        return "pedidos/editar";
    }
    
    /**
     * Actualiza la información de un pedido existente
     * El trigger de BD recalculará automáticamente el total de la orden
     */
    @PostMapping("/actualizar")
    public String actualizarPedido(
            @RequestParam("idpedido") int idpedido,
            @RequestParam("descripcion") String descripcion,
            @RequestParam("direccionRecojo") String direccionRecojo,
            @RequestParam("direccionEntrega") String direccionEntrega,
            @RequestParam("precio") Double precio,
            @RequestParam("ruta") String ruta,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Obtener información del pedido
        ClsPedido pedido = pedidoDAO.obtenerPedidoPorId(idpedido);
        
        if (pedido == null)
        {
            model.addAttribute("error", "Pedido no encontrado");
            return "error";
        }
        
        // Actualizar datos del pedido
        pedido.setDescripcion(descripcion);
        pedido.setDireccionRecojo(direccionRecojo);
        pedido.setDireccionEntrega(direccionEntrega);
        pedido.setPrecio(precio);
        pedido.setRuta(ruta);
        
        // Intentar actualizar en base de datos
        boolean esActualizado = pedidoDAO.actualizarPedido(pedido);
        
        if (!esActualizado)
        {
            model.addAttribute("error", "Error al actualizar el pedido");
            model.addAttribute("pedido", pedido);
            return "pedidos/editar";
        }
        
        // El trigger de BD recalculará automáticamente el total
        return "redirect:/orden/detalle?idorden=" + pedido.getIdorden();
    }
    
    /**
     * Marca un pedido como RECOGIDO
     * Valida que la orden esté en estado EN_PROCESO
     * Registra la fecha y hora actual como momento de recogida
     */
    @PostMapping("/marcarRecogido")
    public String marcarRecogido(
            @RequestParam("idpedido") int idpedido,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Obtener información del pedido
        ClsPedido pedido = pedidoDAO.obtenerPedidoPorId(idpedido);
        
        if (pedido == null)
        {
            model.addAttribute("error", "Pedido no encontrado");
            return "error";
        }
        
        // Validar que la orden esté EN_PROCESO
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(pedido.getIdorden());
        
        if (!"EN_PROCESO".equals(orden.getEstado()))
        {
            model.addAttribute("error", "Solo se pueden marcar como recogido los pedidos de órdenes EN PROCESO");
            return "redirect:/orden/detalle?idorden=" + pedido.getIdorden();
        }
        
        pedidoDAO.marcarRecogido(idpedido);
        
        return "redirect:/orden/detalle?idorden=" + pedido.getIdorden();
    }
    
    /**
     * Marca un pedido como ENTREGADO con lógica de auto-completado de orden
     * 
     * Funcionalidad especial:
     * - Valida que la orden esté en estado EN_PROCESO
     * - Registra fecha y hora actual como momento de entrega
     * - ⭐ Si TODOS los pedidos de la orden están ENTREGADOS:
     *   - Marca automáticamente la orden como COMPLETADO
     *   - Libera al repartidor (lo marca como DISPONIBLE)
     */
    @PostMapping("/marcarEntregado")
    public String marcarEntregado(
        @RequestParam("idpedido") int idpedido,
        HttpSession session,
        Model model)
    {
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/usuario/login";
        }

        ClsPedido pedido = pedidoDAO.obtenerPedidoPorId(idpedido);
        if (pedido == null) {
            model.addAttribute("error", "Pedido no encontrado");
            return "error";
        }

        int idorden = pedido.getIdorden();
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);

        if (!"EN_PROCESO".equals(orden.getEstado())) {
            model.addAttribute("error", "Solo se pueden entregar pedidos de órdenes EN PROCESO");
            return "redirect:/orden/detalle?idorden=" + idorden;
        }

        pedidoDAO.marcarEntregado(idpedido);

        // ⭐ VERIFICAR SI LA ORDEN SE COMPLETÓ Y FINALIZAR TRACKING
        try {
            ClsOrden ordenActualizada = ordenDAO.obtenerOrdenPorId(idorden);
            if ("COMPLETADO".equals(ordenActualizada.getEstado())) {
                String codigo = ordenActualizada.getCodigoSeguimiento();
                if (codigo != null && !codigo.trim().isEmpty()) {
                    boolean trackingFinalizado = trackingService.finalizarTracking(codigo);
                    if (trackingFinalizado) {
                    } else {
                    }
                }
            }
        } catch (Exception e) {
        }

        return "redirect:/orden/detalle?idorden=" + idorden;
    }
}
