
let map = null;
let deliveryMarker = null;
let routeLine = null;
let routeCoordinates = [];
let trackingInterval = null;

// Configuración de íconos
const deliveryIconConfig = (contextPath) => L.icon({
    iconUrl: `${contextPath}/resources/images/marker-icon.png`, // Asegúrate de tener esta imagen
    shadowUrl: `${contextPath}/resources/images/marker-shadow.png`, // Y esta sombra (opcional)
    iconSize: [25, 41],
    iconAnchor: [12, 41],
    popupAnchor: [1, -34],
    shadowSize: [41, 41]
});

function decodePolyline(str, precision) {
    var index = 0,
        lat = 0,
        lng = 0,
        coordinates = [],
        shift = 0,
        result = 0,
        byte = null,
        latitude_change,
        longitude_change,
        factor = Math.pow(10, precision || 5);

    if (!str) return [];

    while (index < str.length) {
        byte = null;
        shift = 0;
        result = 0;

        do {
            byte = str.charCodeAt(index++) - 63;
            result |= (byte & 0x1f) << shift;
            shift += 5;
        } while (byte >= 0x20);

        latitude_change = ((result & 1) ? ~(result >> 1) : (result >> 1));
        shift = result = 0;

        do {
            byte = str.charCodeAt(index++) - 63;
            result |= (byte & 0x1f) << shift;
            shift += 5;
        } while (byte >= 0x20);

        longitude_change = ((result & 1) ? ~(result >> 1) : (result >> 1));
        lat += latitude_change;
        lng += longitude_change;

        coordinates.push([lat / factor, lng / factor]);
    }

    return coordinates;
}

function iniciarSeguimiento(codigoSeguimiento, contextPath) {
    
    
    // 1. Inicializar Mapa
    map = L.map('map').setView([-12.0464, -77.0428], 13); // Coordenadas default (Lima)
    
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors',
        maxZoom: 19
    }).addTo(map);

    // 2. Función de actualización
    const actualizarUbicacion = () => {
        const endpoint = `${contextPath}/orden/tracking/ubicacion?codigo=${encodeURIComponent(codigoSeguimiento)}`;
        
        fetch(endpoint)
            .then(response => response.json())
            .then(data => {
                // Ocultar spinner de carga si existe
                const spinner = document.getElementById('loading-spinner');
                if (spinner) spinner.style.display = 'none';

                if (data && data.estado === 'COMPLETADO') {
                    if (trackingInterval) clearInterval(trackingInterval);
                    location.reload();
                    return;
                }

                if (data.error) {
                    
                    return;
                }

                // Actualizar textos en el DOM
                if(document.getElementById('repartidor-id')) {
                    document.getElementById('repartidor-id').textContent = data.idrepartidor || 'No asignado';
                }
                
                // Actualizar hora
                const now = new Date();
                if(document.getElementById('ultima-actualizacion')) {
                    document.getElementById('ultima-actualizacion').textContent = now.toLocaleTimeString();
                }

                if (data.rutasPlaneadas && data.rutasPlaneadas.length > 0 && !window.rutasDibujadas) {
                    data.rutasPlaneadas.forEach(rutaString => {
                        try {
                            let coordenadas = decodePolyline(rutaString);
                            if (coordenadas.length > 0) {
                                L.polyline(coordenadas, {
                                    color: '#ffffff',
                                    weight: 6,
                                    dashArray: '10, 15',
                                    opacity: 0.95
                                }).addTo(map);
                            }
                        } catch (e) {
                            
                        }
                    });
                    window.rutasDibujadas = true;
                }

                // Lógica de Mapa
                if (data.last && data.last.lat && data.last.lng) {
                    const lat = data.last.lat;
                    const lng = data.last.lng;

                    // Mover o crear marcador
                    if (deliveryMarker) {
                        deliveryMarker.setLatLng([lat, lng]);
                    } else {
                        deliveryMarker = L.marker([lat, lng], { icon: deliveryIconConfig(contextPath) })
                            .addTo(map)
                            .bindPopup(`<strong>🚚 En camino</strong><br>Orden: ${codigoSeguimiento}`);
                        
                        // Centrar mapa en la primera carga
                        map.setView([lat, lng], 15);
                    }

                    if (data.path && Array.isArray(data.path)) {
                        routeCoordinates = data.path.map(p => [p.lat, p.lng]);
                    } else {
                        routeCoordinates.push([lat, lng]);
                    }

                    if (routeLine) {
                        routeLine.setLatLngs(routeCoordinates);
                    } else {
                        routeLine = L.polyline(routeCoordinates, {
                            color: '#3b82f6',
                            weight: 5,
                            opacity: 0.8,
                            lineCap: 'round'
                        }).addTo(map);
                    }
                }
            })
            .catch(error => {
                const spinner = document.getElementById('loading-spinner');
                if (spinner) spinner.innerHTML = '<small class="text-danger">Error de conexión</small>';
            });
    };

    // 3. Ejecutar inmediatamente y luego cada 5 segundos
    actualizarUbicacion();
    trackingInterval = setInterval(actualizarUbicacion, 5000);
}

// Limpiar intervalo si el usuario cambia de página (opcional, buena práctica en SPAs)
window.onbeforeunload = function() {
    if (trackingInterval) clearInterval(trackingInterval);
};