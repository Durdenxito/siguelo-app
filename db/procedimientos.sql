DELIMITER //
CREATE PROCEDURE sp_asignar_repartidor(IN p_idorden INT, IN p_idrepartidor INT)
BEGIN
  START TRANSACTION;
  UPDATE tborden
     SET idrepartidor = p_idrepartidor,
         estado = 'EN_PROCESO',
         fecha_asignacion = NOW(),
         fecha_inicio_proceso = IFNULL(fecha_inicio_proceso, NOW())
   WHERE idorden = p_idorden;
  UPDATE tbrepartidor
     SET estado = 'OCUPADO'
   WHERE idrepartidor = p_idrepartidor;
  COMMIT;
END//
DELIMITER ;

DELIMITER //
CREATE PROCEDURE sp_marcar_recogido(IN p_idpedido INT)
BEGIN
  START TRANSACTION;
  UPDATE tbpedido
     SET estado = 'RECOGIDO',
         fecha_recogida = NOW()
   WHERE idpedido = p_idpedido;
  COMMIT;
END//
DELIMITER ;

DELIMITER //
CREATE PROCEDURE sp_marcar_entregado(IN p_idpedido INT)
BEGIN
  DECLARE v_idorden INT;
  DECLARE v_idrepartidor INT;
  START TRANSACTION;
  SELECT idorden INTO v_idorden FROM tbpedido WHERE idpedido = p_idpedido FOR UPDATE;
  UPDATE tbpedido SET estado = 'ENTREGADO', fecha_entrega = NOW() WHERE idpedido = p_idpedido;
  IF (SELECT COUNT(*) FROM tbpedido WHERE idorden = v_idorden AND estado <> 'ENTREGADO') = 0 THEN
    UPDATE tborden SET estado = 'COMPLETADO', fecha_completado = NOW() WHERE idorden = v_idorden;
    SELECT idrepartidor INTO v_idrepartidor FROM tborden WHERE idorden = v_idorden;
    IF v_idrepartidor IS NOT NULL THEN
      UPDATE tbrepartidor SET estado = 'DISPONIBLE' WHERE idrepartidor = v_idrepartidor;
    END IF;
  END IF;
  COMMIT;
END//
DELIMITER ;
DELIMITER //
CREATE PROCEDURE sp_cancelar_orden_completa(IN p_idorden INT)
BEGIN
  START TRANSACTION;
  IF (SELECT estado FROM tborden WHERE idorden = p_idorden) = 'RECIBIDO' THEN
    UPDATE tborden SET estado = 'CANCELADO' WHERE idorden = p_idorden;
    UPDATE tbpedido SET estado = 'CANCELADO' WHERE idorden = p_idorden;
  END IF;
  COMMIT;
END//
DELIMITER ;

DELIMITER //
CREATE PROCEDURE sp_reasignar_repartidor(IN p_idorden INT, IN p_idrepartidor_nuevo INT)
BEGIN
  DECLARE v_rep_anterior INT;
  START TRANSACTION;
  SELECT idrepartidor INTO v_rep_anterior FROM tborden WHERE idorden = p_idorden FOR UPDATE;
  IF v_rep_anterior IS NOT NULL THEN
    UPDATE tbrepartidor SET estado = 'DISPONIBLE' WHERE idrepartidor = v_rep_anterior;
  END IF;
  UPDATE tborden
     SET idrepartidor = p_idrepartidor_nuevo,
         estado = 'EN_PROCESO',
         fecha_asignacion = NOW(),
         fecha_inicio_proceso = IFNULL(fecha_inicio_proceso, NOW())
   WHERE idorden = p_idorden;
  UPDATE tbrepartidor SET estado = 'OCUPADO' WHERE idrepartidor = p_idrepartidor_nuevo;
  COMMIT;
END//
DELIMITER ;

DELIMITER //
CREATE PROCEDURE sp_desvincular_repartidor_de_orden(IN p_idorden INT)
BEGIN
  DECLARE v_rep INT;
  START TRANSACTION;
  SELECT idrepartidor INTO v_rep FROM tborden WHERE idorden = p_idorden FOR UPDATE;
  UPDATE tborden SET idrepartidor = NULL WHERE idorden = p_idorden;
  IF v_rep IS NOT NULL THEN
    UPDATE tbrepartidor SET estado = 'DISPONIBLE' WHERE idrepartidor = v_rep;
  END IF;
  COMMIT;
END//
DELIMITER ;

DELIMITER //
CREATE PROCEDURE sp_resumen_diario_upsert(IN p_fecha DATE)
BEGIN
  DECLARE v_ordenes INT;
  DECLARE v_completadas INT;
  DECLARE v_canceladas INT;
  DECLARE v_ingresos DECIMAL(12,2);
  SELECT COUNT(*),
         SUM(estado='COMPLETADO'),
         SUM(estado='CANCELADO'),
         COALESCE(SUM(CASE WHEN estado='COMPLETADO' THEN total ELSE 0 END),0)
    INTO v_ordenes, v_completadas, v_canceladas, v_ingresos
    FROM tborden WHERE DATE(fecha_orden)=p_fecha;
  INSERT INTO tb_resumen_diario(fecha, ordenes, completadas, canceladas, ingresos)
  VALUES(p_fecha, v_ordenes, v_completadas, v_canceladas, v_ingresos)
  ON DUPLICATE KEY UPDATE
    ordenes=v_ordenes, completadas=v_completadas, canceladas=v_canceladas, ingresos=v_ingresos;
END//
DELIMITER ;