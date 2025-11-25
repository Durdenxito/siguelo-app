<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Intranet | GoodFellas Logistics</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
</head>
<body>

    <div class="bg-sky-gradient"></div>

    <div class="d-flex flex-column min-vh-100">

        <jsp:include page="/WEB-INF/Vistas/includes/header.jsp" />

        <div class="container flex-grow-1 d-flex align-items-center justify-content-center py-5">
            
            <div class="login-card-wrapper fade-in-up">
                
                <div class="text-center mb-4">
                    <div class="login-icon-circle mb-3">
                        <i class="bi bi-person-workspace text-primary fs-2"></i>
                    </div>
                    <h2 class="fw-bold text-dark">Acceso Corporativo</h2>
                    <p class="text-muted">Ingresa tus credenciales para gestionar envíos.</p>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger border-0 rounded-4 shadow-sm d-flex align-items-center mb-4">
                        <i class="bi bi-exclamation-triangle-fill me-2 fs-5"></i>
                        <small class="fw-bold">${error}</small>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/usuario/login" method="post">
                    
                    <div class="mb-3">
                        <label for="nickname" class="form-label ms-3 small fw-bold text-muted">Usuario</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white border-end-0 rounded-start-pill ps-3">
                                <i class="bi bi-person text-primary"></i>
                            </span>
                            <input type="text" id="nickname" name="nickname" 
                                   class="form-control form-control-lg border-start-0 rounded-end-pill ps-0 input-login" 
                                   placeholder="Ej: jsmith" required autofocus>
                        </div>
                    </div>
                    
                    <div class="mb-4">
                        <label for="password" class="form-label ms-3 small fw-bold text-muted">Contraseña</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white border-end-0 rounded-start-pill ps-3">
                                <i class="bi bi-lock text-primary"></i>
                            </span>
                            <input type="password" id="password" name="password" 
                                   class="form-control form-control-lg border-start-0 rounded-end-pill ps-0 input-login" 
                                   placeholder="••••••••" required>
                        </div>
                    </div>
                    
                    <button type="submit" class="btn btn-primary w-100 rounded-pill py-3 fw-bold shadow-sm btn-animate">
                        INGRESAR AL SISTEMA
                    </button>

                </form>

                <div class="text-center mt-4 pt-3 border-top">
                    <a href="${pageContext.request.contextPath}/" class="text-decoration-none small text-muted link-hover">
                        <i class="bi bi-arrow-left me-1"></i> Volver al sitio público
                    </a>
                </div>

            </div>
        </div>

        <jsp:include page="/WEB-INF/Vistas/includes/footer.jsp" />

    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>