<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Nuevo Repartidor | GoodFellas</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/dashboard.css">
</head>
<body>

    <div class="admin-wrapper">
        <nav class="sidebar">
            <div class="sidebar-header">
                <a href="#" class="sidebar-brand d-flex align-items-center">
                    <i class="bi bi-send-fill text-primary me-2"></i> GoodFellas
                </a>
            </div>
            <ul class="sidebar-menu">
                <li class="menu-header">Operaciones</li>
                <li><a href="${pageContext.request.contextPath}/repartidores/listar" class="sidebar-link active"><i class="bi bi-scooter"></i> Repartidores</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Alta de Conductor</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                <div class="row justify-content-center">
                    <div class="col-md-8 col-lg-6">
                        <div class="card border-0 shadow-sm rounded-4">
                            <div class="card-header bg-white p-4 border-bottom-0">
                                <h5 class="fw-bold m-0"><i class="bi bi-person-plus text-primary me-2"></i>Registrar Repartidor</h5>
                                <p class="text-muted small m-0">Ingrese los datos para habilitar la vinculación por Telegram</p>
                            </div>
                            
                            <div class="card-body p-4 pt-0">
                                <form action="${pageContext.request.contextPath}/repartidores/registrar" method="post">
                                    
                                    <div class="row">
                                        <div class="col-md-6 mb-3">
                                            <label class="form-label fw-bold small text-muted">Nombres</label>
                                            <input type="text" name="nombres" class="form-control bg-light border-0" required>
                                        </div>
                                        <div class="col-md-6 mb-3">
                                            <label class="form-label fw-bold small text-muted">Apellidos</label>
                                            <input type="text" name="apellidos" class="form-control bg-light border-0" required>
                                        </div>
                                    </div>

                                    <div class="mb-3">
                                        <label class="form-label fw-bold small text-muted">DNI</label>
                                        <input type="text" name="dni" class="form-control bg-light border-0" maxlength="8" pattern="[0-9]{8}" required>
                                    </div>

                                    <div class="mb-4">
                                        <label class="form-label fw-bold small text-muted">Celular</label>
                                        <input type="text" name="celular" class="form-control bg-light border-0" maxlength="12" required>
                                    </div>

                                    <c:if test="${not empty error}">
                                        <div class="alert alert-danger d-flex align-items-center mb-4">
                                            <i class="bi bi-exclamation-triangle-fill me-2"></i>${error}
                                        </div>
                                    </c:if>

                                    <div class="alert alert-info d-flex align-items-start mb-4 small">
                                        <i class="bi bi-telegram fs-5 me-2"></i>
                                        <div>
                                            <strong>Vinculación Automática:</strong><br>
                                            Una vez registrado, el repartidor debe iniciar el bot en Telegram y enviar su contacto. Si el número coincide, se vinculará automáticamente.
                                        </div>
                                    </div>

                                    <div class="d-flex gap-2">
                                        <button type="submit" class="btn btn-primary px-4 py-2 rounded-pill fw-bold flex-grow-1">
                                            Guardar Registro
                                        </button>
                                        <a href="${pageContext.request.contextPath}/repartidores/listar" class="btn btn-light px-4 py-2 rounded-pill border">
                                            Cancelar
                                        </a>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</body>
</html>