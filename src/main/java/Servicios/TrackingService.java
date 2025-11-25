package Servicios;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.core.query.Criteria;
import java.util.Date;
import java.util.Map;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class TrackingService {
    
    private static final Logger logger = LoggerFactory.getLogger(TrackingService.class);
    
    @Autowired
    private MongoTemplate mongo;

    /**
     * Inicializa tracking en MongoDB cuando se asigna repartidor
     */
    public boolean iniciarTracking(String codigo, Integer idorden, Integer idrepartidor) {
        try {
            if (codigo == null || codigo.trim().isEmpty()) {
                logger.error("Código de seguimiento es nulo o vacío");
                return false;
            }
            
            Query q = new Query(Criteria.where("codigo").is(codigo));
            Update u = new Update()
                .set("idorden", idorden)
                .set("idrepartidor", idrepartidor)
                .set("estado", "EN_PROCESO")
                .set("fecha_inicio", new Date())
                .setOnInsert("path", new ArrayList<>());
            
            mongo.upsert(q, u, "tracking");
            logger.info("Tracking iniciado para código: {}", codigo);
            return true;
            
        } catch (Exception e) {
            logger.error("Error al iniciar tracking para código: {}. Error: {}", 
                        codigo, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Upsert de ubicación y estado actual (solo si está EN_PROCESO)
     */
    public boolean updateLocation(String codigo, double lat, double lng, long ts, 
                                   Integer idorden, Integer idrepartidor, String estado) {
        try {
            if (codigo == null || codigo.trim().isEmpty()) {
                logger.error("Código de seguimiento es nulo o vacío");
                return false;
            }
            
            if (idorden == null || idrepartidor == null) {
                logger.warn("idorden o idrepartidor es nulo para código: {}", codigo);
            }
            
            if (estado == null || estado.trim().isEmpty()) {
                estado = "EN_PROCESO";
            }
            
            Query q = new Query(Criteria.where("codigo").is(codigo));
            Update u = new Update()
                .set("idorden", idorden)
                .set("idrepartidor", idrepartidor)
                .set("estado", estado)
                .set("last", Map.of("lat", lat, "lng", lng, "timestamp", new Date(ts)))
                .set("ultima_actualizacion", new Date())
                .push("path").slice(-100).each(Map.of("lat", lat, "lng", lng, "ts", ts));
            
            mongo.upsert(q, u, "tracking");
            logger.info("Tracking actualizado exitosamente para código: {}", codigo);
            return true;
            
        } catch (Exception e) {
            logger.error("Error al actualizar tracking para código: {}. Error: {}", 
                        codigo, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Obtiene documento de tracking por código
     */
    public Map<String, Object> getByCodigo(String codigo) {
        try {
            if (codigo == null || codigo.trim().isEmpty()) {
                logger.error("Código de seguimiento es nulo o vacío");
                return null;
            }
            
            Query q = new Query(Criteria.where("codigo").is(codigo));
            Map<String, Object> result = mongo.findOne(q, Map.class, "tracking");
            
            if (result == null) {
                logger.info("No se encontró tracking para código: {}", codigo);
            } else {
                logger.info("Tracking encontrado para código: {}", codigo);
            }
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error al obtener tracking para código: {}. Error: {}", 
                        codigo, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Finaliza el tracking cuando se completa la orden
     */
    public boolean finalizarTracking(String codigo) {
        try {
            if (codigo == null || codigo.trim().isEmpty()) {
                logger.error("Código de seguimiento es nulo o vacío");
                return false;
            }
            
            Query q = new Query(Criteria.where("codigo").is(codigo));
            Update u = new Update()
                .set("estado", "COMPLETADO")
                .set("fecha_fin", new Date());
            
            mongo.updateFirst(q, u, "tracking");
            logger.info("Tracking finalizado para código: {}", codigo);
            return true;
            
        } catch (Exception e) {
            logger.error("Error al finalizar tracking para código: {}. Error: {}", 
                        codigo, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Valida que el tracking esté activo (EN_PROCESO)
     */
    public boolean trackingActivo(String codigo) {
        try {
            Map<String, Object> track = getByCodigo(codigo);
            if (track == null) {
                return false;
            }
            String estado = (String) track.get("estado");
            return "EN_PROCESO".equals(estado);
        } catch (Exception e) {
            logger.error("Error al validar tracking para código: {}", codigo, e);
            return false;
        }
    }
}