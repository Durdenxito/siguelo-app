package Controlador;

import Modelo.ClsCliente;
import Modelo.ClsUsuario;
import ModeloDAO.ClsClienteDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import javax.servlet.http.HttpSession;

/**
 * Controlador para la gestión de clientes
 * Maneja el listado, edición y actualización de información de clientes
 */
@Controller
@RequestMapping({"/cliente", "/clientes"})
public class ControladorCliente 
{
    // ===========================
    // DEPENDENCIAS
    // ===========================
    
    @Autowired
    private ClsClienteDAO clienteDAO;

    /**
     * Lista todos los clientes del sistema
     * Accesible para todos los usuarios autenticados
     */
    @GetMapping("/listar")
    public String listarClientes(Model modelo) 
    {
        // Obtener lista completa de clientes
        modelo.addAttribute("clientes", clienteDAO.listarClientes());
        
        return "clientes/listar";
    }

    /**
     * Muestra el formulario de edición de cliente
     * Solo accesible para personal de Central y Administradores
     */
    @GetMapping("/editar")
    public String editarCliente(
            @RequestParam(value = "idcliente", required = false) Integer idcliente,
            @RequestParam(value = "id", required = false) Integer id,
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

        Integer idResolved = (idcliente != null) ? idcliente : id;
        if (idResolved == null)
        {
            model.addAttribute("error", "Parámetro requerido: idcliente o id");
            return "error";
        }

        ClsCliente cliente = clienteDAO.obtenerClientePorId(idResolved);
        model.addAttribute("cliente", cliente);
        
        return "clientes/editar";
    }

    /**
     * Actualiza la información de un cliente existente
     * Solo accesible para personal de Central y Administradores
     */
    @PostMapping("/actualizar")
    public String actualizarCliente(
            @RequestParam("idcliente") int idcliente,
            @RequestParam("nombres") String nombres,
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
        
        // Verificar rol - Solo CENTRAL y ADMINISTRADOR
        if (!"CENTRAL".equals(usuario.getRol()) && !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado.");
            return "error";
        }

        // Obtener y actualizar cliente
        ClsCliente cliente = clienteDAO.obtenerClientePorId(idcliente);
        cliente.setNombres(nombres);
        cliente.setCelular(celular);

        // Intentar actualizar en base de datos
        boolean esActualizado = clienteDAO.actualizarCliente(cliente);
        if (!esActualizado)
        {
            model.addAttribute("error", "No se pudo actualizar el cliente");
            model.addAttribute("cliente", cliente);
            return "clientes/editar";
        }

        // Redirigir al historial del cliente actualizado
        return "redirect:/orden/historialCliente?celular=" + celular;
    }
}