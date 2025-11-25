<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Historial Cliente | GoodFellas</title>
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
                <li><a href="${pageContext.request.contextPath}/orden/historialCliente" class="sidebar-link active"><i class="bi bi-clock-history"></i> Historial</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Historial Detallado</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                <div class="mb-3">
                    <a href="${pageContext.request.contextPath}/orden/historialCliente" class="text-decoration-none text-muted small">
                        <i class="bi bi-arrow-left me-1"></i> Volver a búsqueda
                    </a>
                </div>

                <div class="card border-0 shadow-sm rounded-4 mb-4">
                    <div class="card-body p-4">
                        <div class="d-flex justify-content-between align-items-center">
                            <div class="d-flex align-items-center">
                                <div class="bg-primary-subtle text-primary p-3 rounded-circle me-3">
                                    <i class="bi bi-person-vcard fs-3"></i>
                                </div>
                                <div>
                                    <h5 class="fw-bold m-0 text-dark">${cliente.nombres}</h5>
                                    <span class="text-muted small"><i class="bi bi-phone me-1"></i>${cliente.celular}</span>
                                    <span class="text-muted small ms-3"><i class="bi bi-calendar me-1"></i>Reg: <fmt:formatDate value="${cliente.fechaRegistro}" pattern="dd/MM/yyyy"/></span>
                                </div>
                            </div>
                            <a href="${pageContext.request.contextPath}/cliente/editar?idcliente=${cliente.idcliente}" class="btn btn-light border rounded-pill">
                                <i class="bi bi-pencil me-1"></i> Editar
                            </a>
                        </div>
                    </div>
                </div>

                <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
                    <div class="card-header bg-white p-4 border-bottom-0">
                        <h6 class="fw-bold m-0">Órdenes Realizadas</h6>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4">ID</th>
                                    <th>Código</th>
                                    <th>Fecha</th>
                                    <th>Estado</th>
                                    <th>Total (S/)</th>
                                    <th class="text-end pe-4">Detalle</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="ord" items="${ordenes}">
                                    <tr>
                                        <td class="ps-4 text-muted">#${ord.idorden}</td>
                                        <td><span class="font-monospace text-primary">${ord.codigoSeguimiento}</span></td>
                                        <td><fmt:formatDate value="${ord.fechaOrden}" pattern="dd/MM/yyyy HH:mm"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${ord.estado == 'RECIBIDO'}"><span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill">RECIBIDO</span></c:when>
                                                <c:when test="${ord.estado == 'EN_PROCESO'}"><span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle rounded-pill">EN RUTA</span></c:when>
                                                <c:when test="${ord.estado == 'COMPLETADO'}"><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill">ENTREGADO</span></c:when>
                                                <c:when test="${ord.estado == 'CANCELADO'}"><span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill">CANCELADO</span></c:when>
                                            </c:choose>
                                        </td>
                                        <td class="fw-bold">
                                            S/ <fmt:formatNumber value="${ord.total != null ? ord.total : 0.00}" minFractionDigits="2"/>
                                        </td>
                                        <td class="text-end pe-4">
                                            <a href="${pageContext.request.contextPath}/orden/detalle?idorden=${ord.idorden}" class="btn btn-sm btn-light border">
                                                <i class="bi bi-eye"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty ordenes}">
                                    <tr>
                                        <td colspan="6" class="text-center py-5 text-muted">
                                            Este cliente no tiene órdenes registradas.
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
</body>
</html>