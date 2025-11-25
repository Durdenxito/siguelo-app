<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Registrar Usuario | GoodFellas</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/dashboard.css">

    <script>
        function toggleEmpleadoForm() {
            var tipo = document.querySelector('input[name="tipoRegistro"]:checked').value;
            var selectEmpleado = document.getElementById("seccionSeleccionar");
            var nuevoEmpleado = document.getElementById("seccionNuevo");
            
            if (tipo === "existente") {
                selectEmpleado.style.display = "block";
                nuevoEmpleado.style.display = "none";
                // Deshabilitar campos
                document.getElementById("nombres").disabled = true;
                document.getElementById("apellidos").disabled = true;
                document.getElementById("dni").disabled = true;
                document.getElementById("celular").disabled = true;
            } else {
                selectEmpleado.style.display = "none";
                nuevoEmpleado.style.display = "block";
                // Habilitar campos
                document.getElementById("nombres").disabled = false;
                document.getElementById("apellidos").disabled = false;
                document.getElementById("dni").disabled = false;
                document.getElementById("celular").disabled = false;
            }
        }
    </script>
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
                <li class="menu-header">Administración</li>
                <li><a href="${pageContext.request.contextPath}/usuario/listar" class="sidebar-link active"><i class="bi bi-people-fill"></i> Usuarios</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Alta de Usuario</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                <div class="row justify-content-center">
                    <div class="col-lg-8">
                        <div class="card border-0 shadow-sm rounded-4">
                            <div class="card-header bg-white p-4 border-bottom-0">
                                <h5 class="fw-bold m-0"><i class="bi bi-shield-lock text-primary me-2"></i>Crear Credenciales</h5>
                                <p class="text-muted small m-0">Configure el acceso para un empleado existente o registre uno nuevo</p>
                            </div>
                            
                            <div class="card-body p-4 pt-0">
                                <form action="${pageContext.request.contextPath}/usuario/registrar" method="post">
                                    
                                    <div class="bg-light p-3 rounded-3 mb-4">
                                        <label class="fw-bold small text-muted d-block mb-2">MÉTODO DE REGISTRO</label>
                                        <div class="d-flex gap-4">
                                            <div class="form-check">
                                                <input class="form-check-input" type="radio" id="radioExistente" name="tipoRegistro" value="existente" onclick="toggleEmpleadoForm()" checked>
                                                <label class="form-check-label" for="radioExistente">Vincular empleado existente</label>
                                            </div>
                                            <div class="form-check">
                                                <input class="form-check-input" type="radio" id="radioNuevo" name="tipoRegistro" value="nuevo" onclick="toggleEmpleadoForm()">
                                                <label class="form-check-label" for="radioNuevo">Registrar empleado nuevo</label>
                                            </div>
                                        </div>
                                    </div>
                                    
                                    <div id="seccionSeleccionar" class="mb-4 fade-in">
                                        <label for="idempleado" class="form-label fw-bold small text-muted">Seleccionar Empleado</label>
                                        <select id="idempleado" name="idempleado" class="form-select form-select-lg bg-white">
                                            <option value="">-- Seleccione de la lista --</option>
                                            <c:forEach var="empleado" items="${empleadosSinUsuario}">
                                                <option value="${empleado.idempleado}">
                                                    ${empleado.nombres} ${empleado.apellidos} (DNI: ${empleado.dni})
                                                </option>
                                            </c:forEach>
                                        </select>
                                        <div class="form-text">Solo aparecen empleados que aún no tienen usuario.</div>
                                    </div>
                                    
                                    <div id="seccionNuevo" class="mb-4 fade-in" style="display: none;">
                                        <h6 class="fw-bold text-primary mb-3">Datos Personales</h6>
                                        <div class="row">
                                            <div class="col-md-6 mb-3">
                                                <label class="form-label small text-muted">Nombres</label>
                                                <input type="text" id="nombres" name="nombres" class="form-control" disabled>
                                            </div>
                                            <div class="col-md-6 mb-3">
                                                <label class="form-label small text-muted">Apellidos</label>
                                                <input type="text" id="apellidos" name="apellidos" class="form-control" disabled>
                                            </div>
                                        </div>
                                        <div class="row">
                                            <div class="col-md-6 mb-3">
                                                <label class="form-label small text-muted">DNI</label>
                                                <input type="text" id="dni" name="dni" class="form-control" maxlength="8" disabled>
                                            </div>
                                            <div class="col-md-6 mb-3">
                                                <label class="form-label small text-muted">Celular</label>
                                                <input type="text" id="celular" name="celular" class="form-control" maxlength="12" disabled>
                                            </div>
                                        </div>
                                    </div>

                                    <hr class="border-secondary-subtle">

                                    <h6 class="fw-bold text-dark mb-3">Datos de Cuenta</h6>
                                    <div class="row">
                                        <div class="col-md-6 mb-3">
                                            <label for="nickname" class="form-label fw-bold small text-muted">Usuario (Nickname)</label>
                                            <input type="text" id="nickname" name="nickname" class="form-control bg-light border-0" required>
                                        </div>
                                        <div class="col-md-6 mb-3">
                                            <label for="rol" class="form-label fw-bold small text-muted">Rol / Permisos</label>
                                            <select id="rol" name="rol" class="form-select bg-light border-0" required>
                                                <option value="CENTRAL">CENTRAL (Operativo)</option>
                                                <option value="ADMINISTRADOR">ADMINISTRADOR (Total)</option>
                                            </select>
                                        </div>
                                        <div class="col-12 mb-4">
                                            <label for="password" class="form-label fw-bold small text-muted">Contraseña</label>
                                            <input type="password" id="password" name="password" class="form-control bg-light border-0" required>
                                        </div>
                                    </div>

                                    <c:if test="${not empty error}">
                                        <div class="alert alert-danger d-flex align-items-center mb-4">
                                            <i class="bi bi-exclamation-triangle-fill me-2"></i>${error}
                                        </div>
                                    </c:if>

                                    <div class="d-flex gap-2">
                                        <button type="submit" class="btn btn-primary px-4 py-2 rounded-pill fw-bold flex-grow-1">
                                            Confirmar Registro
                                        </button>
                                        <a href="${pageContext.request.contextPath}/usuario/listar" class="btn btn-light px-4 py-2 rounded-pill border">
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
</body>
</html>