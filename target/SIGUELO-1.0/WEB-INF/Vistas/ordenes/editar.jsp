<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Editar Orden - Sistema GoodFellaz</title>
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/registrar-orden.css">
</head>
<body>

    <div class="dashboard-header">
        <div class="header-left">
            <h1>Editar Orden #${orden.idorden}</h1>
            <p>Sistema de Seguimiento y Gestión de Pedidos</p>
        </div>
        <div class="header-right">
            <div class="user-info">
                <div class="user-name">${sessionScope.usuario.nickname}</div>
                <div class="user-role">${sessionScope.usuario.rol}</div>
            </div>
            <a href="${pageContext.request.contextPath}/usuario/logout" class="btn-logout">Cerrar Sesión</a>
        </div>
    </div>
    
    <div class="dashboard-container">
        
        <div class="page-navigation">
            <a href="${pageContext.request.contextPath}/orden/detalle?idorden=${orden.idorden}" class="btn-back">← Volver al Detalle</a>
        </div>
        
        <c:if test="${not empty error}">
            <div style="background: #FFEBEE; color: #D32F2F; padding: 15px; border-radius: 8px; margin-bottom: 20px;">
                ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/orden/actualizar" method="post" class="form-container">
            
            <input type="hidden" name="idorden" value="${orden.idorden}">
            
            <div class="form-section">
                <h3>Información de la Orden</h3>
                
                <div class="form-group">
                    <label>Código de Seguimiento:</label>
                    <input type="text" value="${orden.codigoSeguimiento}" readonly style="background: #f0f0f0; cursor: not-allowed;">
                    <small>El código de seguimiento no se puede modificar.</small>
                </div>
                
                <div class="form-group">
                    <label>Fecha de Orden:</label>
                    <input type="text" value="<fmt:formatDate value='${orden.fechaOrden}' pattern='dd/MM/yyyy HH:mm' />" readonly style="background: #f0f0f0; cursor: not-allowed;">
                </div>
                
                <div class="form-group">
                    <label>Estado:</label>
                    <input type="text" value="${orden.estado}" readonly style="background: #f0f0f0; cursor: not-allowed;">
                </div>
            </div>
            
            <div class="form-section">
                <h3>Datos del Cliente</h3>
                <p style="color: #666; font-size: 14px; margin-bottom: 20px;">
                    <strong>Nota:</strong> Solo puedes modificar los datos del cliente. Para editar los pedidos, hazlo individualmente desde el detalle de la orden.
                </p>
                
                <div class="form-group">
                    <label for="nombreCliente">Nombre del Cliente:</label>
            <input type="text" id="nombreCliente" name="nombreCliente" value="${cliente.nombres}" required>
                </div>
                
                <div class="form-group">
                    <label for="celular">Celular:</label>
                    <input type="text" id="celular" name="celular" value="${cliente.celular}" maxlength="12" required>
                </div>
            </div>
            
            <div class="form-group">
                <button type="submit" class="btn-action btn-submit">Guardar Cambios</button>
            </div>
        </form>
    </div>
    
</body>
</html>