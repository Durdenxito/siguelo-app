<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Detalle #${orden.idorden} | GoodFellas</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/dashboard.css">
    
    <script src="https://maps.googleapis.com/maps/api/js?key=${GOOGLE_MAPS_API_KEY}&libraries=geometry" defer></script>
    <script src="${pageContext.request.contextPath}/resources/js/detalle-orden.js" defer></script>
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
                <li><a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link active"><i class="bi bi-box-seam"></i> Órdenes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Detalle de Orden</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                <div class="mb-4">
                    <a href="${pageContext.request.contextPath}/orden/listar" class="text-decoration-none text-muted small"><i class="bi bi-arrow-left me-1"></i> Volver al listado</a>
                </div>

                <div class="row g-4 mb-4">
                    <div class="col-md-6">
                        <div class="card border-0 shadow-sm rounded-4 h-100">
                            <div class="card-body p-4">
                                <h6 class="fw-bold text-primary mb-3">Información de la Orden</h6>
                                <div class="d-flex justify-content-between mb-2">
                                    <span class="text-muted small">Código:</span>
                                    <span class="fw-bold font-monospace fs-5">${orden.codigoSeguimiento}</span>
                                </div>
                                <div class="d-flex justify-content-between mb-2">
                                    <span class="text-muted small">Estado:</span>
                                    <c:choose>
                                        <c:when test="${orden.estado == 'RECIBIDO'}"><span class="badge bg-primary-subtle text-primary border border-primary-subtle rounded-pill">RECIBIDO</span></c:when>
                                        <c:when test="${orden.estado == 'EN_PROCESO'}"><span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle rounded-pill">EN RUTA</span></c:when>
                                        <c:when test="${orden.estado == 'COMPLETADO'}"><span class="badge bg-success-subtle text-success border border-success-subtle rounded-pill">ENTREGADO</span></c:when>
                                        <c:when test="${orden.estado == 'CANCELADO'}"><span class="badge bg-danger-subtle text-danger border border-danger-subtle rounded-pill">CANCELADO</span></c:when>
                                    </c:choose>
                                </div>
                                <div class="d-flex justify-content-between mb-3">
                                    <span class="text-muted small">Repartidor:</span>
                                    <div>
                                        <c:choose>
                                            <c:when test="${not empty orden.idrepartidor}">
                                                <span class="fw-bold">ID: ${orden.idrepartidor}</span>
                                                <a href="${pageContext.request.contextPath}/orden/asignar?idorden=${orden.idorden}" class="ms-2 small text-primary text-decoration-none">Cambiar</a>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-danger small fw-bold me-2">Sin asignar</span>
                                                <a href="${pageContext.request.contextPath}/orden/asignar?idorden=${orden.idorden}" class="btn btn-sm btn-outline-primary py-0 px-2 rounded-pill" style="font-size: 0.75rem;">Asignar Ahora</a>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                                
                                <c:if test="${orden.estado == 'RECIBIDO'}">
                                    <div class="d-flex gap-2 mt-3 pt-3 border-top">
                                        <a href="${pageContext.request.contextPath}/orden/editar?idorden=${orden.idorden}" class="btn btn-sm btn-light border flex-fill">Editar</a>
                                        <button onclick="cancelarOrdenCompleta(${orden.idorden})" class="btn btn-sm btn-outline-danger flex-fill">Cancelar</button>
                                        <form action="${pageContext.request.contextPath}/orden/notificarGrupo" method="post" class="flex-fill">
                                            <input type="hidden" name="idorden" value="${orden.idorden}">
                                            <button type="submit" class="btn btn-sm btn-primary w-100"><i class="bi bi-telegram me-1"></i> Notificar</button>
                                        </form>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </div>

                    <div class="col-md-6">
                        <div class="card border-0 shadow-sm rounded-4 h-100">
                            <div class="card-body p-4">
                                <h6 class="fw-bold text-primary mb-3">Datos del Cliente</h6>
                                <div class="d-flex align-items-center mb-3">
                                    <div class="bg-light rounded-circle p-3 me-3">
                                        <i class="bi bi-person fs-4 text-secondary"></i>
                                    </div>
                                    <div>
                                        <div class="fw-bold fs-5">${cliente.nombres}</div>
                                        <div class="text-muted small"><i class="bi bi-phone me-1"></i>${cliente.celular}</div>
                                    </div>
                                </div>
                                <div class="text-end">
                                    <a href="${pageContext.request.contextPath}/cliente/editar?idcliente=${cliente.idcliente}" class="btn btn-sm btn-light border rounded-pill">Ver Perfil</a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
                    <div class="card-header bg-white p-4 border-bottom-0">
                        <h6 class="fw-bold m-0">Contenido de la Orden</h6>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4">ID</th>
                                    <th>Descripción</th>
                                    <th>Recojo</th>
                                    <th>Entrega</th>
                                    <th>Precio</th>
                                    <th>Estado</th>
                                    <th>Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="pedido" items="${pedidos}" varStatus="loop">
                                    <tr>
                                        <td class="ps-4 text-muted">#${pedido.idpedido}</td>
                                        <td>${pedido.descripcion}</td>
                                        <td><small>${pedido.direccionRecojo}</small></td>
                                        <td><small>${pedido.direccionEntrega}</small></td>
                                        <td class="fw-bold">S/ <fmt:formatNumber value="${pedido.precio}" minFractionDigits="2"/></td>
                                        <td><span class="badge bg-secondary text-white">${pedido.estado}</span></td>
                                        <td>
                                            <c:if test="${pedido.estado == 'PENDIENTE' && orden.estado == 'EN_PROCESO'}">
                                                <button onclick="marcarRecogido(${pedido.idpedido})" class="btn btn-sm btn-warning py-0 px-2 text-white fw-bold shadow-sm">Recoger</button>
                                            </c:if>
                                            <c:if test="${pedido.estado == 'RECOGIDO' && orden.estado == 'EN_PROCESO'}">
                                                <button onclick="marcarEntregado(${pedido.idpedido})" class="btn btn-sm btn-success py-0 px-2 fw-bold shadow-sm">Entregar</button>
                                            </c:if>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td colspan="7" class="p-0 border-0">
                                            <div class="bg-light p-3">
                                                <div class="mapa-detalle-canvas rounded border" id="mapa-pedido-${loop.count}" data-polyline="${pedido.ruta}" style="height: 200px;"></div>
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