/**
 * registrar-orden.js
 * Lógica para gestión de múltiples pedidos y mapas de Google
 */

let contadorPedidos = 1;

// 1. OBJETO GLOBAL: Aquí guardaremos las referencias de cada mapa
// Estructura: { 1: { map:Obj, renderer:Obj, service:Obj }, 2: { ... } }
const instanciasMapas = {}; 

document.addEventListener('DOMContentLoaded', function() {
    // Inicializamos el mapa del primer pedido que ya viene en el HTML
    initMap(1);
});

/**
 * Agrega un nuevo bloque de pedido (HTML)
 */
function agregarPedido() {
    contadorPedidos++;
    const id = contadorPedidos;
    const container = document.getElementById('pedidos-container');
    
    const nuevoPedido = document.createElement('div');
    nuevoPedido.className = 'pedido-item fade-in-up mt-4 pt-4 border-top';
    nuevoPedido.id = `pedido-${id}`;

    nuevoPedido.innerHTML = `
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h5 class="pedido-titulo fw-bold text-dark m-0">Pedido #${id}</h5>
            <button type="button" class="btn btn-sm btn-outline-danger" onclick="removerPedido(${id})">
                <i class="bi bi-trash"></i> Eliminar
            </button>
        </div>
        
        <div class="mb-3">
            <label class="form-label small fw-bold text-muted">Descripción del paquete</label>
            <textarea id="descripcion-${id}" name="descripcion[]" class="form-control bg-light border-0" rows="2" required></textarea>
        </div>

        <div class="row">
            <div class="col-lg-6">
                <div class="mb-3">
                    <label class="form-label small fw-bold text-muted">Dirección de Recojo</label>
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-geo-alt"></i></span>
                        <input type="text" id="recojo-${id}" name="direccionRecojo[]" class="form-control" required>
                    </div>
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-bold text-muted">Dirección de Entrega</label>
                    <div class="input-group">
                        <span class="input-group-text bg-white"><i class="bi bi-flag"></i></span>
                        <input type="text" id="entrega-${id}" name="direccionEntrega[]" class="form-control" required>
                    </div>
                </div>
                
                <button type="button" class="btn btn-outline-primary w-100 mb-3" onclick="calcularRuta(${id})">
                    <i class="bi bi-map me-1"></i> Calcular Ruta y Precio
                </button>

                <div class="mb-3">
                    <label class="form-label small fw-bold text-muted">Precio Sugerido (S/)</label>
                    <input type="number" id="precio-${id}" name="precio[]" class="form-control fw-bold text-end" step="0.01" min="0" readonly style="font-size: 1.2rem;">
                </div>
                <input type="hidden" id="ruta-${id}" name="ruta_polyline[]">
            </div>
            
            <div class="col-lg-6">
                <div class="map-canvas shadow-sm border" id="map-${id}" style="height: 300px; width: 100%; border-radius: 12px; background-color: #e9ecef;"></div>
            </div>
        </div>
    `;

    container.appendChild(nuevoPedido);

    // Inicializamos el mapa para este nuevo ID
    initMap(id);
    renumerarPedidos();
}

/**
 * Elimina pedido y limpia memoria
 */
function removerPedido(id) {
    const elemento = document.getElementById(`pedido-${id}`);
    if (elemento) {
        elemento.remove();
        delete instanciasMapas[id];
        renumerarPedidos();
    }
}

function renumerarPedidos() {
    const pedidos = document.querySelectorAll('.pedido-item');
    pedidos.forEach((pedido, index) => {
        const numeroVisual = index + 1;
        const titulo = pedido.querySelector('.pedido-titulo');
        if (titulo) {
            titulo.textContent = `Pedido #${numeroVisual}`;
        }
    });
}

/**
 * Inicializa Mapa y guarda referencias en el objeto global
 */
function initMap(id) {
    const mapElement = document.getElementById(`map-${id}`);
    if(!mapElement) return;

    const lima = { lat: -12.0464, lng: -77.0428 };
    
    // Crear instancias de Google Maps
    const map = new google.maps.Map(mapElement, {
        zoom: 12,
        center: lima,
        disableDefaultUI: true,
        zoomControl: true
    });

    const directionsService = new google.maps.DirectionsService();
    const directionsRenderer = new google.maps.DirectionsRenderer({
        map: map, // Vinculamos el renderer a este mapa
        draggable: false
    });

    // 2. GUARDADO: Aquí ocurre la magia.
    // Guardamos todo en nuestro objeto global usando el ID como clave.
    instanciasMapas[id] = {
        map: map,
        renderer: directionsRenderer,
        service: directionsService
    };

    // Configurar Autocomplete
    const inputRecojo = document.getElementById(`recojo-${id}`);
    const inputEntrega = document.getElementById(`entrega-${id}`);
    
    if(inputRecojo && inputEntrega) {
        new google.maps.places.Autocomplete(inputRecojo);
        new google.maps.places.Autocomplete(inputEntrega);
    }
    
    // Si es el pedido estático #1, asignamos el evento al botón manualmente
    const btnCalcular = document.getElementById(`btn-calcular-${id}`);
    if(btnCalcular) {
        btnCalcular.onclick = function() { calcularRuta(id); };
    }
}

/**
 * Calcula ruta recuperando las instancias del objeto global
 */
function calcularRuta(id) {
    // 3. RECUPERACIÓN: Buscamos las herramientas guardadas para este ID
    const instancia = instanciasMapas[id];
    
    if (!instancia) {
        return;
    }

    const origen = document.getElementById(`recojo-${id}`).value;
    const destino = document.getElementById(`entrega-${id}`).value;

    if (!origen || !destino) {
        alert("Por favor ingrese ambas direcciones.");
        return;
    }

    // Usamos el servicio y renderer ESPECÍFICOS de este pedido
    instancia.service.route({
        origin: origen,
        destination: destino,
        travelMode: google.maps.TravelMode.DRIVING
    }, function(response, status) {
        if (status === 'OK') {
            // Dibujamos la línea azul en el mapa correcto
            instancia.renderer.setDirections(response);

            // Cálculos
            const route = response.routes[0].legs[0];
            const distanciaKm = route.distance.value / 1000;

            const base = 5;
            const total = distanciaKm <= 2.5 ? base : base + Math.floor((distanciaKm - 2.5) + 1e-9);

            document.getElementById(`precio-${id}`).value = total.toFixed(2);
            const encoded = google.maps.geometry.encoding.encodePath(response.routes[0].overview_path);
            document.getElementById(`ruta-${id}`).value = encoded;
            
        } else {
            alert('No se pudo calcular la ruta: ' + status);
        }
    });
}