<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Editar Pedido | GoodFellas</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/dashboard.css">
    
    <script src="https://maps.googleapis.com/maps/api/js?key=${GOOGLE_MAPS_API_KEY}&libraries=places,directions" defer></script>
    
    <script>
        const TARIFA_BASE = 4.00;
        const TARIFA_POR_KM = 1.25;
        let directionsService;
        let directionsRenderer;
        let map;

        function iniciarMapa() {
            if (typeof google === 'object' && typeof google.maps === 'object') {
                directionsService = new google.maps.DirectionsService();
                
                const mapCanvas = document.getElementById('map-editar');
                const inputRecojo = document.getElementById('direccionRecojo');
                const inputEntrega = document.getElementById('direccionEntrega');
                const btnCalcular = document.getElementById('btn-calcular');

                // Inicializar Mapa
                map = new google.maps.Map(mapCanvas, {
                    center: { lat: -12.046374, lng: -77.042793 },
                    zoom: 12,
                    disableDefaultUI: true, // Mapa más limpio
                    zoomControl: true
                });

                directionsRenderer = new google.maps.DirectionsRenderer();
                directionsRenderer.setMap(map);
                
                // Autocomplete
                const options = { componentRestrictions: { country: "pe" } };
                const acRecojo = new google.maps.places.Autocomplete(inputRecojo, options);
                const acEntrega = new google.maps.places.Autocomplete(inputEntrega, options);

                // Eventos
                btnCalcular.addEventListener('click', calcularRutaYPrecio);

                // Si ya existe una ruta guardada, la mostramos
                const rutaActual = document.getElementById('ruta').value;
                if (rutaActual && rutaActual.length > 0) {
                    mostrarRutaExistente(rutaActual);
                }
            }
        }
        
        function mostrarRutaExistente(encodedPolyline) {
            const routePath = new google.maps.Polyline({
                path: google.maps.geometry.encoding.decodePath(encodedPolyline),
                geodesic: true,
                strokeColor: '#0ea5e9', // Color celeste corporativo
                strokeOpacity: 0.8,
                strokeWeight: 5
            });
            routePath.setMap(map);
            
            const bounds = new google.maps.LatLngBounds();
            routePath.getPath().forEach((latLng) => bounds.extend(latLng));
            map.fitBounds(bounds);
        }
        
        function calcularRutaYPrecio() {
            const inputRecojo = document.getElementById('direccionRecojo');
            const inputEntrega = document.getElementById('direccionEntrega');
            const inputPrecio = document.getElementById('precio');
            const inputRuta = document.getElementById('ruta');
            
            if (!inputRecojo.value || !inputEntrega.value) {
                alert("Ingrese ambas direcciones.");
                return;
            }
            
            directionsService.route({
                origin: inputRecojo.value,
                destination: inputEntrega.value,
                travelMode: 'DRIVING'
            }, function(response, status) {
                if (status === 'OK') {
                    directionsRenderer.setDirections(response);
                    
                    const leg = response.routes[0].legs[0];
                    const distanciaKm = leg.distance.value / 1000;
                    const precio = TARIFA_BASE + (distanciaKm * TARIFA_POR_KM);
                    
                    inputPrecio.value = precio.toFixed(2);
                    inputRuta.value = response.routes[0].overview_polyline;
                } else {
                    alert('Error calculando ruta: ' + status);
                }
            });
        }
        
        window.addEventListener('load', iniciarMapa);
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
                <li class="menu-header">Operaciones</li>
                <li><a href="${pageContext.request.contextPath}/orden/listar" class="sidebar-link active"><i class="bi bi-box-seam"></i> Órdenes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Modificar Pedido</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <i class="bi bi-person-circle fs-4 text-secondary"></i>
                </div>
            </header>

            <div class="p-4">
                
                <div class="mb-3">
                    <a href="${pageContext.request.contextPath}/orden/detalle?idorden=${pedido.idorden}" class="text-decoration-none text-muted small">
                        <i class="bi bi-arrow-left me-1"></i> Volver al Detalle de Orden
                    </a>
                </div>

                <c:if test="${not empty error}">
                    <div class="alert alert-danger d-flex align-items-center mb-4 rounded-3 shadow-sm">
                        <i class="bi bi-exclamation-triangle-fill me-2"></i>
                        <div>${error}</div>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/pedido/actualizar" method="post">
                    <input type="hidden" name="idpedido" value="${pedido.idpedido}">
                    <input type="hidden" id="ruta" name="ruta" value="${pedido.ruta}">

                    <div class="row">
                        <div class="col-lg-5">
                            <div class="card border-0 shadow-sm rounded-4 h-100">
                                <div class="card-header bg-white p-4 border-bottom-0">
                                    <h6 class="fw-bold m-0 text-primary"><i class="bi bi-pencil-square me-2"></i>Datos del Paquete</h6>
                                </div>
                                <div class="card-body p-4 pt-0">
                                    
                                    <div class="mb-3">
                                        <label for="descripcion" class="form-label small fw-bold text-muted">Descripción</label>
                                        <textarea id="descripcion" name="descripcion" class="form-control bg-light border-0" rows="3" required>${pedido.descripcion}</textarea>
                                    </div>

                                    <hr class="border-secondary-subtle my-4">

                                    <div class="mb-3">
                                        <label for="direccionRecojo" class="form-label small fw-bold text-muted">Recojo</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-white"><i class="bi bi-geo-alt"></i></span>
                                            <input type="text" id="direccionRecojo" name="direccionRecojo" value="${pedido.direccionRecojo}" class="form-control" required>
                                        </div>
                                    </div>

                                    <div class="mb-4">
                                        <label for="direccionEntrega" class="form-label small fw-bold text-muted">Entrega</label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-white"><i class="bi bi-flag"></i></span>
                                            <input type="text" id="direccionEntrega" name="direccionEntrega" value="${pedido.direccionEntrega}" class="form-control" required>
                                        </div>
                                    </div>

                                    <button type="button" id="btn-calcular" class="btn btn-outline-primary w-100 mb-3 border-2 fw-bold">
                                        <i class="bi bi-arrow-repeat me-1"></i> Recalcular Ruta
                                    </button>

                                    <div class="mb-3">
                                        <label for="precio" class="form-label small fw-bold text-muted">Precio Actualizado (S/)</label>
                                        <input type="number" id="precio" name="precio" value="${pedido.precio}" class="form-control fw-bold text-end fs-5" step="0.01" min="0" readonly>
                                    </div>

                                    <button type="submit" class="btn btn-primary w-100 py-3 rounded-pill fw-bold shadow-sm mt-2">
                                        Guardar Cambios
                                    </button>
                                </div>
                            </div>
                        </div>

                        <div class="col-lg-7">
                            <div class="card border-0 shadow-sm rounded-4 h-100 overflow-hidden">
                                <div id="map-editar" style="height: 100%; min-height: 500px; width: 100%;"></div>
                            </div>
                        </div>
                    </div>
                </form>

            </div>
        </main>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>