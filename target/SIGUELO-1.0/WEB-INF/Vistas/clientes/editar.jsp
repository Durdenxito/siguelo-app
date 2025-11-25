<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Editar Cliente | GoodFellas</title>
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
                    <i class="bi bi-send-fill text-primary me-2"></i>
                    GoodFellas
                </a>
            </div>
            <ul class="sidebar-menu">
                <li class="menu-header">Navegación</li>
                <li><a href="${pageContext.request.contextPath}/dashboard" class="sidebar-link"><i class="bi bi-grid-1x2-fill"></i> Dashboard</a></li>
                <li class="menu-header">Operaciones</li>
                <li><a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link"><i class="bi bi-box-seam"></i> Órdenes</a></li>
                <li><a href="${pageContext.request.contextPath}/clientes/listar" class="sidebar-link active"><i class="bi bi-people-fill"></i> Clientes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Modificar Datos</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <div class="rounded-circle bg-light border d-flex align-items-center justify-content-center" style="width: 35px; height: 35px;">
                        <i class="bi bi-person-fill text-secondary"></i>
                    </div>
                </div>
            </header>

            <div class="p-4">
                <div class="row justify-content-center">
                    <div class="col-md-8 col-lg-6">
                        
                        <div class="card border-0 shadow-sm rounded-4">
                            <div class="card-header bg-white p-4 border-bottom-0">
                                <h5 class="fw-bold m-0"><i class="bi bi-pencil-square text-primary me-2"></i>Editar Cliente</h5>
                                <p class="text-muted small m-0">Actualiza la información de contacto del cliente</p>
                            </div>
                            
                            <div class="card-body p-4 pt-0">
                                <form method="post" action="${pageContext.request.contextPath}/cliente/actualizar">
                                    <input type="hidden" name="idcliente" value="${cliente.idcliente}" />
                                    
                                    <div class="mb-3">
                                        <label for="nombres" class="form-label fw-bold small text-muted">Nombre Completo</label>
                                        <input id="nombres" type="text" name="nombres" value="${cliente.nombres}" 
                                               class="form-control form-control-lg bg-light border-0" required />
                                    </div>
                                    
                                    <div class="mb-4">
                                        <label for="celular" class="form-label fw-bold small text-muted">Número de Celular</label>
                                        <input id="celular" type="text" name="celular" value="${cliente.celular}" 
                                               class="form-control form-control-lg bg-light border-0" required />
                                    </div>
                                    
                                    <c:if test="${not empty error}">
                                        <div class="alert alert-danger d-flex align-items-center mb-4">
                                            <i class="bi bi-exclamation-triangle-fill me-2"></i>
                                            <div>${error}</div>
                                        </div>
                                    </c:if>

                                    <div class="d-flex gap-2 pt-2">
                                        <button type="submit" class="btn btn-primary px-4 py-2 rounded-pill fw-bold flex-grow-1">
                                            <i class="bi bi-check-lg me-1"></i> Guardar Cambios
                                        </button>
                                        <a href="${pageContext.request.contextPath}/clientes/listar" class="btn btn-light px-4 py-2 rounded-pill fw-bold text-muted border">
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

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>