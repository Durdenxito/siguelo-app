package Servicios;

// Importaciones de Modelo
import Modelo.ClsOrden;
import Modelo.ClsCliente;
import Modelo.ClsPedido;

// Importaciones de Spring Framework
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// Importaciones de Telegram API
import org.telegram.telegrambots.bots.DefaultAbsSender;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

// Importaciones Java
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Collections;
import java.net.URLEncoder;

// Importaciones de DAO
import ModeloDAO.ClsClienteDAO;
import ModeloDAO.ClsPedidoDAO;

/**
 * Servicio para el envío de notificaciones de órdenes y pedidos a través de Telegram
 * Maneja el envío de mensajes al grupo de repartidores y mensajes privados de asignación
 * Utiliza formato Markdown para mejor presentación de los mensajes
 * 
 * @Service para inyección de dependencias por Spring
 */
@Service
public class TelegramBotService 
{
    // Token del bot de Telegram configurado en application.properties
    private final String token;
    
    // ID del chat grupal donde se envían las notificaciones de nuevas órdenes
    private final String chatIdGrupo;
    
    // Sender para enviar mensajes a través de la API de Telegram
    private final DefaultAbsSender sender;
    
    // DAOs para acceso a datos de clientes y pedidos
    @Autowired
    private ClsClienteDAO clienteDAO;
    @Autowired
    private ClsPedidoDAO pedidoDAO;

    /**
     * Constructor del servicio con inyección de dependencias
     * Configura el sender anónimo con el token del bot
     * 
     * @param token Token del bot de Telegram
     * @param chatIdGrupo ID del chat grupal para notificaciones
     */
    public TelegramBotService(
            @Value("${telegram.bot.token}") String token,
            @Value("${telegram.bot.chatIdGrupo}") String chatIdGrupo
    ) 
    {
        this.token = token;
        this.chatIdGrupo = chatIdGrupo;
        
        // Configurar opciones del bot
        DefaultBotOptions options = new DefaultBotOptions();
        
        // Crear sender anónimo que proporciona el token del bot
        this.sender = new DefaultAbsSender(options) 
        {
            @Override
            public String getBotToken() 
            {
                return token;
            }
        };
    }

    /**
     * Envía notificación de nueva orden al grupo de repartidores
     * Incluye información del cliente, pedidos y detalles de la orden
     * 
     * @param orden Objeto con la información de la orden
     * @param cliente Objeto con la información del cliente
     * @param pedidos Lista de pedidos asociados a la orden
     * @param urlDetalle URL de detalle (no se incluye en mensaje grupal por seguridad)
     */
    public void enviarNuevaOrden(ClsOrden orden, ClsCliente cliente, List<ClsPedido> pedidos, String urlDetalle) 
    {
        // Formatear fecha y total de la orden
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String fechaOrden = orden.getFechaOrden() != null ? sdf.format(orden.getFechaOrden()) : "-";
        String totalStr = String.format("%.2f", orden.getTotal() != null ? orden.getTotal() : 0.0);

        // Construir mensaje con formato Markdown
        StringBuilder sb = new StringBuilder();
        sb.append("\uD83D\uDEA8 *Nuevo pedido disponible*\n");
        sb.append("*Fecha:* ").append(fechaOrden).append("\n");
        sb.append("*Total:* S/ ").append(totalStr).append("\n");
        
        if (cliente != null) 
        {
            sb.append("*Cliente:* ").append(safe(cliente.getNombres())).append("\n");
            sb.append("*Celular:* ").append(safe(cliente.getCelular())).append("\n");
        }
        
        sb.append("\n");
        sb.append("*Pedidos:*\n");
        
        if (pedidos != null && !pedidos.isEmpty()) 
        {
            for (int i = 0; i < pedidos.size(); i++) 
            {
                ClsPedido p = pedidos.get(i);
                sb.append(i + 1).append(". ");
                sb.append("_").append(safe(p.getDescripcion())).append("_\n");
                sb.append("   • Recojo: ").append(safe(p.getDireccionRecojo())).append("\n");
                sb.append("   • Entrega: ").append(safe(p.getDireccionEntrega())).append("\n");
            }
        } 
        else 
        {
            sb.append("(sin pedidos)").append("\n");
        }

        // Nota: No incluir URL de detalle en el mensaje grupal por seguridad

        // Configurar y enviar mensaje
        SendMessage msg = new SendMessage();
        msg.setChatId(chatIdGrupo);
        msg.setText(sb.toString());
        msg.setParseMode("Markdown");

        try 
        {
            sender.execute(msg);
        } 
        catch (TelegramApiException e) 
        {
            throw new RuntimeException("Error al enviar mensaje de Telegram", e);
        }
    }

    /**
     * Método de compatibilidad hacia atrás: obtiene datos si no se pasan explícitamente
     * Carga cliente y pedidos desde la base de datos y llama al método principal
     * 
     * @param orden Objeto con la información de la orden
     * @param urlDetalle URL de detalle de la orden
     */
    public void enviarNuevaOrden(ClsOrden orden, String urlDetalle) 
    {
        ClsCliente cliente = null;
        List<ClsPedido> pedidos = Collections.emptyList();
        
        try 
        {
            if (orden != null) 
            {
                cliente = clienteDAO != null ? clienteDAO.obtenerClientePorId(orden.getIdcliente()) : null;
                pedidos = pedidoDAO != null ? pedidoDAO.listarPedidosPorOrden(orden.getIdorden()) : Collections.emptyList();
            }
        } 
        catch (Exception ignored) 
        {
            // Manejar errores de forma silenciosa para no interrumpir el flujo
        }
        
        enviarNuevaOrden(orden, cliente, pedidos, urlDetalle);
    }

    /**
     * Escapa caracteres especiales para evitar conflictos con formato Markdown
     * Reemplaza caracteres que podrían romper el formato Markdown
     * 
     * @param s Texto a procesar
     * @return Texto seguro para Markdown
     */
    private String safe(String s) 
    {
        if (s == null) 
        {
            return "-";
        }
        return s.replace("_", "\\_").replace("*", "\\*").replace("`", "\\`");
    }

    /**
     * Envía detalles de asignación de pedido al repartidor por mensaje privado
     * Incluye información completa del cliente, pedidos y enlaces a Google Maps
     * 
     * @param chatIdDestino ID del chat privado del repartidor
     * @param orden Objeto con la información de la orden asignada
     * @param cliente Objeto con la información del cliente
     * @param pedidos Lista de pedidos asociados a la orden
     */
    public void enviarAsignacionPrivado(String chatIdDestino, ClsOrden orden, ClsCliente cliente, List<ClsPedido> pedidos) 
    {
        // Formatear fecha y total de la orden
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String fechaOrden = orden.getFechaOrden() != null ? sdf.format(orden.getFechaOrden()) : "-";
        String totalStr = String.format("%.2f", orden.getTotal() != null ? orden.getTotal() : 0.0);

        // Construir mensaje detallado con formato Markdown
        StringBuilder sb = new StringBuilder();
        sb.append("\uD83D\uDCE6 *Pedido asignado*\n");
        sb.append("*Fecha:* ").append(fechaOrden).append("\n");
        sb.append("*Total:* S/ ").append(totalStr).append("\n");
        
        if (cliente != null) 
        {
            sb.append("*Cliente:* ").append(safe(cliente.getNombres())).append("\n");
            sb.append("*Celular:* ").append(safe(cliente.getCelular())).append("\n");
        }
        
        sb.append("\n");
        sb.append("*Detalles:*\n");
        
        if (pedidos != null && !pedidos.isEmpty()) 
        {
            for (int i = 0; i < pedidos.size(); i++) 
            {
                ClsPedido p = pedidos.get(i);
                sb.append(i + 1).append(". ");
                sb.append("_").append(safe(p.getDescripcion())).append("_\n");
                sb.append("   • Recojo: ").append(safe(p.getDireccionRecojo())).append("\n");
                sb.append("   • Entrega: ").append(safe(p.getDireccionEntrega())).append("\n");
                sb.append("   • ID Pedido: ").append(p.getIdpedido()).append("\n");
                
                // Enlace directo a Google Maps con origen y destino
                String mapsUrl = buildDirectionsUrl(p.getDireccionRecojo(), p.getDireccionEntrega());
                if (mapsUrl != null) 
                {
                    sb.append("   • Ruta: ").append("[Abrir en Maps](").append(mapsUrl).append(")").append("\n");
                }
            }
        } 
        else 
        {
            sb.append("(sin pedidos)").append("\n");
        }

        // Agregar instrucciones para actualizar estado desde el bot
        sb.append("\n");
        sb.append("Para marcar estado desde el bot:\n");
        sb.append("- RECOGIDO <idpedido>\n");
        sb.append("- ENTREGADO <idpedido>\n");

        // Configurar y enviar mensaje
        SendMessage msg = new SendMessage();
        msg.setChatId(chatIdDestino);
        msg.setText(sb.toString());
        msg.setParseMode("Markdown");

        try 
        {
            sender.execute(msg);
        } 
        catch (TelegramApiException e) 
        {
            throw new RuntimeException("Error al enviar mensaje de Telegram (privado)", e);
        }
    }

    /**
     * Construye un enlace de Google Maps Directions para navegación
     * Genera URL con origen y destino para facilitar la ruta al repartidor
     * 
     * @param origin Dirección de recojo
     * @param destination Dirección de entrega
     * @return URL de Google Maps o null si hay error
     */
    private String buildDirectionsUrl(String origin, String destination) 
    {
        try 
        {
            if (origin == null || destination == null) 
            {
                return null;
            }
            
            // Codificar direcciones para URL
            String o = URLEncoder.encode(origin, "UTF-8");
            String d = URLEncoder.encode(destination, "UTF-8");
            
            return "https://www.google.com/maps/dir/?api=1&origin=" + o + "&destination=" + d + "&travelmode=driving";
        } 
        catch (Exception e) 
        {
            return null;
        }
    }

    /**
     * Envía detalles de asignación al repartidor usando su ID de usuario de Telegram
     * Método de conveniencia que convierte el ID numérico a string
     * 
     * @param telegramUserId ID numérico del usuario de Telegram
     * @param orden Objeto con la información de la orden asignada
     * @param cliente Objeto con la información del cliente
     * @param pedidos Lista de pedidos asociados a la orden
     * @throws IllegalArgumentException si telegramUserId es nulo
     */
    public void enviarAsignacionPrivadoPorUsuario(Long telegramUserId, ClsOrden orden, ClsCliente cliente, List<ClsPedido> pedidos) 
    {
        if (telegramUserId == null) 
        {
            throw new IllegalArgumentException("telegramUserId no puede ser nulo");
        }
        
        enviarAsignacionPrivado(String.valueOf(telegramUserId), orden, cliente, pedidos);
    }
}