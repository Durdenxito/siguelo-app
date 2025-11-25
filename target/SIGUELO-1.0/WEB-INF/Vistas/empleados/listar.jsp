<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Gestión de Empleados | GoodFellas</title>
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
                
                <li class="menu-header">Administración</li>
                <li><a href="${pageContext.request.contextPath}/usuario/listar" class="sidebar-link"><i class="bi bi-people-fill"></i> Usuarios</a></li>
                <li><a href="${pageContext.request.contextPath}/empleados/listar" class="sidebar-link active"><i class="bi bi-person-badge"></i> Empleados</a></li>
                <li><a href="${pageContext.request.contextPath}/reportes/gerencia" class="sidebar-link"><i class="bi bi-graph-up-arrow"></i> Reportes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Planilla de Empleados</h5>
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
                            <h6 class="fw-bold m-0">Personal Registrado</h6>
                            <small class="text-muted">Lista activa de colaboradores</small>
                        </div>
                        <a href="${pageContext.request.contextPath}/empleado/registro" class="btn btn-primary rounded-pill btn-sm px-3 fw-bold">
                            <i class="bi bi-plus-lg me-1"></i> Nuevo Empleado
                        </a>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="bg-light">
                                <tr>
                                    <th class="ps-4 text-muted small text-uppercase fw-bold">ID</th>
                                    <th class="text-muted small text-uppercase fw-bold">Colaborador</th>
                                    <th class="text-muted small text-uppercase fw-bold">DNI</th>
                                    <th class="text-muted small text-uppercase fw-bold">Contacto</th>
                                    <th class="text-end pe-4 text-muted small text-uppercase fw-bold">Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="empleado" items="${empleados}">
                                    <tr>
                                        <td class="ps-4 fw-bold text-muted">#${empleado.idempleado}</td>
                                        <td>
                                            <div class="d-flex align-items-center">
                                                <div class="bg-secondary-subtle text-secondary rounded-circle d-flex align-items-center justify-content-center me-2" style="width: 35px; height: 35px;">
                                                    <span class="fw-bold small">${empleado.nombres.substring(0,1)}${empleado.apellidos.substring(0,1)}</span>
                                                </div>
                                                <div>
                                                    <div class="fw-bold text-dark">${empleado.nombres} ${empleado.apellidos}</div>
                                                </div>
                                            </div>
                                        </td>
                                        <td><span class="font-monospace text-dark">${empleado.dni}</span></td>
                                        <td>${empleado.celular}</td>
                                        <td class="text-end pe-4">
                                            <div class="btn-group">
                                                <a href="${pageContext.request.contextPath}/empleado/editar?idempleado=${empleado.idempleado}" class="btn btn-sm btn-outline-secondary" title="Editar Datos">
                                                    <i class="bi bi-pencil"></i>
                                                </a>
                                                <a href="${pageContext.request.contextPath}/usuario/registro?idempleado=${empleado.idempleado}" class="btn btn-sm btn-outline-primary" title="Crear Usuario de Sistema">
                                                    <i class="bi bi-person-lock"></i>
                                                </a>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty empleados}">
                                    <tr>
                                        <td colspan="5" class="text-center py-5 text-muted">
                                            <i class="bi bi-person-badge fs-1 d-block mb-2 opacity-50"></i>
                                            No hay empleados registrados.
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