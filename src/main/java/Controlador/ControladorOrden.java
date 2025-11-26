package Controlador;

import Modelo.ClsUsuario;
import Modelo.ClsCliente;
import Modelo.ClsOrden;
import Modelo.ClsPedido;
import Modelo.ClsRepartidor;
import ModeloDAO.ClsClienteDAO;
import ModeloDAO.ClsOrdenDAO;
import ModeloDAO.ClsPedidoDAO;
import ModeloDAO.ClsRepartidorDAO;
import org.springframework.beans.factory.annotation.Autowired;
import Servicios.TelegramBotService;
import Servicios.TrackingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Map;

/**
 * Controlador para la gestión de órdenes de entrega
 * Maneja el registro, visualización y administración de órdenes y pedidos
 */
@Controller
@RequestMapping("/orden")
public class ControladorOrden 
{
    // ===========================
    // DEPENDENCIAS - SERVICIOS Y DAOs
    // ===========================
    
    @Autowired
    private ClsClienteDAO clienteDAO;
    
    @Autowired
    private ClsOrdenDAO ordenDAO;
    
    @Autowired
    private ClsPedidoDAO pedidoDAO;
    
    @Autowired
    private ClsRepartidorDAO repartidorDAO;

    @Autowired
    private TelegramBotService telegramBotService;
    
    // Servicio de tracking (MongoDB)
    @Autowired
    private TrackingService trackingService;
    
    // Mostrar formulario de registro de orden
    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession session, Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Solo CENTRAL y ADMINISTRADOR pueden registrar órdenes
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        return "ordenes/registro";
    }
    
    @GetMapping("/seguimiento")
    public String seguimiento(@RequestParam(value = "codigoSeguimiento", required = false) String codigo, Model model) {
        if (codigo != null && !codigo.trim().isEmpty()) {
            String cod = codigo.trim();
            ClsOrden ord = ordenDAO.obtenerOrdenPorCodigo(cod);
            if (ord == null) {
                model.addAttribute("error", "Código no encontrado");
            } else {
                Map<String, Object> track = trackingService.getByCodigo(cod);
                model.addAttribute("orden", ord);
                model.addAttribute("track", track);
                if (ord.getIdrepartidor() != null) {
                    ClsRepartidor rep = repartidorDAO.obtenerRepartidorPorId(ord.getIdrepartidor());
                    model.addAttribute("repartidor", rep);
                }
                if (track == null && "EN_PROCESO".equals(ord.getEstado())) {
                    model.addAttribute("mensaje", "El tracking se iniciará pronto");
                }
            }
        }
        return "seguimiento";
    }

    @PostMapping("/seguimiento")
    public String seguimientoPost(@RequestParam("codigoSeguimiento") String codigo) {
        String cod = (codigo != null) ? codigo.trim() : "";
        if (cod.isEmpty()) {
            return "redirect:/orden/seguimiento";
        }
        String enc;
        try {
            enc = java.net.URLEncoder.encode(cod, "UTF-8");
        } catch (Exception e) {
            enc = cod;
        }
        return "redirect:/orden/seguimiento?codigoSeguimiento=" + enc;
    }

    @GetMapping("/tracking/ubicacion")
    @ResponseBody
    public Map<String, Object> ubicacion(@RequestParam("codigo") String codigo) {
        Map<String, Object> res = new java.util.HashMap<>();
        String cod = (codigo != null) ? codigo.trim() : "";
        if (cod.isEmpty()) {
            res.put("error", "Código requerido");
            return res;
        }
        ClsOrden ord = ordenDAO.obtenerOrdenPorCodigo(cod);
        if (ord == null) {
            res.put("error", "Orden no encontrada");
            return res;
        }
        Map<String, Object> track = trackingService.getByCodigo(cod);
        if (track != null) {
            res.put("estado", track.get("estado"));
            Object last = track.get("last");
            if (last instanceof Map) {
                res.put("last", (Map) last);
            }
            Object path = track.get("path");
            if (path instanceof List) {
                res.put("path", (List) path);
            }
        } else {
            res.put("estado", ord.getEstado());
            res.put("error", "Tracking no disponible");
        }
        res.put("idrepartidor", ord.getIdrepartidor());

        List<ClsPedido> pedidos = pedidoDAO.listarPedidosPorOrden(ord.getIdorden());
        List<String> rutasPlaneadas = new java.util.ArrayList<>();
        for (ClsPedido p : pedidos) {
            if (p.getRuta() != null && !p.getRuta().isEmpty()) {
                rutasPlaneadas.add(p.getRuta());
            }
        }
        res.put("rutasPlaneadas", rutasPlaneadas);
        return res;
    }
    /**
     * Recepción de posiciones externas (p.ej., Traccar)
     * Actualiza tracking en Mongo por código.
     */
    @RequestMapping(value = "/tracking/update", method = {RequestMethod.POST, RequestMethod.GET})
    @ResponseBody
    public String updateTracking(
        @RequestParam(value = "codigo", required = false) String codigo,
        @RequestParam(value = "lat", required = false) Double lat,
        @RequestParam(value = "lng", required = false) Double lng,
        @RequestParam(value = "latitude", required = false) Double latitude,
        @RequestParam(value = "longitude", required = false) Double longitude,
        @RequestParam(value = "lon", required = false) Double lon,
        @RequestParam(value = "ts", required = false) Long ts,
        @RequestParam(value = "deviceTime", required = false) Long deviceTime,
        @RequestParam(value = "fixTime", required = false) Long fixTime,
        @RequestParam(value = "idorden", required = false) Integer idorden,
        @RequestParam(value = "idrepartidor", required = false) Integer idrepartidor,
        @RequestParam(value = "uniqueId", required = false) String uniqueId,
        @RequestParam(value = "id", required = false) String id,
        @RequestParam(value = "estado", required = false) String estado
    ) {
        try {
            ClsOrden ord = null;
            String cod = (codigo != null) ? codigo.trim() : "";
            if (!cod.isEmpty()) {
                ord = ordenDAO.obtenerOrdenPorCodigo(cod);
            } else if (idrepartidor != null) {
                ord = ordenDAO.obtenerOrdenActivaPorRepartidor(idrepartidor);
                if (ord != null) {
                    cod = ord.getCodigoSeguimiento();
                }
            } else {
                String uid = (uniqueId != null && !uniqueId.trim().isEmpty()) ? uniqueId.trim() : (id != null ? id.trim() : null);
                if (uid != null && !uid.isEmpty()) {
                    ClsRepartidor rep = repartidorDAO.buscarRepartidorPorCelular(uid);
                    if (rep != null) {
                        idrepartidor = rep.getIdrepartidor();
                        ord = ordenDAO.obtenerOrdenActivaPorRepartidor(idrepartidor);
                        if (ord != null) {
                            cod = ord.getCodigoSeguimiento();
                        }
                    }
                }
            }

            if (ord == null) {
                return "ERROR: Orden no encontrada";
            }

            if (!"EN_PROCESO".equals(ord.getEstado())) {
                return "ERROR: Solo se puede trackear órdenes EN_PROCESO. Estado actual: " + ord.getEstado();
            }

            long tsVal = (ts != null) ? ts : (deviceTime != null ? deviceTime : (fixTime != null ? fixTime : System.currentTimeMillis()));
            idorden = ord.getIdorden();
            idrepartidor = ord.getIdrepartidor();

            if (idrepartidor == null) {
                return "ERROR: Orden sin repartidor asignado";
            }

            Double finalLat = lat != null ? lat : (latitude != null ? latitude : null);
            Double finalLng = lng != null ? lng : (longitude != null ? longitude : (lon != null ? lon : null));
            if (finalLat == null || finalLng == null) {
                return "ERROR: Coordenadas incompletas";
            }

            boolean resultado = trackingService.updateLocation(cod, finalLat, finalLng, tsVal, 
                                                              idorden, idrepartidor, "EN_PROCESO");

            return resultado ? "OK" : "ERROR: No se pudo actualizar tracking";

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }
    
    

    
    /**
     * Registra una nueva orden con sus pedidos asociados
     * Procesa: cliente, orden, pedidos y notificaciones por Telegram
     */
    @PostMapping("/registrar")
    public String registrarOrden(
            // Datos del cliente
            @RequestParam("celular") String celular,
            @RequestParam("nombreCliente") String nombreCliente,
            
            // Datos de los pedidos (arrays)
            @RequestParam("descripcion[]") String[] descripciones,
            @RequestParam("direccionRecojo[]") String[] direccionesRecojo,
            @RequestParam("direccionEntrega[]") String[] direccionesEntrega,
            @RequestParam("precio[]") Double[] precios,
            @RequestParam("ruta_polyline[]") String[] rutasPolyline,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación y permisos
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        try
        {
            celular = (celular != null) ? celular.trim() : "";
            if (!celular.matches("^9\\d{8}$")) {
                model.addAttribute("error", "Celular inválido. Debe ser 9 dígitos y empezar con 9.");
                return "ordenes/registro";
            }
            // PASO 1: Buscar o registrar cliente
            ClsCliente cliente = clienteDAO.buscarClientePorCelular(celular);
            int idcliente;
            
            if (cliente == null)
            {
                // Cliente no existe, registrarlo
                ClsCliente nuevoCliente = new ClsCliente();
                nuevoCliente.setNombres(nombreCliente);
                nuevoCliente.setCelular(celular);
                
                idcliente = clienteDAO.registrarClienteConRetorno(nuevoCliente);
                
                if (idcliente == 0)
                {
                    model.addAttribute("error", "Error al registrar cliente");
                    return "ordenes/registro";
                }
            }
            else
            {
                // Cliente ya existe
                idcliente = cliente.getIdcliente();
            }
            
            // PASO 2: Crear la orden
            ClsOrden orden = new ClsOrden();
            orden.setIdcliente(idcliente);
            orden.setEstado("RECIBIDO");
            orden.setIdusuario(usuario.getIdusuario());
            orden.setFechaOrden(new Timestamp(System.currentTimeMillis()));
            
            int idorden = ordenDAO.registrarOrdenConRetorno(orden);
            
            if (idorden == 0)
            {
                model.addAttribute("error", "Error al crear la orden");
                return "ordenes/registro";
            }
            
            // PASO 3: Registrar todos los pedidos
            for (int i = 0; i < descripciones.length; i++)
            {
                ClsPedido pedido = new ClsPedido();
                pedido.setIdorden(idorden);
                pedido.setDescripcion(descripciones[i]);
                pedido.setDireccionRecojo(direccionesRecojo[i]);
                pedido.setDireccionEntrega(direccionesEntrega[i]);
                pedido.setPrecio(precios[i]);
                pedido.setEstado("PENDIENTE");
                pedido.setRuta(rutasPolyline[i]);
                
                pedidoDAO.registrarPedido(pedido);
            }
            
            // Redirigir a la lista de órdenes o mostrar confirmación
            return "redirect:/orden/listar";
            
        }
        catch (Exception e)
        {
            e.printStackTrace();
            model.addAttribute("error", "Error al procesar la orden: " + e.getMessage());
            return "ordenes/registro";
        }
    }

    /**
     * Notifica a los repartidores por Telegram sobre una nueva orden disponible
     */
    @PostMapping("/notificarGrupo")
    public String notificarGrupo(
            @RequestParam("idorden") int idorden,
            HttpSession session,
            HttpServletRequest request,
            RedirectAttributes flash) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }

        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            flash.addFlashAttribute("error", "Acceso denegado.");
            return "redirect:/orden/detalle?idorden=" + idorden;
        }

        // Obtener la orden para notificar
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);
        if (orden == null)
        {
            flash.addFlashAttribute("error", "Orden no encontrada");
            return "redirect:/orden/listar";
        }

        // Construir URL para el mensaje de Telegram
        String urlDetalle = request.getScheme() + "://" + request.getServerName()
                + ":" + request.getServerPort() + request.getContextPath()
                + "/orden/detalle?idorden=" + idorden;

        // Enviar notificación por Telegram
        try
        {
            telegramBotService.enviarNuevaOrden(orden, urlDetalle);
            flash.addFlashAttribute("mensaje", "Notificación enviada al grupo");
        }
        catch (Exception e)
        {
            flash.addFlashAttribute("error", "No se pudo enviar la notificación: " + e.getMessage());
        }

        return "redirect:/orden/detalle?idorden=" + idorden;
    }
    
    /**
     * Lista todas las órdenes del sistema
     * Solo accesible para personal de Central y Administradores
     */
    @GetMapping("/listar")
    public String listarOrdenes(HttpSession session, Model model) 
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
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        // Obtener lista de órdenes
        model.addAttribute("ordenes", ordenDAO.listarOrdenes());
        
        return "ordenes/listar";
    }

    /**
     * Historial de órdenes por cliente
     * Permite buscar por celular o listar todos los clientes
     */
    @GetMapping("/historialCliente")
    public String historialCliente(
            @RequestParam(value = "celular", required = false) String celular,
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
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }

        // Si hay celular, mostrar vista de detalle
        if (celular != null && !celular.trim().isEmpty())
        {
            ClsCliente cliente = clienteDAO.buscarClientePorCelular(celular.trim());
            
            if (cliente == null)
            {
                model.addAttribute("mensaje", "No se encontró cliente con el celular proporcionado.");
                model.addAttribute("clientes", clienteDAO.listarClientes());
                return "ordenes/historial";
            }
            else
            {
                model.addAttribute("cliente", cliente);
                model.addAttribute("ordenes", ordenDAO.listarOrdenesPorCliente(cliente.getIdcliente()));
                return "ordenes/historial_detalle";
            }
        }

        // Sin celular: buscar y mostrar clientes
        model.addAttribute("clientes", clienteDAO.listarClientes());
        return "ordenes/historial";
    }

    /**
     * Muestra el detalle completo de una orden
     * Incluye: información de la orden, cliente, pedidos y repartidores disponibles
     */
    @GetMapping("/detalle")
    public String verDetalle(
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

        // Obtener información de la orden
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);
        ClsCliente cliente = clienteDAO.obtenerClientePorId(orden.getIdcliente());
        List<ClsPedido> pedidos = pedidoDAO.listarPedidosPorOrden(idorden);

        // Agregar atributos al modelo
        model.addAttribute("orden", orden);
        model.addAttribute("cliente", cliente);
        model.addAttribute("pedidos", pedidos);

        return "ordenes/detalle";
    }
    
    //region Asignación de repartidor
    /**
     * Muestra el formulario para asignar un repartidor a la orden.
     */
    @GetMapping("/asignar")
    public String mostrarAsignar(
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

        // Cargar datos de la orden
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);
        model.addAttribute("orden", orden);

        // Lista de repartidores activos para asignar
        model.addAttribute("repartidores", repartidorDAO.listarRepartidoresActivos());

        return "ordenes/asignar";
    }
    
    /**
     * Asigna un repartidor a la orden, actualiza estados y notifica por Telegram.
     */
    @PostMapping("/asignarRepartidor")
    public String asignarRepartidor(
        @RequestParam("idorden") int idorden,
        @RequestParam("idrepartidor") int idrepartidor,
        HttpSession session,
        Model model)
    {
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/usuario/login";
        }

        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol())) {
            model.addAttribute("error", "Acceso denegado.");
            return "error";
        }

        try {
            ClsOrden ordActual = ordenDAO.obtenerOrdenPorId(idorden);

            boolean resultado = (ordActual != null && ordActual.getIdrepartidor() != null)
                ? ordenDAO.reasignarRepartidor(idorden, idrepartidor)
                : ordenDAO.asignarRepartidor(idorden, idrepartidor);

            if (resultado) {
                ClsOrden ord = ordenDAO.obtenerOrdenPorId(idorden);
                String codigo = ord.getCodigoSeguimiento();

                // ⭐ INICIAR TRACKING EN MONGODB
                if (codigo != null && !codigo.trim().isEmpty()) {
                    boolean trackingIniciado = trackingService.iniciarTracking(codigo, idorden, idrepartidor);
                    if (trackingIniciado) {
                    } else {
                    }
                }

                // Notificar al repartidor por Telegram
                try {
                    ClsRepartidor rep = repartidorDAO.obtenerRepartidorPorId(idrepartidor);
                    if (rep != null && rep.getTelegramUserId() != null) {
                        ClsCliente cli = clienteDAO.obtenerClientePorId(ord.getIdcliente());
                        java.util.List<ClsPedido> peds = pedidoDAO.listarPedidosPorOrden(idorden);
                        telegramBotService.enviarAsignacionPrivadoPorUsuario(
                            rep.getTelegramUserId().longValue(), ord, cli, peds);
                    }
                } catch (Exception ignored) {}

                return "redirect:/orden/detalle?idorden=" + idorden;
            } else {
                model.addAttribute("error", "Error al asignar repartidor");
                return "ordenes/asignar";
            }
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error al procesar asignación: " + e.getMessage());
            return "ordenes/asignar";
        }
    }

    
    /**
     * Cancela una orden en estado RECIBIDO y cancela sus pedidos asociados.
     */
    @PostMapping("/cancelar")
    public String cancelarOrden(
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

        // Verificar rol
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado.");
            return "error";
        }

        // Verificar que esté en estado RECIBIDO
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);

        if (!"RECIBIDO".equals(orden.getEstado()))
        {
            model.addAttribute("error", "Solo se pueden cancelar órdenes en estado RECIBIDO (antes de asignar repartidor)");
            return "redirect:/orden/detalle?idorden=" + idorden;
        }

        ordenDAO.cancelarOrdenCompleta(idorden);

        return "redirect:/orden/listar";
    }

    //region Edición de orden
    /**
     * Muestra la pantalla para editar datos del cliente asociado a la orden.
     */
    @GetMapping("/editar")
    public String mostrarEditar(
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

        // Verificar rol
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado.");
            return "error";
        }

        // Validar estado de la orden
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);

        if (!"RECIBIDO".equals(orden.getEstado()))
        {
            model.addAttribute("error", "Solo se pueden editar órdenes en estado RECIBIDO");
            return "redirect:/orden/detalle?idorden=" + idorden;
        }

        // Cargar datos del cliente
        ClsCliente cliente = clienteDAO.obtenerClientePorId(orden.getIdcliente());

        model.addAttribute("orden", orden);
        model.addAttribute("cliente", cliente);

        return "ordenes/editar";
    }

    /**
     * Actualiza los datos del cliente asociado a una orden.
     */
    @PostMapping("/actualizar")
    public String actualizarOrden(
            @RequestParam("idorden") int idorden,
            @RequestParam("nombreCliente") String nombreCliente,
            @RequestParam("celular") String celular,
            HttpSession session,
            Model model)
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");

        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }

        // Cargar orden y cliente
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(idorden);
        ClsCliente cliente = clienteDAO.obtenerClientePorId(orden.getIdcliente());

        // Actualizar datos del cliente
        cliente.setNombres(nombreCliente);
        cliente.setCelular(celular);

        boolean resultado = clienteDAO.actualizarCliente(cliente);

        if (!resultado)
        {
            model.addAttribute("error", "Error al actualizar los datos del cliente");
            model.addAttribute("orden", orden);
            model.addAttribute("cliente", cliente);
            return "ordenes/editar";
        }

        return "redirect:/orden/detalle?idorden=" + idorden;
    }
    //endregion
}
