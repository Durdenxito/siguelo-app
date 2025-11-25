package Servicios;

// Importaciones de Spring Framework
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

// Importaciones de Telegram API
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import org.telegram.telegrambots.meta.generics.BotSession;

// Importaciones Java
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

/**
 * Configuración de Spring para el registro y gestión del bot de Telegram
 * Maneja el ciclo de vida del TelegramLinkBot: registro al inicio y detención al cerrar
 * Utiliza anotaciones @PostConstruct y @PreDestroy para gestión automática
 * 
 * @Configuration indica que esta clase contiene configuración de Spring
 */
@Configuration
public class TelegramBotConfig 
{
    // Bot de Telegram que será registrado en la API
    @Autowired
    private TelegramLinkBot telegramLinkBot;

    // Sesión del bot para control de ciclo de vida
    private BotSession botSession;

    /**
     * Registra el bot de Telegram en la API al iniciar la aplicación
     * Se ejecuta automáticamente después de la construcción del bean
     * Maneja errores de forma segura sin interrumpir el inicio de la aplicación
     */
    @PostConstruct
    public void registerBots() 
    {
        try 
        {
            // Crear API de Telegram con sesión por defecto
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            
            // Registrar el bot y obtener la sesión para control posterior
            botSession = api.registerBot(telegramLinkBot);
        } 
        catch (TelegramApiException e) 
        {
            
            // No lanzar excepción para no interrumpir el inicio de la aplicación
        }
    }

    /**
     * Detiene el bot de Telegram al cerrar la aplicación
     * Se ejecuta automáticamente antes de destruir el bean
     * Maneja errores de forma segura durante el apagado
     */
    @PreDestroy
    public void stopBots() 
    {
        try 
        {
            // Verificar si hay una sesión activa
            if (botSession != null) 
            {
                // Detener la sesión del bot
                botSession.stop();
            }
        } 
        catch (Exception e) 
        {
            
            // No lanzar excepción durante el apagado
        }
    }
}