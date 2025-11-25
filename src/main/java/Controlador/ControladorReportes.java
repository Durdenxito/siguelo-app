package Controlador;

import Modelo.ClsUsuario;
import ModeloDAO.ClsReporteDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Controlador para la gestión de reportes y estadísticas
 * Maneja la visualización y exportación de reportes gerenciales
 * Solo accesible para administradores del sistema
 */
@Controller
@RequestMapping("/reportes")
public class ControladorReportes 
{
    // ===========================
    // DEPENDENCIAS
    // ===========================

    @Autowired
    private ClsReporteDAO reporteDAO;

    /**
     * Método auxiliar para parsear fechas con valor por defecto
     * 
     * @param valor Fecha en formato string
     * @param def Fecha por defecto si el valor es inválido
     * @return Fecha parseada o valor por defecto
     */
    private LocalDate parseOrDefault(String valor, LocalDate def) 
    {
        try 
        {
            if (valor != null && !valor.trim().isEmpty())
            {
                return LocalDate.parse(valor.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            }
        }
        catch (Exception ignored) 
        {
            // Ignorar error y retornar valor por defecto
        }
        return def;
    }

    /**
     * Muestra el dashboard de reportes gerenciales
     * Incluye rendimiento de repartidores, ingresos diarios y KPI mensuales
     * 
     * @param inicioStr Fecha de inicio del período (opcional)
     * @param finStr Fecha de fin del período (opcional)
     * @param session Sesión HTTP para validación
     * @param model Modelo para pasar datos a la vista
     * @return Nombre de la vista a mostrar
     */
    @GetMapping("/gerencia")
    public String vistaGerencia(
            @RequestParam(value = "inicio", required = false) String inicioStr,
            @RequestParam(value = "fin", required = false) String finStr,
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
            model.addAttribute("error", "Acceso denegado. Solo Administrador.");
            return "error";
        }

        // Establecer rango de fechas (por defecto últimos 14 días)
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = parseOrDefault(inicioStr, hoy.minusDays(14));
        LocalDate fin = parseOrDefault(finStr, hoy);

        // Obtener datos de reportes
        List<Map<String, Object>> rendimiento = reporteDAO.rendimientoRepartidorPorRango(inicio, fin);
        List<Map<String, Object>> ingresosDiarios = reporteDAO.ingresosDiariosPorRango(inicio, fin);
        List<Map<String, Object>> kpiMensual = reporteDAO.kpiNegocioMensual(inicio, fin);

        // Pasar datos al modelo
        model.addAttribute("inicio", inicio.toString());
        model.addAttribute("fin", fin.toString());
        model.addAttribute("rendimiento", rendimiento);
        model.addAttribute("ingresosDiarios", ingresosDiarios);
        model.addAttribute("kpiMensual", kpiMensual);

        return "reportes/gerencia";
    }

    /**
     * Exporta reportes gerenciales en formato CSV
     * 
     * @param tipo Tipo de reporte a exportar (rendimiento, ingresos, kpi)
     * @param inicioStr Fecha de inicio del período (opcional)
     * @param finStr Fecha de fin del período (opcional)
     * @param response Respuesta HTTP para configurar el archivo CSV
     * @param session Sesión HTTP para validación
     * @throws IOException Si hay error en la escritura del archivo
     */
    @GetMapping("/gerencia/export")
    public void exportarCSV(
            @RequestParam("tipo") String tipo,
            @RequestParam(value = "inicio", required = false) String inicioStr,
            @RequestParam(value = "fin", required = false) String finStr,
            HttpServletResponse response,
            HttpSession session) throws IOException 
    {
        // Verificar autenticación y rol
        ClsUsuario usuario = (ClsUsuario) session.getAttribute("usuario");
        if (usuario == null || !"ADMINISTRADOR".equals(usuario.getRol()))
        {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado");
            return;
        }

        // Establecer rango de fechas (por defecto últimos 14 días)
        LocalDate hoy = LocalDate.now();
        LocalDate inicio = parseOrDefault(inicioStr, hoy.minusDays(14));
        LocalDate fin = parseOrDefault(finStr, hoy);

        // Configurar respuesta para descarga de archivo CSV
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=report_" + tipo + ".csv");

        // Generar contenido CSV según el tipo de reporte solicitado
        try (PrintWriter out = response.getWriter()) 
        {
            if ("rendimiento".equalsIgnoreCase(tipo))
            {
                // Exportar rendimiento de repartidores
                out.println("Repartidor,Completadas,Canceladas,Ingresos");
                for (Map<String, Object> fila : reporteDAO.rendimientoRepartidorPorRango(inicio, fin))
                {
                    String nombre = String.valueOf(fila.get("nombre"));
                    int comp = ((Number) fila.get("completadas")).intValue();
                    int canc = ((Number) fila.get("canceladas")).intValue();
                    double ing = ((Number) fila.get("ingresos")).doubleValue();
                    out.printf("%s,%d,%d,%.2f\n", nombre.replace(',', ' '), comp, canc, ing);
                }
            }
            else if ("ingresos".equalsIgnoreCase(tipo))
            {
                // Exportar ingresos diarios
                out.println("Fecha,Ingresos");
                for (Map<String, Object> fila : reporteDAO.ingresosDiariosPorRango(inicio, fin))
                {
                    LocalDate fecha = (LocalDate) fila.get("fecha");
                    double ing = ((Number) fila.get("ingresos")).doubleValue();
                    out.printf("%s,%.2f\n", fecha.toString(), ing);
                }
            }
            else if ("kpi".equalsIgnoreCase(tipo))
            {
                // Exportar KPI mensual
                out.println("Mes,Ordenes,Ingresos");
                for (Map<String, Object> fila : reporteDAO.kpiNegocioMensual(inicio, fin))
                {
                    String mes = String.valueOf(fila.get("mes"));
                    int ord = ((Number) fila.get("ordenes")).intValue();
                    double ing = ((Number) fila.get("ingresos")).doubleValue();
                    out.printf("%s,%d,%.2f\n", mes, ord, ing);
                }
            }
            else
            {
                // Tipo de reporte no soportado
                out.println("Tipo de reporte no soportado");
            }
        }
    }
}