<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Nueva Orden | GoodFellas</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/dashboard.css">
    
    <script src="https://maps.googleapis.com/maps/api/js?key=${GOOGLE_MAPS_API_KEY}&libraries=places,geometry" defer></script>
    <script src="${pageContext.request.contextPath}/resources/js/registrar-orden.js" defer></script>

    <style>
        /* Estilos específicos para el mapa dentro de Bootstrap */
        .map-canvas {
            height: 300px;
            width: 100%;
            border-radius: 12px;
            margin-top: 15px;
            background-color: #e9ecef;
        }
        .pedido-item {
            border-left: 4px solid var(--brand-primary);
            padding-left: 1.5rem;
            margin-bottom: 2rem;
        }
    </style>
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
                <h5 class="fw-bold m-0 text-dark">Registrar Orden</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                <form action="${pageContext.request.contextPath}/orden/registrar" method="post" accept-charset="UTF-8">
                    
                    <div class="card border-0 shadow-sm rounded-4 mb-4">
                        <div class="card-header bg-white p-4 border-bottom-0">
                            <h6 class="fw-bold m-0 text-primary"><i class="bi bi-person-lines-fill me-2"></i>Datos del Cliente</h6>
                        </div>
                        <div class="card-body p-4 pt-0">
                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label class="form-label small fw-bold text-muted">Celular</label>
                                    <input type="text" id="celular" name="celular" class="form-control" maxlength="9" inputmode="numeric" pattern="9\d{8}" title="Debe ser 9 dígitos y empezar con 9" placeholder="Ej: 999888777" required>
                                    <div class="form-text">Debe ser un número de 9 dígitos que empiece con 9.</div>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label class="form-label small fw-bold text-muted">Nombre del Cliente</label>
                                    <input type="text" id="nombreCliente" name="nombreCliente" class="form-control" pattern="[A-Za-zÁÉÍÓÚáéíóúÑñ\s]+" title="Solo letras y espacios, incluye tildes y ñ" required>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="card border-0 shadow-sm rounded-4 mb-4">
                        <div class="card-header bg-white p-4 border-bottom-0 d-flex justify-content-between">
                            <h6 class="fw-bold m-0 text-primary"><i class="bi bi-box-seam me-2"></i>Detalle de Pedidos</h6>
                        </div>
                        
                        <div class="card-body p-4 pt-0">
                            <div id="pedidos-container">
                                <div class="pedido-item" id="pedido-1">
                                    <div class="d-flex justify-content-between align-items-center mb-3">
                                        <h5 class="fw-bold text-dark m-0 pedido-titulo">Pedido #1</h5>
                                    </div>
                                    
                                    <div class="mb-3">
                                        <label class="form-label small fw-bold text-muted">Descripción del paquete</label>
                                        <textarea id="descripcion-1" name="descripcion[]" class="form-control bg-light border-0" rows="2" required></textarea>
                                    </div>

                                    <div class="row">
                                        <div class="col-lg-6">
                                            <div class="mb-3">
                                                <label class="form-label small fw-bold text-muted">Dirección de Recojo</label>
                                                <div class="input-group">
                                                    <span class="input-group-text bg-white"><i class="bi bi-geo-alt"></i></span>
                                                    <input type="text" id="recojo-1" name="direccionRecojo[]" class="form-control" required>
                                                </div>
                                            </div>
                                            <div class="mb-3">
                                                <label class="form-label small fw-bold text-muted">Dirección de Entrega</label>
                                                <div class="input-group">
                                                    <span class="input-group-text bg-white"><i class="bi bi-flag"></i></span>
                                                    <input type="text" id="entrega-1" name="direccionEntrega[]" class="form-control" required>
                                                </div>
                                            </div>
                                            
                                            <button type="button" id="btn-calcular-1" class="btn btn-outline-primary w-100 mb-3 btn-calculate-route">
                                                <i class="bi bi-map me-1"></i> Calcular Ruta y Precio
                                            </button>

                                            <div class="mb-3">
                                                <label class="form-label small fw-bold text-muted">Precio Sugerido (S/)</label>
                                                <input type="number" id="precio-1" name="precio[]" class="form-control fw-bold text-end" step="0.01" min="0" readonly style="font-size: 1.2rem;">
                                            </div>
                                            <input type="hidden" id="ruta-1" name="ruta_polyline[]">
                                        </div>
                                        
                                        <div class="col-lg-6">
                                            <div class="map-canvas shadow-sm border" id="map-1"></div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <button type="button" onclick="agregarPedido()" class="btn btn-light border w-100 py-2 fw-bold text-primary mt-3 btn-add-pedido">
                                <i class="bi bi-plus-circle me-1"></i> Agregar otro pedido
                            </button>
                        </div>
                    </div>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger shadow-sm border-0 mb-4">${error}</div>
                    </c:if>

                    <div class="d-flex gap-2 justify-content-end">
                        <a href="${pageContext.request.contextPath}/orden/listar" class="btn btn-light border rounded-pill px-4">Cancelar</a>
                        <button type="submit" class="btn btn-primary rounded-pill px-5 fw-bold shadow-sm btn-submit">
                            Registrar Orden
                        </button>
                    </div>

                </form>
            </div>
        </main>
    </div>
</body>
</html>
