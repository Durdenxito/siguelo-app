
package Controlador;

import Modelo.ClsUsuario;
import Modelo.ClsEmpleado;
import ModeloDAO.ClsEmpleadoDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import javax.servlet.http.HttpSession;

/**
 * Controlador para la gestión de empleados
 * Maneja el registro, edición y actualización de información de empleados
 * Solo accesible para administradores del sistema
 */
@Controller
@RequestMapping({"/empleado", "/empleados"})
public class ControladorEmpleado 
{
    // ===========================
    // DEPENDENCIAS
    // ===========================

    @Autowired
    private ClsEmpleadoDAO empleadoDAO;
    
    /**
     * Lista todos los empleados del sistema
     * Solo accesible para administradores
     */
    @GetMapping("/listar")
    public String listarEmpleados(HttpSession session, Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo ADMINISTRADOR
        if (!"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }
        
        // Obtener lista completa de empleados
        model.addAttribute("empleados", empleadoDAO.listarEmpleados());
        
        return "empleados/listar";
    }
    
    /**
     * Muestra el formulario de registro de nuevo empleado
     * Solo accesible para administradores
     */
    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession session, Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo ADMINISTRADOR
        if (!"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }
        
        return "empleados/registro";
    }
    
    /**
     * Registra un nuevo empleado en el sistema
     * Solo accesible para administradores
     */
    @PostMapping("/registrar")
    public String registrarEmpleado(
            @RequestParam("nombres") String nombres,
            @RequestParam("apellidos") String apellidos,
            @RequestParam("dni") String dni,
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
        
        // Verificar rol - Solo ADMINISTRADOR
        if (!"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }
        
        // Crear nuevo empleado con datos del formulario
        ClsEmpleado empleado = new ClsEmpleado();
        empleado.setNombres(nombres);
        empleado.setApellidos(apellidos);
        empleado.setDni(dni);
        empleado.setCelular(celular);
        
        // Intentar registrar en base de datos
        boolean esRegistrado = empleadoDAO.registrarEmpleado(empleado);
        
        if (esRegistrado)
        {
            return "redirect:/empleados/listar";
        }
        else
        {
            model.addAttribute("error", "Error al registrar empleado. Verifique que el DNI no esté duplicado.");
            return "empleados/registro";
        }
    }
    
    /**
     * Muestra el formulario de edición de empleado
     * Solo accesible para administradores
     */
    @GetMapping("/editar")
    public String mostrarEditar(
            @RequestParam("idempleado") int idempleado,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuario == null)
        {
            return "redirect:/usuario/login";
        }
        
        // Verificar rol - Solo ADMINISTRADOR
        if (!"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }
        
        // Obtener información del empleado
        ClsEmpleado empleado = empleadoDAO.obtenerEmpleadoPorId(idempleado);
        model.addAttribute("empleado", empleado);
        
        return "empleados/editar";
    }
    
    /**
     * Actualiza la información de un empleado existente
     * Solo accesible para administradores
     */
    @PostMapping("/actualizar")
    public String actualizarEmpleado(
            @RequestParam("idempleado") int idempleado,
            @RequestParam("nombres") String nombres,
            @RequestParam("apellidos") String apellidos,
            @RequestParam("dni") String dni,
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
        
        // Verificar rol - Solo ADMINISTRADOR
        if (!"ADMINISTRADOR".equals(usuario.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }
        
        // Crear empleado con datos actualizados
        ClsEmpleado empleado = new ClsEmpleado();
        empleado.setIdempleado(idempleado);
        empleado.setNombres(nombres);
        empleado.setApellidos(apellidos);
        empleado.setDni(dni);
        empleado.setCelular(celular);
        
        // Intentar actualizar en base de datos
        boolean esActualizado = empleadoDAO.actualizarEmpleado(empleado);
        
        if (esActualizado)
        {
            return "redirect:/empleados/listar";
        }
        else
        {
            model.addAttribute("error", "Error al actualizar empleado");
            return "empleados/editar";
        }
    }
}
