<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Asignar Repartidor | GoodFellas</title>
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
                <li><a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link active"><i class="bi bi-box-seam"></i> Órdenes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Despacho de Pedidos</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                <div class="mb-3">
                    <a href="${pageContext.request.contextPath}/orden/detalle?idorden=${orden.idorden}" class="text-decoration-none text-muted small">
                        <i class="bi bi-arrow-left me-1"></i> Volver al Detalle
                    </a>
                </div>

                <div class="row g-4">
                    <div class="col-md-5">
                        <div class="card border-0 shadow-sm rounded-4 h-100">
                            <div class="card-body p-4">
                                <h6 class="fw-bold text-primary mb-3">Datos de la Orden</h6>
                                <ul class="list-group list-group-flush">
                                    <li class="list-group-item px-0 d-flex justify-content-between">
                                        <span class="text-muted small">ID Orden</span>
                                        <span class="fw-bold">#${orden.idorden}</span>
                                    </li>
                                    <li class="list-group-item px-0 d-flex justify-content-between">
                                        <span class="text-muted small">Código</span>
                                        <span class="font-monospace bg-light px-2 rounded">${orden.codigoSeguimiento}</span>
                                    </li>
                                    <li class="list-group-item px-0 d-flex justify-content-between">
                                        <span class="text-muted small">Estado Actual</span>
                                        <span class="badge bg-secondary-subtle text-secondary border border-secondary-subtle rounded-pill">${orden.estado}</span>
                                    </li>
                                </ul>
                            </div>
                        </div>
                    </div>

                    <div class="col-md-7">
                        <div class="card border-0 shadow-sm rounded-4 h-100">
                            <div class="card-header bg-white p-4 border-bottom-0">
                                <h6 class="fw-bold m-0"><i class="bi bi-scooter me-2 text-primary"></i>Seleccionar Conductor</h6>
                            </div>
                            <div class="card-body p-4 pt-0">
                                <c:if test="${not empty error}">
                                    <div class="alert alert-danger small mb-3">${error}</div>
                                </c:if>

                                <c:choose>
                                    <c:when test="${empty repartidores}">
                                        <div class="alert alert-warning d-flex align-items-center">
                                            <i class="bi bi-exclamation-circle me-2"></i>
                                            <div>No hay repartidores disponibles. <a href="${pageContext.request.contextPath}/repartidores/registro" class="alert-link">Registrar uno aquí</a>.</div>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <form action="${pageContext.request.contextPath}/orden/asignarRepartidor" method="post">
                                            <input type="hidden" name="idorden" value="${orden.idorden}">
                                            
                                            <div class="mb-4">
                                                <label for="idrepartidor" class="form-label small fw-bold text-muted">Lista de Repartidores</label>
                                                <select id="idrepartidor" name="idrepartidor" class="form-select form-select-lg" required>
                                                    <option value="">-- Seleccione --</option>
                                                    <c:forEach var="repartidor" items="${repartidores}">
                                                        <option value="${repartidor.idrepartidor}" 
                                                                data-tg="${repartidor.telegramVinculado}"
                                                                data-tg-username="${repartidor.telegramUsername}"
                                                                ${orden.idrepartidor == repartidor.idrepartidor ? 'selected' : ''}>
                                                            ${repartidor.nombres} ${repartidor.apellidos}
                                                        </option>
                                                    </c:forEach>
                                                </select>
                                            </div>

                                            <div class="bg-light p-3 rounded-3 mb-4 border d-flex align-items-center">
                                                <div class="me-3">
                                                    <i class="bi bi-telegram fs-2 text-primary"></i>
                                                </div>
                                                <div>
                                                    <small class="text-muted d-block text-uppercase" style="font-size: 0.7rem;">Estado de Conexión</small>
                                                    <div id="tg-status-panel">
                                                        <span id="tg-badge" class="badge bg-secondary">Seleccione un conductor</span>
                                                        <span id="tg-user" class="ms-2 small fw-bold text-dark"></span>
                                                    </div>
                                                </div>
                                            </div>

                                            <button type="submit" class="btn btn-primary w-100 py-2 rounded-pill fw-bold shadow-sm">
                                                Confirmar Asignación
                                            </button>
                                            <div class="text-center mt-3">
                                                <small class="text-muted">La orden cambiará a estado <strong>EN PROCESO</strong></small>
                                            </div>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>

    <script>
    (function() {
        function updateTgPanel() {
            var sel = document.getElementById('idrepartidor');
            if(!sel) return;
            var opt = sel.options[sel.selectedIndex];
            var tg = opt.value ? opt.getAttribute('data-tg') : null;
            var user = opt.value ? opt.getAttribute('data-tg-username') : null;
            
            var badge = document.getElementById('tg-badge');
            var userEl = document.getElementById('tg-user');
            
            if (!badge || !userEl) return;
            
            if (tg === '1') {
                badge.textContent = 'Vinculado';
                badge.className = 'badge bg-success';
                userEl.textContent = user ? ('@' + user) : '';
            } else if (sel.value === "") {
                badge.textContent = '---';
                badge.className = 'badge bg-secondary';
                userEl.textContent = '';
            } else {
                badge.textContent = 'No vinculado';
                badge.className = 'badge bg-danger';
                userEl.textContent = 'Sin Telegram';
            }
        }
        document.addEventListener('DOMContentLoaded', updateTgPanel);
        var selectEl = document.getElementById('idrepartidor');
        if(selectEl) selectEl.addEventListener('change', updateTgPanel);
    })();
    </script>
</body>
</html>