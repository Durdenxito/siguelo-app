
package Controlador;

import Modelo.ClsUsuario;
import Modelo.ClsEmpleado;
import Modelo.ClsOrden;
import ModeloDAO.ClsUsuarioDAO;
import ModeloDAO.ClsEmpleadoDAO;
import ModeloDAO.ClsOrdenDAO;
import ModeloDAO.ClsClienteDAO;
import ModeloDAO.ClsRepartidorDAO;
import ModeloDAO.ClsResumenDiarioDAO;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import javax.servlet.http.HttpSession;


@Controller
@RequestMapping("/usuario") // Ruta para acceder al controlador, se hace referencia en el JSP
public class ControladorUsuario 
{
    // ===========================
    // DEPENDENCIAS - DAOs
    // ===========================
    
    @Autowired
    private ClsUsuarioDAO usuarioDAO;

    @Autowired
    private ClsOrdenDAO ordenDAO;

    @Autowired
    private ClsClienteDAO clienteDAO;

    @Autowired
    private ClsRepartidorDAO repartidorDAO;

    @Autowired
    private ClsResumenDiarioDAO resumenDAO;
    
    @Autowired
    private ClsEmpleadoDAO empleadoDAO;

    //Muestra el formulario GET
    @GetMapping("/login")
    public String mostrarLogin() {
        return "login"; // Retorna /WEB-INF/Vistas/login.jsp
    }

    
    // Procesa el login POST - Autenticación de usuarios
    @PostMapping("/login")
    public String procesarLogin(
            @RequestParam("nickname") String nickname,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) 
    {
        // Validar credenciales del usuario
        ClsUsuario usuario = usuarioDAO.validarUsuario(nickname, password);
        
        if (usuario != null)
        {
            // Login exitoso - Crear sesión
            session.setAttribute("usuario", usuario);
            session.setAttribute("rol", usuario.getRol());
            
            return "redirect:/usuario/dashboard"; // Redirige al dashboard
        }
        else
        {
            // Login fallido - Mostrar error
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            
            return "login"; // Vuelve al formulario con mensaje de error
        }
    }
    
    // Método para cerrar sesión
    @GetMapping("/logout")
    public String logout(HttpSession session) 
    {
        // Destruir la sesión actual
        session.invalidate(); 
        
        // Redirigir al formulario de login
        return "redirect:/usuario/login";
    }
    
    // Listar todos los usuarios del sistema
    @GetMapping("/listar")
    public String listarUsuarios(HttpSession session, Model model) 
    {
        // Verificar si hay usuario en sesión
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuarioSesion == null)
        {
            return "redirect:/usuario/login"; // No hay sesión, redirige a login
        }
        
        // Verificar si es ADMINISTRADOR
        if (!"ADMINISTRADOR".equals(usuarioSesion.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error"; // Página de error o dashboard
        }
        
        // Obtener lista de usuarios
        model.addAttribute("usuarios", usuarioDAO.listarUsuarios());
        
        return "usuarios/listar"; // /WEB-INF/views/usuarios/listar.jsp
    }
    
    // Mostrar formulario de registro de nuevo usuario
    @GetMapping("/registro")
    public String mostrarRegistro(HttpSession session, Model model) 
    {
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");

        // Verificar autenticación
        if (usuarioSesion == null)
        {
            return "redirect:/usuario/login";
        }

        // Verificar rol de administrador
        if (!"ADMINISTRADOR".equals(usuarioSesion.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }

        // Listar empleados sin usuario asignado
        List<ClsEmpleado> empleadosSinUsuario = empleadoDAO.listarEmpleados();
        List<ClsEmpleado> empleadosDisponibles = new ArrayList<>();
        
        // Filtrar solo los empleados que NO tienen usuario
        for (ClsEmpleado emp : empleadosSinUsuario) 
        {
            // Verificar si el empleado ya tiene usuario
            if (!tieneUsuario(emp.getIdempleado()))
            {
                empleadosDisponibles.add(emp);
            }
        }

        model.addAttribute("empleadosSinUsuario", empleadosDisponibles);
        return "usuarios/registro";
    }
    
    /**
     * Verifica si un empleado ya tiene un usuario asignado en el sistema
     * 
     * @param idempleado ID del empleado a verificar
     * @return true si el empleado ya tiene usuario, false en caso contrario
     */
    private boolean tieneUsuario(int idempleado) 
    {
        List<ClsUsuario> usuarios = usuarioDAO.listarUsuarios();
        
        // Buscar si algún usuario está asignado a este empleado
        for (ClsUsuario u : usuarios) 
        {
            if (u.getIdempleado() != null && u.getIdempleado() == idempleado)
            {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Registra un nuevo usuario en el sistema
     * Permite registrar usuarios con empleado existente o crear nuevo empleado
     */
    @PostMapping("/registrar")
    public String registrarUsuario(
            @RequestParam("tipoRegistro") String tipoRegistro,
            @RequestParam(value = "idempleado", required = false) Integer idempleadoExistente,
            @RequestParam(value = "nombres", required = false) String nombres,
            @RequestParam(value = "apellidos", required = false) String apellidos,
            @RequestParam(value = "dni", required = false) String dni,
            @RequestParam(value = "celular", required = false) String celular,
            @RequestParam("nickname") String nickname,
            @RequestParam("password") String password,
            @RequestParam("rol") String rol,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación y permisos
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");

        if (usuarioSesion == null)
        {
            return "redirect:/usuario/login";
        }

        if (!"ADMINISTRADOR".equals(usuarioSesion.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }

        int idempleado = 0;

        // Determinar el idempleado según el tipo de registro
        if ("existente".equals(tipoRegistro))
        {
            // Usar empleado existente
            if (idempleadoExistente == null || idempleadoExistente == 0)
            {
                model.addAttribute("error", "Debe seleccionar un empleado.");
                model.addAttribute("empleadosSinUsuario", empleadoDAO.listarEmpleados());
                return "usuarios/registro";
            }
            idempleado = idempleadoExistente;
        }
        else if ("nuevo".equals(tipoRegistro))
        {
            // Registrar nuevo empleado
            ClsEmpleado empleado = new ClsEmpleado();
            empleado.setNombres(nombres);
            empleado.setApellidos(apellidos);
            empleado.setDni(dni);
            empleado.setCelular(celular);

            idempleado = empleadoDAO.registrarEmpleadoConRetorno(empleado);

            if (idempleado == 0)
            {
                model.addAttribute("error", "Error al registrar empleado. Verifique que el DNI no esté duplicado.");
                model.addAttribute("empleadosSinUsuario", empleadoDAO.listarEmpleados());
                return "usuarios/registro";
            }
        }

        // Crear usuario vinculado al empleado
        ClsUsuario nuevoUsuario = new ClsUsuario();
        nuevoUsuario.setNickname(nickname);
        nuevoUsuario.setPassword(password);
        nuevoUsuario.setRol(rol);
        nuevoUsuario.setIdempleado(idempleado);

        // Intentar registrar el usuario en la base de datos
        boolean esRegistrado = usuarioDAO.registrarUsuario(nuevoUsuario);

        if (esRegistrado)
        {
            return "redirect:/usuario/listar";
        }
        else
        {
            model.addAttribute("error", "Error al registrar usuario. El nickname puede estar duplicado.");
            model.addAttribute("empleadosSinUsuario", empleadoDAO.listarEmpleados());
            return "usuarios/registro";
        }
    }
    
    /**
     * Muestra el formulario de edición de usuario
     */
    @GetMapping("/editar")
    public String mostrarEditar(
            @RequestParam("idusuario") int idusuario,
            HttpSession session,
            Model model) 
    {
        // Verificar autenticación
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");

        if (usuarioSesion == null)
        {
            return "redirect:/usuario/login";
        }

        // Verificar permisos de administrador
        if (!"ADMINISTRADOR".equals(usuarioSesion.getRol()))
        {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }

        // Obtener usuario para editar
        ClsUsuario usuario = usuarioDAO.obtenerUsuarioPorId(idusuario);
        model.addAttribute("usuario", usuario);

        return "usuarios/editar";
    }
    
    @PostMapping("/actualizar")
    public String actualizarUsuario(
            @RequestParam("idusuario") int idusuario,
            @RequestParam("nickname") String nickname,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam("rol") String rol,
            HttpSession session,
            Model model) {
        
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuarioSesion == null) {
            return "redirect:/usuario/login";
        }
        
        if (!"ADMINISTRADOR".equals(usuarioSesion.getRol())) {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }
        
        ClsUsuario usuario = new ClsUsuario();
        usuario.setIdusuario(idusuario);
        usuario.setNickname(nickname);
        boolean cambiarPassword = password != null && !password.trim().isEmpty();
        if (cambiarPassword) {
            usuario.setPassword(password);
        }
        usuario.setRol(rol);
        
        boolean esActualizado = cambiarPassword 
                ? usuarioDAO.actualizarUsuario(usuario)
                : usuarioDAO.actualizarUsuarioSinPassword(usuario);
        
        if (esActualizado) {
            return "redirect:/usuario/listar";
        } else {
            model.addAttribute("error", "Error al actualizar usuario");
            return "usuarios/editar";
        }
    }
    
    @GetMapping("/eliminar")
    public String eliminarUsuario(
            @RequestParam("idusuario") int idusuario,
            HttpSession session,
            Model model) {
        
        ClsUsuario usuarioSesion = (ClsUsuario) session.getAttribute("usuario");
        
        if (usuarioSesion == null) {
            return "redirect:/usuario/login";
        }
        
        if (!"ADMINISTRADOR".equals(usuarioSesion.getRol())) {
            model.addAttribute("error", "Acceso denegado. Solo administradores.");
            return "error";
        }
        
        usuarioDAO.eliminarUsuario(idusuario);
        return "redirect:/usuario/listar";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");

        if (usuario == null) {
            return "redirect:/usuario/login";
        }

        // Obtener estadísticas
        int totalOrdenes = ordenDAO.contarTotalOrdenes();
        int ordenesRecibidas = ordenDAO.contarOrdenesPorEstado("RECIBIDO");
        int ordenesEnProceso = ordenDAO.contarOrdenesPorEstado("EN_PROCESO");
        int ordenesCompletadas = ordenDAO.contarOrdenesPorEstado("COMPLETADO");
        int ordenesCanceladas = ordenDAO.contarOrdenesPorEstado("CANCELADO");

        int totalClientes = clienteDAO.contarTotalClientes();
        int repartidoresActivos = repartidorDAO.contarRepartidoresActivos();
        int repartidoresDisponibles = repartidorDAO.contarRepartidoresPorEstado("DISPONIBLE");
        int repartidoresOcupados = repartidorDAO.contarRepartidoresPorEstado("OCUPADO");

        double ingresosTotales = ordenDAO.calcularIngresosTotales();

        // RF-008: métricas del día y persistencia en resumen diario
        java.time.LocalDate hoy = java.time.LocalDate.now();
        int ordenesDelDia = ordenDAO.contarOrdenesPorDia(hoy);
        int completadasHoy = ordenDAO.contarOrdenesPorDiaYEstado(hoy, "COMPLETADO");
        int canceladasHoy = ordenDAO.contarOrdenesPorDiaYEstado(hoy, "CANCELADO");
        double ingresosDelDia = ordenDAO.calcularIngresosPorDia(hoy);
        // Guardar/actualizar resumen de hoy con desgloses
        resumenDAO.guardarOActualizar(hoy, ordenesDelDia, ingresosDelDia, completadasHoy, canceladasHoy);
        String fechaHoy = hoy.toString();

        // Últimas 5 órdenes
        List<ClsOrden> ultimasOrdenes = ordenDAO.obtenerUltimasOrdenes(5);

        // Pasar datos al modelo
        model.addAttribute("totalOrdenes", totalOrdenes);
        model.addAttribute("ordenesRecibidas", ordenesRecibidas);
        model.addAttribute("ordenesEnProceso", ordenesEnProceso);
        model.addAttribute("ordenesCompletadas", ordenesCompletadas);
        model.addAttribute("ordenesCanceladas", ordenesCanceladas);
        model.addAttribute("totalClientes", totalClientes);
        model.addAttribute("repartidoresActivos", repartidoresActivos);
        model.addAttribute("repartidoresDisponibles", repartidoresDisponibles);
        model.addAttribute("repartidoresOcupados", repartidoresOcupados);
        model.addAttribute("ingresosTotales", ingresosTotales);
        model.addAttribute("ordenesDelDia", ordenesDelDia);
        model.addAttribute("completadasHoy", completadasHoy);
        model.addAttribute("canceladasHoy", canceladasHoy);
        model.addAttribute("ingresosDelDia", ingresosDelDia);
        model.addAttribute("fechaHoy", fechaHoy);
        model.addAttribute("ultimasOrdenes", ultimasOrdenes);

        model.addAttribute("usuario", usuario);
        return "dashboard";
    }

}
