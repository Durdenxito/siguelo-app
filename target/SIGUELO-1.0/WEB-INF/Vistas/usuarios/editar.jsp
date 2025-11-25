<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Editar Usuario | GoodFellas</title>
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
                <li class="menu-header">Administración</li>
                <li><a href="${pageContext.request.contextPath}/usuario/listar" class="sidebar-link active"><i class="bi bi-people-fill"></i> Usuarios</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Actualizar Acceso</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                <div class="row justify-content-center">
                    <div class="col-lg-6">
                        <div class="card border-0 shadow-sm rounded-4">
                            <div class="card-header bg-white p-4 border-bottom-0">
                                <h5 class="fw-bold m-0"><i class="bi bi-pencil-square text-primary me-2"></i>Editar Credenciales</h5>
                            </div>
                            
                            <div class="card-body p-4 pt-0">
                                <form action="${pageContext.request.contextPath}/usuario/actualizar" method="post">
                                    <input type="hidden" name="idusuario" value="${usuario.idusuario}">
                                    <input type="hidden" name="idempleado" value="${usuario.idempleado}">
                                    
                                    <div class="row g-3 mb-4">
                                        <div class="col-md-4">
                                            <div class="p-3 bg-light rounded-3 text-center border">
                                                <small class="text-muted d-block text-uppercase" style="font-size: 0.7rem;">ID Usuario</small>
                                                <strong class="fs-5 text-dark">#${usuario.idusuario}</strong>
                                            </div>
                                        </div>
                                        <div class="col-md-8">
                                            <div class="p-3 bg-light rounded-3 border d-flex align-items-center justify-content-center h-100">
                                                <c:choose>
                                                    <c:when test="${not empty usuario.idempleado}">
                                                        <i class="bi bi-person-badge text-primary me-2"></i>
                                                        <span class="text-dark fw-bold">Empleado ID: ${usuario.idempleado}</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-danger fw-bold"><i class="bi bi-exclamation-circle me-1"></i> Sin empleado</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="mb-3">
                                        <label for="nickname" class="form-label fw-bold small text-muted">Usuario (Nickname)</label>
                                        <input type="text" id="nickname" name="nickname" value="${usuario.nickname}" class="form-control form-control-lg bg-white" required>
                                    </div>

                                    <div class="mb-3">
                                        <label for="rol" class="form-label fw-bold small text-muted">Rol de Sistema</label>
                                        <select id="rol" name="rol" class="form-select form-select-lg bg-white" required>
                                            <option value="CENTRAL" ${usuario.rol == 'CENTRAL' ? 'selected' : ''}>CENTRAL</option>
                                            <option value="ADMINISTRADOR" ${usuario.rol == 'ADMINISTRADOR' ? 'selected' : ''}>ADMINISTRADOR</option>
                                        </select>
                                    </div>

                                    <div class="mb-4">
                                        <label for="password" class="form-label fw-bold small text-muted">Contraseña</label>
                                        <div class="input-group">
                                            <input type="password" id="password" name="password" class="form-control form-control-lg bg-white" placeholder="Nueva contraseña">
                                            <button class="btn btn-outline-secondary" type="button" onclick="document.getElementById('password').type = document.getElementById('password').type === 'password' ? 'text' : 'password'">
                                                <i class="bi bi-eye"></i>
                                            </button>
                                        </div>
                                        <div class="form-text">Dejar vacío para mantener la contraseña actual.</div>
                                    </div>

                                    <div class="d-flex gap-2">
                                        <button type="submit" class="btn btn-primary px-4 py-2 rounded-pill fw-bold flex-grow-1">
                                            Guardar Cambios
                                        </button>
                                        <a href="${pageContext.request.contextPath}/usuario/listar" class="btn btn-light px-4 py-2 rounded-pill border">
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