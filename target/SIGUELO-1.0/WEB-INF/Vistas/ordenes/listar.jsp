<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Gestión de Órdenes | GoodFellas</title>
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
                <li class="menu-header">Navegación</li>
                <li><a href="${pageContext.request.contextPath}/dashboard" class="sidebar-link"><i class="bi bi-grid-1x2-fill"></i> Dashboard</a></li>
                
                <li class="menu-header">Operaciones</li>
                <li><a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link active"><i class="bi bi-box-seam"></i> Órdenes</a></li>
                <c:if test="${sessionScope.usuario.rol == 'ADMINISTRADOR'}">
                    <li><a href="${pageContext.request.contextPath}/repartidores/listar" class="sidebar-link"><i class="bi bi-scooter"></i> Repartidores</a></li>
                </c:if>
                <li><a href="${pageContext.request.contextPath}/clientes/listar" class="sidebar-link"><i class="bi bi-people-fill"></i> Clientes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Control de Pedidos</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <div class="rounded-circle bg-light border d-flex align-items-center justify-content-center" style="width: 35px; height: 35px;">
                        <i class="bi bi-person-fill text-secondary"></i>
                    </div>
                </div>
            </header>

            <div class="p-4">
                <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
                    <div class="card-header bg-white p-4 border-bottom-0 d-flex justify-content-between align-items-center">
                        <div>
                            <h6 class="fw-bold m-0">Órdenes Registradas</h6>
                            <small class="text-muted">Monitor de envíos en tiempo real</small>
                        </div>
                        
                        <c:if test="${sessionScope.usuario.rol == 'ADMINISTRADOR' || sessionScope.usuario.rol == 'CENTRAL'}">
                            <a href="${pageContext.request.contextPath}/orden/registro" class="btn btn-primary rounded-pill btn-sm px-3 fw-bold">
                                <i class="bi bi-plus-lg me-1"></i> Nueva Orden
                            </a>
                        </c:if>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4 text-muted small text-uppercase fw-bold">ID</th>
                                    <th class="text-muted small text-uppercase fw-bold">Código</th>
                                    <th class="text-muted small text-uppercase fw-bold">Fecha</th>
                                    <th class="text-muted small text-uppercase fw-bold">Estado</th>
                                    <th class="text-muted small text-uppercase fw-bold">Total</th>
                                    <th class="text-muted small text-uppercase fw-bold">Repartidor</th>
                                    <th class="text-end pe-4 text-muted small text-uppercase fw-bold">Detalle</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="orden" items="${ordenes}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-muted">#${orden.idorden}</td>
                                        <td><span class="font-monospace text-primary fw-bold">${orden.codigoSeguimiento}</span></td>
                                        <td><fmt:formatDate value="${orden.fechaOrden}" pattern="dd/MM/yyyy HH:mm" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${orden.estado == 'RECIBIDO'}"><span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill">RECIBIDO</span></c:when>
                                                <c:when test="${orden.estado == 'EN_PROCESO'}"><span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle rounded-pill">EN RUTA</span></c:when>
                                                <c:when test="${orden.estado == 'COMPLETADO'}"><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill">ENTREGADO</span></c:when>
                                                <c:when test="${orden.estado == 'CANCELADO'}"><span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill">CANCELADO</span></c:when>
                                            </c:choose>
                                        </td>
                                        <td class="fw-bold text-dark">
                                            S/ <fmt:formatNumber value="${orden.total != null ? orden.total : 0.00}" minFractionDigits="2"/>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty orden.idrepartidor}">
                                                    <span class="text-dark"><i class="bi bi-scooter me-1"></i>ID: ${orden.idrepartidor}</span>
                                                </c:when>
                                                <c:otherwise><span class="text-muted small italic">-- Sin asignar --</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end pe-4">
                                            <a href="${pageContext.request.contextPath}/orden/detalle?idorden=${orden.idorden}" class="btn btn-sm btn-light border">
                                                <i class="bi bi-eye"></i> Ver
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </main>
    </div>
</body>
</html>
