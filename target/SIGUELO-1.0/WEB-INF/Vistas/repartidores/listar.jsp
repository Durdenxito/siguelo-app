<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Gestión de Repartidores | GoodFellas</title>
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
                <li><a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link"><i class="bi bi-box-seam"></i> Órdenes</a></li>
                <li><a href="${pageContext.request.contextPath}/repartidores/listar" class="sidebar-link active"><i class="bi bi-scooter"></i> Repartidores</a></li>
                <li><a href="${pageContext.request.contextPath}/clientes/listar" class="sidebar-link"><i class="bi bi-people-fill"></i> Clientes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Flota de Repartidores</h5>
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
                            <h6 class="fw-bold m-0">Conductores Activos</h6>
                            <small class="text-muted">Gestión de disponibilidad y vinculación</small>
                        </div>
                        <c:if test="${sessionScope.usuario.rol == 'ADMINISTRADOR'}">
                            <a href="${pageContext.request.contextPath}/repartidores/registro" class="btn btn-primary rounded-pill btn-sm px-3 fw-bold">
                                <i class="bi bi-person-plus-fill me-1"></i> Nuevo Repartidor
                            </a>
                        </c:if>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4 text-muted small text-uppercase fw-bold">ID</th>
                                    <th class="text-muted small text-uppercase fw-bold">Conductor</th>
                                    <th class="text-muted small text-uppercase fw-bold">DNI / Celular</th>
                                    <th class="text-muted small text-uppercase fw-bold">Estado</th>
                                    <th class="text-muted small text-uppercase fw-bold">Telegram</th>
                                    <th class="text-end pe-4 text-muted small text-uppercase fw-bold">Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="repartidor" items="${repartidores}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-muted">#${repartidor.idrepartidor}</td>
                                        <td>
                                            <div class="d-flex align-items-center">
                                                <div class="bg-primary-subtle text-primary rounded-circle d-flex align-items-center justify-content-center me-2" style="width: 35px; height: 35px;">
                                                    <span class="fw-bold small">${repartidor.nombres.substring(0,1)}${repartidor.apellidos.substring(0,1)}</span>
                                                </div>
                                                <span class="fw-bold text-dark">${repartidor.nombres} ${repartidor.apellidos}</span>
                                            </div>
                                        </td>
                                        <td>
                                            <div class="d-flex flex-column">
                                                <span class="small text-dark fw-bold">${repartidor.dni}</span>
                                                <span class="small text-muted">${repartidor.celular}</span>
                                            </div>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${repartidor.estado == 'DISPONIBLE'}">
                                                    <span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill px-3">DISPONIBLE</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill px-3">OCUPADO</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${repartidor.telegramVinculado == 1}">
                                                    <div class="d-flex align-items-center text-primary">
                                                        <i class="bi bi-telegram fs-5 me-1"></i>
                                                        <span class="small fw-bold">@${repartidor.telegramUsername}</span>
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="text-muted small opacity-50"><i class="bi bi-dash-circle me-1"></i>Sin vincular</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-end pe-4">
                                            <div class="btn-group">
                                                <a href="${pageContext.request.contextPath}/repartidores/editar?idrepartidor=${repartidor.idrepartidor}" class="btn btn-sm btn-outline-secondary" title="Editar Datos">
                                                    <i class="bi bi-pencil"></i>
                                                </a>
                                                
                                                <c:if test="${repartidor.estado == 'OCUPADO'}">
                                                    <a href="${pageContext.request.contextPath}/repartidores/cambiarEstado?idrepartidor=${repartidor.idrepartidor}&estado=DISPONIBLE"
                                                       onclick="return confirm('¿Liberar a este repartidor?')" 
                                                       class="btn btn-sm btn-outline-success" title="Marcar Disponible">
                                                        <i class="bi bi-check-circle"></i>
                                                    </a>
                                                </c:if>
                                            </div>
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
