<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Historial de Cliente | GoodFellas</title>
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
                <li><a href="${pageContext.request.contextPath}/orden/registro" class="sidebar-link"><i class="bi bi-plus-circle"></i> Nueva Orden</a></li>
                <li><a href="${pageContext.request.contextPath}/orden/historialCliente" class="sidebar-link active"><i class="bi bi-clock-history"></i> Historial</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Consulta de Historial</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                
                <div class="card border-0 shadow-sm rounded-4 mb-4">
                    <div class="card-body p-4">
                        <h6 class="fw-bold text-primary mb-3">Buscar Cliente</h6>
                        <form method="get" action="${pageContext.request.contextPath}/orden/historialCliente">
                            <div class="row g-2 align-items-end">
                                <div class="col-md-5">
                                    <label for="celular" class="form-label small fw-bold text-muted">Número de Celular</label>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light border-end-0"><i class="bi bi-phone"></i></span>
                                        <input id="celular" type="text" name="celular" class="form-control form-control-lg border-start-0" placeholder="Ej: 999888777" value="${param.celular}" required>
                                    </div>
                                </div>
                                <div class="col-md-2">
                                    <button type="submit" class="btn btn-primary w-100 btn-lg rounded-3">
                                        <i class="bi bi-search"></i>
                                    </button>
                                </div>
                            </div>
                        </form>
                        <c:if test="${not empty mensaje}">
                            <div class="alert alert-danger mt-3 mb-0 py-2 small"><i class="bi bi-exclamation-circle me-1"></i> ${mensaje}</div>
                        </c:if>
                    </div>
                </div>

                <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
                    <div class="card-header bg-white p-4 border-bottom-0">
                        <h6 class="fw-bold m-0">Clientes Encontrados</h6>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4">ID</th>
                                    <th>Nombre Completo</th>
                                    <th>Celular</th>
                                    <th class="text-end pe-4">Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="cli" items="${clientes}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-muted">#${cli.idcliente}</td>
                                        <td class="fw-bold text-dark">${cli.nombres}</td>
                                        <td>${cli.celular}</td>
                                        <td class="text-end pe-4">
                                            <a href="${pageContext.request.contextPath}/orden/historialCliente?celular=${cli.celular}" class="btn btn-sm btn-outline-primary rounded-pill px-3">
                                                Ver Historial
                                            </a>
                                            <a href="${pageContext.request.contextPath}/cliente/editar?idcliente=${cli.idcliente}" class="btn btn-sm btn-light border rounded-pill px-3 ms-1">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty clientes}">
                                    <tr>
                                        <td colspan="4" class="text-center py-5 text-muted">
                                            <i class="bi bi-search fs-1 d-block mb-2 opacity-50"></i>
                                            Ingrese un número para buscar clientes.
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