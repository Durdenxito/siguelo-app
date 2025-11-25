package Servicios;

// Importaciones de Modelo y DAO
import ModeloDAO.ClsRepartidorDAO;
import ModeloDAO.ClsPedidoDAO;
import ModeloDAO.ClsOrdenDAO;
import Modelo.ClsPedido;
import Modelo.ClsOrden;

// Importaciones de Spring Framework
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// Importaciones de Telegram API
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Contact;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

// Importaciones Java
import java.util.ArrayList;
import java.util.List;

/**
 * Bot de Telegram para la vinculación de repartidores y actualización de estados de pedidos
 * Extiende TelegramLongPollingBot para recibir mensajes de Telegram
 * Maneja comandos: /start, RECOGIDO <id>, ENTREGADO <id>
 * Permite vincular repartidores mediante el envío de contactos
 * 
 * @Component para inyección automática por Spring
 */
@Component
public class TelegramLinkBot extends TelegramLongPollingBot 
{
    // Token y nombre de usuario del bot configurados en application.properties
    private final String token;
    private final String username;

    // DAOs para acceso a datos de repartidores, pedidos y órdenes
    @Autowired
    private ClsRepartidorDAO repartidorDAO;
    @Autowired
    private ClsPedidoDAO pedidoDAO;
    @Autowired
    private ClsOrdenDAO ordenDAO;

    /**
     * Constructor del bot con inyección de dependencias
     * 
     * @param token Token del bot de Telegram
     * @param username Nombre de usuario del bot (por defecto: SIGUELO_BOT)
     */
    public TelegramLinkBot(
            @Value("${telegram.bot.token}") String token,
            @Value("${telegram.bot.username:SIGUELO_BOT}") String username
    ) 
    {
        this.token = token;
        this.username = username;
    }

    /**
     * Retorna el token de autenticación del bot
     * 
     * @return String con el token del bot
     */
    @Override
    public String getBotToken() 
    {
        return token;
    }

    /**
     * Retorna el nombre de usuario del bot
     * 
     * @return String con el username del bot
     */
    @Override
    public String getBotUsername() 
    {
        return username;
    }

    /**
     * Método principal que procesa los mensajes recibidos de Telegram
     * Maneja comandos de texto y vinculación por contacto
     * 
     * @param update Objeto con la información del mensaje recibido
     */
    @Override
    public void onUpdateReceived(Update update) 
    {
        // Validar que el mensaje exista
        if (update == null || !update.hasMessage()) 
        {
            return;
        }
        
        Message msg = update.getMessage();

        // Procesar mensajes de texto
        if (msg.hasText()) 
        {
            String text = msg.getText().trim();
            
            // Comando /start - Mensaje de bienvenida
            if ("/start".equalsIgnoreCase(text)) 
            {
                String welcome = "Hola! Para vincular tu cuenta, envía tu contacto desde Telegram (Adjuntar Contacto).";
                sendText(msg.getChatId().toString(), welcome);
                return;
            }
            
            // Manejo de comandos de estado: RECOGIDO / ENTREGADO
            try 
            {
                manejarComandoEstado(msg, text);
            } 
            catch (Exception e) 
            {
                // No exponer detalles técnicos, dar respuesta amable al usuario
                sendText(msg.getChatId().toString(), "⚠️ No se pudo procesar tu mensaje. Usa 'RECOGIDO <idpedido>' o 'ENTREGADO <idpedido>'.");
            }
        }

        // Procesar vinculación por envío de contacto
        if (msg.hasContact()) 
        {
            procesarVinculacionPorContacto(msg);
        }
    }

    /**
     * Procesa la vinculación de un repartidor mediante el envío de su contacto
     * Valida el número de celular y vincula el ID de Telegram al repartidor
     * 
     * @param msg Mensaje de Telegram que contiene el contacto
     */
    private void procesarVinculacionPorContacto(Message msg) 
    {
        Contact c = msg.getContact();
        String rawPhone = c.getPhoneNumber();
        
        // Obtener ID de usuario de Telegram
        Long tgUserId = null;
        try 
        {
            // userId puede ser null si el contacto no es usuario de Telegram
            if (c.getUserId() != null) 
            {
                tgUserId = Long.valueOf(c.getUserId());
            } 
            else if (msg.getFrom() != null && msg.getFrom().getId() != null) 
            {
                tgUserId = Long.valueOf(msg.getFrom().getId());
            }
        } 
        catch (Exception ignored) 
        {
            // Manejar error de conversión sin interrumpir el flujo
        }

        // Obtener username de Telegram si existe
        String tgUsername = (msg.getFrom() != null) ? msg.getFrom().getUserName() : null;

        // Normalizar número de celular para búsqueda
        List<String> candidates = normalizeCandidates(rawPhone);
        
        // Intentar vincular con cada variante del número
        boolean esVinculado = false;
        for (String cand : candidates) 
        {
            try 
            {
                if (repartidorDAO.vincularTelegramPorCelular(cand, tgUserId, tgUsername)) 
                {
                    esVinculado = true;
                    break;
                }
            } 
            catch (Exception ignored) 
            {
                // Continuar con el siguiente candidato si falla
            }
        }

        // Enviar respuesta según resultado de vinculación
        if (esVinculado) 
        {
            sendText(msg.getChatId().toString(), "✅ Vinculación exitosa. Ya podemos enviarte notificaciones.");
        } 
        else 
        {
            sendText(msg.getChatId().toString(), "⚠️ No encontramos tu número en el sistema. Verifica que tu celular esté registrado correctamente y vuelve a enviar tu contacto.");
        }
    }

    /**
     * Maneja los comandos de actualización de estado de pedidos
     * Procesa comandos: RECOGIDO <idpedido> y ENTREGADO <idpedido>
     * 
     * @param msg Mensaje de Telegram con el comando
     * @param text Texto del mensaje que contiene el comando
     */
    private void manejarComandoEstado(Message msg, String text) 
    {
        if (text == null || text.isEmpty()) 
        {
            return;
        }

        // Parsear comando y extraer partes
        String lower = text.trim().toLowerCase();
        boolean esRecogido = false;
        boolean esEntregado = false;
        String[] parts = lower.split("\\s+");
        
        if (parts.length == 2) 
        {
            if ("/recogido".equals(parts[0]) || "recogido".equals(parts[0])) 
            {
                esRecogido = true;
            } 
            else if ("/entregado".equals(parts[0]) || "entregado".equals(parts[0])) 
            {
                esEntregado = true;
            }
        }

        // También soportar formato en mayúsculas sin slash
        if (!esRecogido && !esEntregado) 
        {
            String[] partsRaw = text.trim().split("\\s+");
            if (partsRaw.length == 2) 
            {
                if ("RECOGIDO".equalsIgnoreCase(partsRaw[0])) 
                {
                    esRecogido = true;
                }
                if ("ENTREGADO".equalsIgnoreCase(partsRaw[0])) 
                {
                    esEntregado = true;
                }
                parts = new String[]{partsRaw[0].toLowerCase(), partsRaw[1].toLowerCase()};
            }
        }

        // Validar que sea un comando soportado
        if (!esRecogido && !esEntregado) 
        {
            return; // no es comando soportado
        }

        // Extraer ID del pedido
        int idpedido;
        try 
        {
            idpedido = Integer.parseInt(parts[1]);
        } 
        catch (Exception ex) 
        {
            sendText(msg.getChatId().toString(), "⚠️ Formato inválido. Usa 'RECOGIDO <idpedido>' o 'ENTREGADO <idpedido>'.");
            return;
        }

        // Obtener ID de usuario de Telegram
        Long tgUserId = null;
        try 
        { 
            tgUserId = msg.getFrom() != null && msg.getFrom().getId() != null ? Long.valueOf(msg.getFrom().getId()) : null; 
        } 
        catch (Exception ignored) 
        {}
        
        if (tgUserId == null) 
        {
            sendText(msg.getChatId().toString(), "⚠️ No pudimos identificar tu usuario de Telegram.");
            return;
        }

        // Validar que el repartidor esté vinculado
        Modelo.ClsRepartidor repartidor = repartidorDAO.obtenerRepartidorPorTelegramUserId(tgUserId);
        if (repartidor == null || repartidor.getIdrepartidor() <= 0) 
        {
            sendText(msg.getChatId().toString(), "⚠️ No estás vinculado. Envía tu contacto para vincularte.");
            return;
        }

        // Cargar pedido y orden asociada
        ClsPedido pedido = pedidoDAO.obtenerPedidoPorId(idpedido);
        if (pedido == null) 
        {
            sendText(msg.getChatId().toString(), "❌ Pedido " + idpedido + " no encontrado.");
            return;
        }
        
        ClsOrden orden = ordenDAO.obtenerOrdenPorId(pedido.getIdorden());
        if (orden == null) 
        {
            sendText(msg.getChatId().toString(), "❌ Orden asociada no encontrada.");
            return;
        }
        
        // Validar que la orden esté asignada al repartidor
        if (orden.getIdrepartidor() == null || !orden.getIdrepartidor().equals(repartidor.getIdrepartidor())) 
        {
            sendText(msg.getChatId().toString(), "⛔ Esta orden no está asignada a ti.");
            return;
        }
        
        // Validar estado de la orden
        if (!"EN_PROCESO".equals(orden.getEstado())) 
        {
            sendText(msg.getChatId().toString(), "⏳ Solo se puede actualizar pedidos de órdenes EN PROCESO.");
            return;
        }

        // Ejecutar actualización según el comando recibido
        if (esRecogido) 
        {
            // Actualizar pedido como RECOGIDO
            pedido.setEstado("RECOGIDO");
            pedido.setFechaRecogida(new java.sql.Timestamp(System.currentTimeMillis()));
            boolean esActualizado = pedidoDAO.actualizarPedido(pedido);
            
            if (esActualizado) 
            {
                sendText(msg.getChatId().toString(), "✅ Pedido " + idpedido + " marcado como RECOGIDO.");
            } 
            else 
            {
                sendText(msg.getChatId().toString(), "❌ No se pudo marcar el pedido como RECOGIDO.");
            }
        } 
        else if (esEntregado) 
        {
            // Actualizar pedido como ENTREGADO
            pedido.setEstado("ENTREGADO");
            pedido.setFechaEntrega(new java.sql.Timestamp(System.currentTimeMillis()));
            boolean esActualizado = pedidoDAO.actualizarPedido(pedido);
            
            if (!esActualizado) 
            {
                sendText(msg.getChatId().toString(), "❌ No se pudo marcar el pedido como ENTREGADO.");
                return;
            }
            
            // Si todos los pedidos están entregados, cerrar la orden
            try 
            {
                boolean esTodosEntregados = pedidoDAO.todosPedidosEntregados(orden.getIdorden());
                if (esTodosEntregados) 
                {
                    // Completar orden y liberar repartidor
                    ordenDAO.cambiarEstadoOrden(orden.getIdorden(), "COMPLETADO");
                    try 
                    { 
                        repartidorDAO.cambiarEstadoRepartidor(repartidor.getIdrepartidor(), "DISPONIBLE"); 
                    } 
                    catch (Exception ignored) 
                    {
                        // Error al cambiar estado del repartidor, continuar
                    }
                    sendText(msg.getChatId().toString(), "🏁 Todos los pedidos entregados. Orden " + orden.getIdorden() + " COMPLETADA.");
                } 
                else 
                {
                    sendText(msg.getChatId().toString(), "✅ Pedido " + idpedido + " marcado como ENTREGADO.");
                }
            } 
            catch (Exception e) 
            {
                // En caso de error, solo confirmar el pedido entregado
                sendText(msg.getChatId().toString(), "✅ Pedido " + idpedido + " marcado como ENTREGADO.");
            }
        }
    }

    /**
     * Envía un mensaje de texto a un chat de Telegram
     * Maneja errores de forma segura para evitar que el bot se detenga
     * 
     * @param chatId ID del chat de Telegram
     * @param text Mensaje de texto a enviar
     */
    private void sendText(String chatId, String text) 
    {
        try 
        {
            SendMessage m = new SendMessage(chatId, text);
            execute(m);
        } 
        catch (TelegramApiException e) 
        {
        }
    }

    /**
     * Normaliza números de celular para búsqueda flexible
     * Genera varias variantes del número para coincidir con formatos almacenados
     * 
     * @param phone Número de teléfono a normalizar
     * @return Lista de variantes del número para búsqueda
     */
    private List<String> normalizeCandidates(String phone) 
    {
        List<String> list = new ArrayList<>();
        
        if (phone == null) 
        {
            return list;
        }
        
        // Extraer solo dígitos
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) 
        {
            return list;
        }

        // Original tal cual (con prefijo 51 si existe)
        list.add(digits);

        // Sin prefijo +51 si existe (para números locales)
        if (digits.startsWith("51") && digits.length() > 2) 
        {
            list.add(digits.substring(2));
        }

        // Si viene sin 51 y parece número local (9 dígitos), probar con 51+local
        if (!digits.startsWith("51") && digits.length() == 9) 
        {
            list.add("51" + digits);
        }

        return list;
    }
}