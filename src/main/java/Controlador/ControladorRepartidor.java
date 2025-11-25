package Controlador;

// Importaciones de Modelo y DAO
import Modelo.ClsUsuario;
import Modelo.ClsRepartidor;
import ModeloDAO.ClsRepartidorDAO;

// Importaciones de Spring Framework
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Importaciones Java
import javax.servlet.http.HttpSession;

/**
 * Controlador para la gestión de repartidores del sistema SIGUELO
 * Maneja el registro, edición, actualización de estado y desvinculación de Telegram
 * Solo accesible para usuarios con rol CENTRAL o ADMINISTRADOR
 */
@Controller
@RequestMapping("/repartidores")
public class ControladorRepartidor 
{
    // DAO para operaciones de repartidores
    @Autowired
    private ClsRepartidorDAO repartidorDAO;
    
    /**
     * Lista todos los repartidores del sistema
     * Solo accesible para personal de Central y Administradores
     * 
     * @param session Sesión HTTP para verificar autenticación
     * @param model Modelo para pasar datos a la vista
     * @return String con la vista a renderizar
     */
    @GetMapping("/listar")
    public String listarRepartidores(HttpSession session, Model model) 
    {
        // Verificar autenticación del usuario
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null) 
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR tienen acceso
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol())) 
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        // Obtener lista de repartidores y agregar al modelo
        model.addAttribute("repartidores", repartidorDAO.listarRepartidores());
        return "repartidores/listar";
    }
    
    /**
     * Muestra el formulario de registro de nuevos repartidores
     * Solo accesible para personal de Central y Administradores
     * 
     * @param session Sesión HTTP para verificar autenticación
     * @param model Modelo para pasar datos a la vista
     * @return String con la vista a renderizar
     */
    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession session, Model model) 
    {
        // Verificar autenticación del usuario
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null) 
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR tienen acceso
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol())) 
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        return "repartidores/registro";
    }
    
    /**
     * Registra un nuevo repartidor en el sistema
     * Solo accesible para personal de Central y Administradores
     * 
     * @param nombres Nombres del repartidor
     * @param apellidos Apellidos del repartidor
     * @param dni Documento de identidad del repartidor
     * @param celular Número de celular del repartidor
     * @param session Sesión HTTP para verificar autenticación
     * @param model Modelo para pasar datos a la vista
     * @return String con la vista a renderizar o redirección
     */
    @PostMapping("/registrar")
    public String registrarRepartidor(
            @RequestParam("nombres") String nombres,
            @RequestParam("apellidos") String apellidos,
            @RequestParam("dni") String dni,
            @RequestParam("celular") String celular,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación del usuario
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null) 
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR tienen acceso
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol())) 
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        // Crear objeto repartidor con los datos proporcionados
        ClsRepartidor repartidor = new ClsRepartidor();
        repartidor.setNombres(nombres);
        repartidor.setApellidos(apellidos);
        repartidor.setDni(dni);
        repartidor.setCelular(celular);
        repartidor.setEstado("DISPONIBLE"); // Estado por defecto al registrar
        
        // Intentar registrar el repartidor en base de datos
        boolean esRegistrado = repartidorDAO.registrarRepartidor(repartidor);
        
        if (esRegistrado) 
        {
            return "redirect:/repartidores/listar";
        }
        else 
        {
            model.addAttribute("error", "Error al registrar repartidor");
            return "repartidores/registro";
        }
    }
    
    /**
     * Muestra el formulario de edición de repartidor
     * Solo accesible para personal de Central y Administradores
     * 
     * @param idrepartidor ID del repartidor a editar
     * @param session Sesión HTTP para verificar autenticación
     * @param model Modelo para pasar datos a la vista
     * @return String con la vista a renderizar
     */
    @GetMapping("/editar")
    public String mostrarEditar(
            @RequestParam("idrepartidor") int idrepartidor,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación del usuario
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR tienen acceso
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        // Obtener información del repartidor y agregar al modelo
        ClsRepartidor repartidor = repartidorDAO.obtenerRepartidorPorId(idrepartidor);
        model.addAttribute("repartidor", repartidor);
        
        return "repartidores/editar";
    }
    
    /**
     * Actualiza la información de un repartidor existente
     * Solo accesible para personal de Central y Administradores
     * 
     * @param idrepartidor ID del repartidor a actualizar
     * @param nombres Nombres actualizados del repartidor
     * @param apellidos Apellidos actualizados del repartidor
     * @param dni Documento de identidad actualizado
     * @param celular Número de celular actualizado
     * @param estado Nuevo estado del repartidor
     * @param session Sesión HTTP para verificar autenticación
     * @param model Modelo para pasar datos a la vista
     * @return String con redirección o vista de error
     */
    @PostMapping("/actualizar")
    public String actualizarRepartidor(
            @RequestParam("idrepartidor") int idrepartidor,
            @RequestParam("nombres") String nombres,
            @RequestParam("apellidos") String apellidos,
            @RequestParam("dni") String dni,
            @RequestParam("celular") String celular,
            @RequestParam("estado") String estado,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación del usuario
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR tienen acceso
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        // Crear repartidor con datos actualizados
        ClsRepartidor repartidor = new ClsRepartidor();
        repartidor.setIdrepartidor(idrepartidor);
        repartidor.setNombres(nombres);
        repartidor.setApellidos(apellidos);
        repartidor.setDni(dni);
        repartidor.setCelular(celular);
        repartidor.setEstado(estado);
        
        // Intentar actualizar en base de datos
        boolean esActualizado = repartidorDAO.actualizarRepartidor(repartidor);
        
        if (esActualizado)
        {
            return "redirect:/repartidores/listar";
        }
        else
        {
            model.addAttribute("error", "Error al actualizar repartidor");
            return "repartidores/editar";
        }
    }
    
    /**
     * Cambia el estado de un repartidor (DISPONIBLE/NO DISPONIBLE)
     * Solo accesible para personal de Central y Administradores
     * 
     * @param idrepartidor ID del repartidor
     * @param estado Nuevo estado a asignar
     * @param session Sesión HTTP para verificar autenticación
     * @param model Modelo para pasar datos a la vista
     * @return String con redirección a la lista
     */
    @GetMapping("/cambiarEstado")
    public String cambiarEstado(
            @RequestParam("idrepartidor") int idrepartidor,
            @RequestParam("estado") String estado,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación del usuario
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR tienen acceso
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        // Actualizar estado del repartidor en base de datos
        repartidorDAO.cambiarEstadoRepartidor(idrepartidor, estado);
        
        return "redirect:/repartidores/listar";
    }
    
    /**
     * Desvincula la cuenta de Telegram de un repartidor
     * Solo accesible para personal de Central y Administradores
     * 
     * @param idrepartidor ID del repartidor
     * @param session Sesión HTTP para verificar autenticación
     * @param model Modelo para pasar datos a la vista
     * @return String con redirección al formulario de edición
     */
    @GetMapping("/desvincularTelegram")
    public String desvincularTelegram(
            @RequestParam("idrepartidor") int idrepartidor,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación del usuario
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR tienen acceso
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo personal de Central.");
            return "error";
        }
        
        // Intentar desvincular Telegram del repartidor
        boolean esDesvinculado = repartidorDAO.desvincularTelegramPorId(idrepartidor);
        
        if (!esDesvinculado)
        {
            model.addAttribute("error", "No se pudo desvincular Telegram para el repartidor.");
        }
        
        // Redirigir de vuelta al formulario de edición
        return "redirect:/repartidores/editar?idrepartidor=" + idrepartidor;
    }
}
