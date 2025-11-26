<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<!DOCTYPE html>
<html lang="es">
<head>
    <title>Dashboard | GoodFellas Admin</title>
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
                    <a href="${pageContext.request.contextPath}/dashboard" class="sidebar-link active">
                        <i class="bi bi-grid-1x2-fill"></i> Dashboard
                    </a>
                </li>
                
                <c:if test="${sessionScope.usuario.rol == 'ADMINISTRADOR' || sessionScope.usuario.rol == 'CENTRAL'}">
                    <li class="menu-header">Operaciones</li>
                    <li>
                        <a href="${pageContext.request.contextPath}/orden/registro" class="sidebar-link">
                            <i class="bi bi-plus-circle"></i> Nueva Orden
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link">
                            <i class="bi bi-box-seam"></i> Gestionar Órdenes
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
                        <a href="${pageContext.request.contextPath}/clientes/listar" class="sidebar-link">
                            <i class="bi bi-people-fill"></i> Clientes
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/orden/historialCliente" class="sidebar-link">
                            <i class="bi bi-clock-history"></i> Historial
                        </a>
                    </li>
                </c:if>

                <c:if test="${sessionScope.usuario.rol == 'ADMINISTRADOR'}">
                    <li class="menu-header">Administración</li>
                    <li>
                        <a href="${pageContext.request.contextPath}/usuario/listar" class="sidebar-link">
                            <i class="bi bi-people-fill"></i> Usuarios
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/empleados/listar" class="sidebar-link">
                            <i class="bi bi-person-badge"></i> Empleados
                        </a>
                    </li>
                    <li>
                        <a href="${pageContext.request.contextPath}/reportes/gerencia" class="sidebar-link">
                            <i class="bi bi-graph-up-arrow"></i> Reportes
                        </a>
                    </li>
                </c:if>
            </ul>

            <div class="sidebar-footer">
                <a href="${pageContext.request.contextPath}/usuario/logout" class="btn btn-outline-danger w-100 btn-sm d-flex align-items-center justify-content-center">
                    <i class="bi bi-box-arrow-left me-2"></i> Cerrar Sesión
                </a>
            </div>
        </nav>

        <main class="admin-content">
            
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">
                    <c:choose>
                        <c:when test="${sessionScope.usuario.rol == 'ADMINISTRADOR'}">Resumen Gerencial</c:when>
                        <c:otherwise>Panel de Operaciones</c:otherwise>
                    </c:choose>
                </h5>
                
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
                
                <div class="row g-4 mb-4">
                    <div class="col-md-3">
                        <div class="stat-card">
                            <div>
                                <small class="text-muted fw-bold">Órdenes Hoy</small>
                                <h2 class="fw-bold mb-0 mt-1">${ordenesDelDia != null ? ordenesDelDia : 0}</h2>
                            </div>
                            <div class="stat-icon-box icon-primary"><i class="bi bi-box-seam"></i></div>
                        </div>
                    </div>

                    <div class="col-md-3">
                        <div class="stat-card">
                            <div>
                                <small class="text-muted fw-bold">Entregados</small>
                                <h2 class="fw-bold mb-0 mt-1 text-success">${completadasHoy != null ? completadasHoy : 0}</h2>
                            </div>
                            <div class="stat-icon-box icon-success"><i class="bi bi-check-lg"></i></div>
                        </div>
                    </div>

                    <div class="col-md-3">
                        <div class="stat-card">
                            <div>
                                <small class="text-muted fw-bold">En Proceso</small>
                                <h2 class="fw-bold mb-0 mt-1 text-warning">
                                    ${(repartidoresOcupados != null) ? repartidoresOcupados : 0}
                                </h2>
                            </div>
                            <div class="stat-icon-box icon-warning"><i class="bi bi-truck"></i></div>
                        </div>
                    </div>

                    <div class="col-md-3">
                        <c:choose>
                            <c:when test="${sessionScope.usuario.rol == 'ADMINISTRADOR'}">
                                <div class="stat-card">
                                    <div>
                                        <small class="text-muted fw-bold">Ingresos (S/)</small>
                                        <h3 class="fw-bold mb-0 mt-1 text-primary">
                                            <fmt:formatNumber value="${ingresosDelDia}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </h3>
                                    </div>
                                    <div class="stat-icon-box" style="background:#f1f5f9; color:#0f172a;"><i class="bi bi-cash-stack"></i></div>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="stat-card">
                                    <div>
                                        <small class="text-muted fw-bold">Libres</small>
                                        <h2 class="fw-bold mb-0 mt-1">${repartidoresDisponibles != null ? repartidoresDisponibles : 0}</h2>
                                    </div>
                                    <div class="stat-icon-box" style="background:#f1f5f9; color:#0f172a;"><i class="bi bi-person-check"></i></div>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <c:if test="${sessionScope.usuario.rol == 'CENTRAL'}">
                    <h5 class="fw-bold mb-3 text-dark">Acciones Rápidas</h5>
                    <div class="row g-3 mb-4">
                        <div class="col-md-4">
                            <a href="${pageContext.request.contextPath}/orden/registro" class="card p-3 border-0 shadow-sm text-decoration-none hover-scale">
                                <div class="d-flex align-items-center">
                                    <div class="bg-primary text-white rounded-circle p-3 me-3"><i class="bi bi-plus-lg"></i></div>
                                    <div>
                                        <h6 class="fw-bold m-0 text-dark">Nueva Orden</h6>
                                        <small class="text-muted">Registrar envío</small>
                                    </div>
                                </div>
                            </a>
                        </div>
                        <div class="col-md-4">
                            <a href="${pageContext.request.contextPath}/repartidores/listar" class="card p-3 border-0 shadow-sm text-decoration-none hover-scale">
                                <div class="d-flex align-items-center">
                                    <div class="bg-success text-white rounded-circle p-3 me-3"><i class="bi bi-geo-alt"></i></div>
                                    <div>
                                        <h6 class="fw-bold m-0 text-dark">Asignar Ruta</h6>
                                        <small class="text-muted">Ver mapa en vivo</small>
                                    </div>
                                </div>
                            </a>
                        </div>
                    </div>
                </c:if>

                <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
                    <div class="card-header bg-white p-4 border-bottom-0 d-flex justify-content-between align-items-center">
                        <h6 class="fw-bold m-0">Últimos Movimientos</h6>
                        <a href="${pageContext.request.contextPath}/orden/listar" class="btn btn-sm btn-outline-primary rounded-pill px-3">Ver Todo</a>
                    </div>
                    
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4 text-muted small text-uppercase fw-bold">ID</th>
                                    <th class="text-muted small text-uppercase fw-bold">Código</th>
                                    <th class="text-muted small text-uppercase fw-bold">Fecha</th>
                                    <th class="text-muted small text-uppercase fw-bold">Estado</th>
                                    <th class="text-muted small text-uppercase fw-bold text-end">Total</th>
                                    <th class="text-end pe-4 text-muted small text-uppercase fw-bold">Acción</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="orden" items="${ultimasOrdenes}">
                                    <tr>
                                        <td class="ps-4 fw-bold">#${orden.idorden}</td>
                                        <td><span class="font-monospace text-primary">${orden.codigoSeguimiento}</span></td>
                                        <td><fmt:formatDate value="${orden.fechaOrden}" pattern="dd/MM/yyyy HH:mm" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${orden.estado == 'RECIBIDO'}"><span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill">Recibido</span></c:when>
                                                <c:when test="${orden.estado == 'EN_PROCESO'}"><span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle rounded-pill">En Ruta</span></c:when>
                                                <c:when test="${orden.estado == 'COMPLETADO'}"><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill">Entregado</span></c:when>
                                                <c:when test="${orden.estado == 'CANCELADO'}"><span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill">Cancelado</span></c:when>
                                            </c:choose>
                                        </td>
                                        <td class="text-end fw-bold text-dark">
                                            S/ <fmt:formatNumber value="${orden.total != null ? orden.total : 0.00}" minFractionDigits="2"/>
                                        </td>
                                        <td class="text-end pe-4">
                                            <a href="${pageContext.request.contextPath}/orden/detalle?idorden=${orden.idorden}" class="btn btn-sm btn-light border text-muted">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty ultimasOrdenes}">
                                    <tr>
                                        <td colspan="6" class="text-center py-5 text-muted">
                                            <i class="bi bi-inbox fs-1 d-block mb-2 opacity-50"></i>
                                            No hay movimientos recientes hoy.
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
