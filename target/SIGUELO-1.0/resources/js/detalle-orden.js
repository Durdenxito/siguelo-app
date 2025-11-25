function iniciarMapasDeDetalle() {
                

                // 1. Buscamos TODOS los divs de mapa que hay en la página
                const mapas = document.querySelectorAll('.mapa-detalle-canvas');

                if (mapas.length === 0) {
                    
                    return;
                }

                

                // 2. Recorremos cada div de mapa encontrado
                mapas.forEach(function(mapDiv) {

                    // 3. Leemos el string de la ruta desde el atributo 'data-polyline'
                    const encodedPolyline = mapDiv.dataset.polyline;

                    // 4. Si este pedido no tiene ruta (es null o está vacío),
                    //    ocultamos la fila entera de la tabla.
                    if (!encodedPolyline || encodedPolyline.length === 0) {
                        
                        // mapDiv.closest('tr') busca la etiqueta <tr> "padre" más cercana
                        mapDiv.closest('tr').style.display = 'none'; 
                        return; // Vamos al siguiente mapa
                    }

                    // 5. Si hay ruta, creamos el mapa
                    const map = new google.maps.Map(mapDiv, {
                        zoom: 12, // Zoom por defecto
                        center: { lat: -12.046374, lng: -77.042793 } // Centro (se ajustará)
                    });

                    // 6. Creamos el objeto Polyline usando la librería 'geometry'
                    const routePath = new google.maps.Polyline({
                        path: google.maps.geometry.encoding.decodePath(encodedPolyline),
                        geodesic: true,
                        strokeColor: '#0000FF', // Línea azul
                        strokeOpacity: 0.8,
                        strokeWeight: 4
                    });

                    // 7. Dibujamos la línea en el mapa
                    routePath.setMap(map);

                    // 8. (Bonus) Ajustamos el zoom del mapa para que se vea toda la ruta
                    const bounds = new google.maps.LatLngBounds();
                    routePath.getPath().forEach(function(latLng) {
                        bounds.extend(latLng);
                    });
                    map.fitBounds(bounds);

                    
                });
            }

            // Usamos 'load' (sabemos que funciona bien)
            window.addEventListener('load', iniciarMapasDeDetalle);
            
            function cancelarOrdenCompleta(idorden) {
                if (!confirm('¿Estás seguro de cancelar esta orden y todos sus pedidos?\n\nEsta acción no se puede deshacer.')) {
                    return;
                }

                const form = document.createElement('form');
                form.method = 'POST';
                form.action = getContextPath() + '/orden/cancelar';

                const input = document.createElement('input');
                input.type = 'hidden';
                input.name = 'idorden';
                input.value = idorden;

                form.appendChild(input);
                document.body.appendChild(form);
                form.submit();
            }
            
            function eliminarPedido(idpedido, idorden) {
                if (!confirm('¿Eliminar este pedido?\n\nEl total de la orden se recalculará automáticamente.')) {
                    return;
                }

                const form = document.createElement('form');
                form.method = 'POST';
                form.action = getContextPath() + '/pedido/eliminar';

                const inputPedido = document.createElement('input');
                inputPedido.type = 'hidden';
                inputPedido.name = 'idpedido';
                inputPedido.value = idpedido;

                const inputOrden = document.createElement('input');
                inputOrden.type = 'hidden';
                inputOrden.name = 'idorden';
                inputOrden.value = idorden;

                form.appendChild(inputPedido);
                form.appendChild(inputOrden);
                document.body.appendChild(form);
                form.submit();
            }
            
            function marcarRecogido(idpedido) {
                if (!confirm('¿Marcar este pedido como RECOGIDO?\n\nSe registrará la fecha y hora actual.')) {
                    return;
                }

                const form = document.createElement('form');
                form.method = 'POST';
                form.action = getContextPath() + '/pedido/marcarRecogido';

                const input = document.createElement('input');
                input.type = 'hidden';
                input.name = 'idpedido';
                input.value = idpedido;

                form.appendChild(input);
                document.body.appendChild(form);
                form.submit();
            }
            
            function marcarEntregado(idpedido) {
                if (!confirm('¿Marcar este pedido como ENTREGADO?\n\nSe registrará la fecha y hora de entrega.\n\nSi es el último pedido pendiente, la orden se completará automáticamente.')) {
                    return;
                }

                const form = document.createElement('form');
                form.method = 'POST';
                form.action = getContextPath() + '/pedido/marcarEntregado';

                const input = document.createElement('input');
                input.type = 'hidden';
                input.name = 'idpedido';
                input.value = idpedido;

                form.appendChild(input);
                document.body.appendChild(form);
                form.submit();
            }
            
            function getContextPath() {
                return window.location.pathname.substring(0, window.location.pathname.indexOf("/", 2));
            }