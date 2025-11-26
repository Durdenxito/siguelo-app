<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Gestión de Clientes | GoodFellas</title>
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
                <li>
                    <a href="${pageContext.request.contextPath}/dashboard" class="sidebar-link">
                        <i class="bi bi-grid-1x2-fill"></i> Dashboard
                    </a>
                </li>
                
                <li class="menu-header">Operaciones</li>
                <li>
                    <a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link">
                        <i class="bi bi-box-seam"></i> Órdenes
                    </a>
                </li>
                <c:if test="${sessionScope.usuario.rol == 'ADMINISTRADOR'}">
                    <li>
                        <a href="${pageContext.request.contextPath}/repartidores/listar" class="sidebar-link">
                            <i class="bi bi-scooter"></i> Repartidores
                        </a>
                    </li>
                </c:if>
                <li>
                    <a href="${pageContext.request.contextPath}/clientes/listar" class="sidebar-link active">
                        <i class="bi bi-people-fill"></i> Clientes
                    </a>
                </li>
            </ul>

            <div class="sidebar-footer">
                <a href="${pageContext.request.contextPath}/usuario/logout" class="btn btn-outline-danger w-100 btn-sm d-flex align-items-center justify-content-center">
                    <i class="bi bi-box-arrow-left me-2"></i> Cerrar Sesión
                </a>
            </div>
        </nav>

        <main class="admin-content">
            
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Directorio de Clientes</h5>
                <div class="d-flex align-items-center">
                    <div class="text-end me-3 d-none d-md-block">
                        <small class="text-muted d-block" style="line-height: 1;">${sessionScope.usuario.rol}</small>
                        <span class="fw-bold text-dark small">${sessionScope.usuario.nickname}</span>
                    </div>
                    <div class="rounded-circle bg-light d-flex align-items-center justify-content-center border" style="width: 40px; height: 40px;">
                        <i class="bi bi-person-circle fs-4 text-secondary"></i>
                    </div>
                </div>
            </header>

            <div class="p-4">
                
                <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
                    <div class="card-header bg-white p-4 border-bottom-0 d-flex justify-content-between align-items-center">
                        <div>
                            <h6 class="fw-bold m-0">Clientes Registrados</h6>
                            <small class="text-muted">Lista total de usuarios que han realizado pedidos</small>
                        </div>
                        </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4 text-muted small text-uppercase fw-bold">ID</th>
                                    <th class="text-muted small text-uppercase fw-bold">Nombre Completo</th>
                                    <th class="text-muted small text-uppercase fw-bold">Celular</th>
                                    <th class="text-muted small text-uppercase fw-bold">Fecha Registro</th>
                                    <th class="text-end pe-4 text-muted small text-uppercase fw-bold">Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="cliente" items="${clientes}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-muted">#${cliente.idcliente}</td>
                                        <td>
                                            <div class="d-flex align-items-center">
                                                <div class="bg-primary-subtle text-primary rounded-circle d-flex align-items-center justify-content-center me-2" style="width: 32px; height: 32px;">
                                                    <span class="fw-bold small">${cliente.nombres.substring(0,1)}</span>
                                                </div>
                                                <span class="fw-bold text-dark">${cliente.nombres}</span>
                                            </div>
                                        </td>
                                        <td>${cliente.celular}</td>
                                        <td><c:out value="${cliente.fechaRegistro}"/></td>
                                        <td class="text-end pe-4">
                                            <div class="btn-group">
                                                <a href="${pageContext.request.contextPath}/orden/historialCliente?celular=${cliente.celular}" class="btn btn-sm btn-outline-primary" title="Ver Historial">
                                                    <i class="bi bi-clock-history"></i>
                                                </a>
                                                <a href="${pageContext.request.contextPath}/cliente/editar?id=${cliente.idcliente}" class="btn btn-sm btn-outline-secondary" title="Editar Datos">
                                                    <i class="bi bi-pencil"></i>
                                                </a>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                                
                                <c:if test="${empty clientes}">
                                    <tr>
                                        <td colspan="5" class="text-center py-5 text-muted">
                                            <i class="bi bi-people fs-1 d-block mb-2 opacity-50"></i>
                                            No se encontraron clientes registrados.
                                        </td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>

            </div>
        </main>
    </div>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
