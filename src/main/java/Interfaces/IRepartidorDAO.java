package Interfaces;

import Modelo.ClsRepartidor;
import java.util.List;


public interface IRepartidorDAO {
     public boolean registrarRepartidor(ClsRepartidor repartidor);
     public List<ClsRepartidor> listarRepartidores();
     public List<ClsRepartidor> listarRepartidoresActivos();
     public ClsRepartidor obtenerRepartidorPorId(int idrepartidor);
     public boolean actualizarRepartidor(ClsRepartidor repartidor);
     public boolean cambiarEstadoRepartidor(int idrepartidor, String estado);
     // Métodos para integración con Telegram
     public ClsRepartidor obtenerRepartidorPorTelegramUserId(long telegramUserId);
     public ClsRepartidor buscarRepartidorPorCelular(String celular);
     public boolean vincularTelegramPorCelular(String celular, Long telegramUserId, String telegramUsername);
     public boolean desvincularTelegramPorId(int idrepartidor);
     // Conteos por estado
     public int contarRepartidoresActivos();
     public int contarRepartidoresPorEstado(String estado);
}
