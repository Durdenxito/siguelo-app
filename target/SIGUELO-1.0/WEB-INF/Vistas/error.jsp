<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Error - Sistema GoodFellaz</title>
</head>
<body>
    <h1>Error de Acceso</h1>
    
    <c:if test="${not empty error}">
        <p style="color: red;">${error}</p>
    </c:if>
    
    <c:if test="${empty error}">
        <p>No tienes permisos para acceder a esta página.</p>
    </c:if>
    
    <br>
    <a href="${pageContext.request.contextPath}/usuario/login">Volver al Login</a>
</body>
</html>