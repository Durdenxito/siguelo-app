<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Editar Repartidor | GoodFellas</title>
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
                <h5 class="fw-bold m-0 text-dark">Modificar Datos</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                
                <form action="${pageContext.request.contextPath}/repartidores/actualizar" method="post">
                    <input type="hidden" name="idrepartidor" value="${repartidor.idrepartidor}">

                    <div class="row g-4">
                        <div class="col-md-7">
                            <div class="card border-0 shadow-sm rounded-4 h-100">
                                <div class="card-header bg-white p-4 border-bottom-0">
                                    <h6 class="fw-bold m-0 text-primary"><i class="bi bi-person-vcard me-2"></i>Información Personal</h6>
                                </div>
                                <div class="card-body p-4 pt-0">
                                    
                                    <div class="row">
                                        <div class="col-md-6 mb-3">
                                            <label class="form-label fw-bold small text-muted">Nombres</label>
                                            <input type="text" name="nombres" value="${repartidor.nombres}" class="form-control bg-light border-0" required>
                                        </div>
                                        <div class="col-md-6 mb-3">
                                            <label class="form-label fw-bold small text-muted">Apellidos</label>
                                            <input type="text" name="apellidos" value="${repartidor.apellidos}" class="form-control bg-light border-0" required>
                                        </div>
                                    </div>

                                    <div class="mb-3">
                                        <label class="form-label fw-bold small text-muted">DNI</label>
                                        <input type="text" name="dni" value="${repartidor.dni}" class="form-control bg-light border-0" maxlength="8" pattern="[0-9]{8}" required>
                                    </div>

                                    <div class="mb-3">
                                        <label class="form-label fw-bold small text-muted">Celular</label>
                                        <input type="text" name="celular" value="${repartidor.celular}" class="form-control bg-light border-0" maxlength="12" required>
                                    </div>

                                    <div class="mb-4">
                                        <label class="form-label fw-bold small text-muted">Disponibilidad</label>
                                        <select name="estado" class="form-select bg-light border-0">
                                            <option value="DISPONIBLE" ${repartidor.estado == 'DISPONIBLE' ? 'selected' : ''}>🟢 DISPONIBLE</option>
                                            <option value="OCUPADO" ${repartidor.estado == 'OCUPADO' ? 'selected' : ''}>🔴 OCUPADO</option>
                                        </select>
                                    </div>

                                    <c:if test="${not empty error}">
                                        <div class="alert alert-danger small mb-3">${error}</div>
                                    </c:if>

                                    <div class="d-flex gap-2">
                                        <button type="submit" class="btn btn-primary px-4 py-2 rounded-pill fw-bold">Guardar Cambios</button>
                                        <a href="${pageContext.request.contextPath}/repartidores/listar" class="btn btn-light px-4 py-2 rounded-pill border">Cancelar</a>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div class="col-md-5">
                            <div class="card border-0 shadow-sm rounded-4 h-100">
                                <div class="card-header bg-white p-4 border-bottom-0">
                                    <h6 class="fw-bold m-0" style="color: #24A1DE;"><i class="bi bi-telegram me-2"></i>Conexión Telegram</h6>
                                </div>
                                <div class="card-body p-4 pt-0">
                                    
                                    <div class="text-center py-3">
                                        <c:choose>
                                            <c:when test="${repartidor.telegramVinculado == 1}">
                                                <div class="bg-light rounded-circle p-3 d-inline-block mb-3 border border-primary">
                                                    <i class="bi bi-check-circle-fill text-primary fs-1"></i>
                                                </div>
                                                <h5 class="fw-bold text-dark">Cuenta Vinculada</h5>
                                                <p class="text-muted small">Este conductor recibe notificaciones</p>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="bg-light rounded-circle p-3 d-inline-block mb-3">
                                                    <i class="bi bi-slash-circle text-muted fs-1"></i>
                                                </div>
                                                <h5 class="fw-bold text-muted">No Vinculado</h5>
                                                <p class="text-muted small">Esperando contacto al bot</p>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <ul class="list-group list-group-flush rounded-3 border mb-4">
                                        <li class="list-group-item d-flex justify-content-between bg-light">
                                            <span class="small text-muted">Usuario</span>
                                            <span class="fw-bold text-dark">
                                                ${repartidor.telegramUsername != null ? '@'.concat(repartidor.telegramUsername) : '---'}
                                            </span>
                                        </li>
                                        <li class="list-group-item d-flex justify-content-between bg-light">
                                            <span class="small text-muted">Chat ID</span>
                                            <span class="font-monospace small text-dark">
                                                ${repartidor.telegramUserId != null ? repartidor.telegramUserId : '---'}
                                            </span>
                                        </li>
                                    </ul>

                                    <c:if test="${repartidor.telegramVinculado == 1}">
                                        <a href="${pageContext.request.contextPath}/repartidores/desvincularTelegram?idrepartidor=${repartidor.idrepartidor}" 
                                           onclick="return confirm('¿Está seguro de desvincular? Dejará de recibir alertas.')"
                                           class="btn btn-outline-danger w-100 rounded-pill">
                                            <i class="bi bi-link-45deg me-1"></i> Desvincular Cuenta
                                        </a>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                    </div>
                </form>

            </div>
        </main>
    </div>
</body>
</html>