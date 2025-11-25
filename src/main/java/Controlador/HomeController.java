package Controlador;

// Importaciones de Spring Framework
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador principal para la página de inicio del sistema SIGUELO
 * Maneja las solicitudes raíz y redirige al módulo de seguimiento
 */
@Controller
public class HomeController 
{
    /**
     * Maneja las solicitudes GET a la raíz del aplicativo
     * Redirige a la vista de seguimiento de pedidos
     * 
     * @return String con el nombre de la vista a renderizar
     */
    @GetMapping("/")
    public String inicio() 
    {
        // Redirigir a la vista de seguimiento de pedidos
        return "seguimiento";
    }

    @GetMapping("/dashboard")
    public String dashboardAlias() {
        return "redirect:/usuario/dashboard";
    }
}
