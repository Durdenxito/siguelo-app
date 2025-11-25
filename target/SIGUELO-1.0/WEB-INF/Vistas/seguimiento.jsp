<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>GoodFellas</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/leaflet.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
</head>
<body>

    <div class="bg-sky-gradient"></div>

    <div class="d-flex flex-column min-vh-100">

        <jsp:include page="/WEB-INF/Vistas/includes/header.jsp" />

        <div class="container py-5 flex-grow-1">
            
            <c:if test="${empty orden}">
                <div class="row justify-content-center align-items-center" style="min-height: 65vh;">
                    <div class="col-lg-7">
                        <div class="text-center mb-4">
                            <div class="bg-white p-4 rounded-circle d-inline-block shadow-sm mb-3">
                                <i class="bi bi-box-seam text-primary display-4"></i>
                            </div>
                            <h1 class="fw-bold mb-2">Rastrea tu envío</h1>
                            <p class="text-muted fs-5">Ingresa el código de seguimiento para localizar tu paquete.</p>
                        </div>

                        <div class="search-card">
                            <form method="POST" action="${pageContext.request.contextPath}/orden/seguimiento">
                                <div class="input-courier-group">
                                    <i class="bi bi-upc-scan ms-3 text-muted fs-5"></i>
                                    <input type="text" name="codigoSeguimiento" 
                                           class="input-courier" 
                                           placeholder="Ej: GDFZ-12345" 
                                           autocomplete="off" required autofocus>
                                    <button class="btn-search-courier" type="submit">
                                        <i class="bi bi-search me-2"></i>Buscar
                                    </button>
                                </div>
                            </form>
                        </div>

                        <c:if test="${not empty error}">
                            <div class="alert alert-light text-danger border-danger mt-4 text-center shadow-sm rounded-4">
                                <i class="bi bi-exclamation-circle-fill me-2"></i> ${error}
                            </div>
                        </c:if>
                    </div>
                </div>
            </c:if>

            <c:if test="${not empty orden}">
                
                <div class="d-flex justify-content-between align-items-center mb-4">
                    <a href="${pageContext.request.contextPath}/orden/seguimiento" class="text-decoration-none text-muted">
                        <i class="bi bi-arrow-left me-1"></i> Volver a buscar
                    </a>
                    <span class="badge bg-white text-dark border shadow-sm px-3 py-2 rounded-pill">
                        <i class="bi bi-calendar3 me-1"></i> Hoy
                    </span>
                </div>

                <div class="row g-4">
                    <div class="col-lg-4">
                        <div class="card-courier p-4 h-100">
                            <div class="d-flex justify-content-between align-items-start mb-2">
                                <div>
                                    <small class="text-muted text-uppercase">Código de Guía</small>
                                    <h4 class="fw-bold text-primary mt-1">#${orden.codigoSeguimiento}</h4>
                                </div>
                                <i class="bi bi-qr-code text-muted fs-3"></i>
                            </div>

                            <div class="timeline-courier mb-5">
                                <div class="tl-item ${orden.estado == 'RECIBIDO' || orden.estado == 'EN_PROCESO' || orden.estado == 'COMPLETADO' ? 'completed' : ''}">
                                    <div class="tl-dot"><i class="bi bi-box"></i></div>
                                    <small class="fw-bold d-block text-muted">Admitido</small>
                                </div>
                                <div class="tl-item ${orden.estado == 'EN_PROCESO' ? 'active' : (orden.estado == 'COMPLETADO' ? 'completed' : '')}">
                                    <div class="tl-dot"><i class="bi bi-truck"></i></div>
                                    <small class="fw-bold d-block text-muted">En Ruta</small>
                                </div>
                                <div class="tl-item ${orden.estado == 'COMPLETADO' ? 'completed' : ''}">
                                    <div class="tl-dot"><i class="bi bi-house-check"></i></div>
                                    <small class="fw-bold d-block text-muted">Entregado</small>
                                </div>
                            </div>

                            <div class="bg-light rounded-4 p-3 mb-3">
                                <div class="d-flex align-items-center">
                                    <div class="bg-white p-2 rounded-circle me-3 shadow-sm">
                                        <i class="bi bi-person-fill text-primary fs-5"></i>
                                    </div>
                                    <div>
                                        <small class="text-muted d-block">Conductor</small>
                                        <span class="fw-bold text-dark" id="repartidor-id">
                                            <c:choose>
                                                <c:when test="${not empty repartidor}">${repartidor.nombres} ${repartidor.apellidos}</c:when>
                                                <c:otherwise>Asignando...</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <div class="bg-light rounded-4 p-3">
                                <div class="d-flex align-items-center">
                                    <div class="bg-white p-2 rounded-circle me-3 shadow-sm">
                                        <i class="bi bi-clock-fill text-primary fs-5"></i>
                                    </div>
                                    <div>
                                        <small class="text-muted d-block">Última actualización</small>
                                        <span class="fw-bold text-dark" id="ultima-actualizacion">--:--</span>
                                    </div>
                                </div>
                            </div>

                        </div>
                    </div>

                    <div class="col-lg-8">
                        <div class="card-courier h-100 p-1">
                            <c:choose>
                                <c:when test="${orden.estado == 'EN_PROCESO'}">
                                    <div style="position: relative; height: 100%; min-height: 500px; border-radius: 15px; overflow: hidden;">
                                        <div id="map" style="height: 100%; width: 100%;"></div>
                                        
                                        <div id="loading-spinner" class="position-absolute bottom-0 start-50 translate-middle-x mb-4 bg-white px-4 py-2 rounded-pill shadow text-center" style="z-index: 1000;">
                                            <div class="spinner-border spinner-border-sm text-primary me-2" role="status"></div>
                                            <small class="fw-bold text-primary">Conectando con unidad...</small>
                                        </div>
                                    </div>
                                </c:when>
                                <c:when test="${orden.estado == 'COMPLETADO'}">
                                    <div class="d-flex flex-column align-items-center justify-content-center h-100 py-5">
                                        <img src="${pageContext.request.contextPath}/resources/images/delivered.png" alt="Entregado" style="max-width: 150px; opacity: 0.8;" onerror="this.style.display='none'">
                                        <i class="bi bi-check-circle-fill text-primary mb-3 display-3" style="display: block;"></i>
                                        <h3 class="fw-bold">Paquete Entregado</h3>
                                        <p class="text-muted">Gracias por confiar en nosotros.</p>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="d-flex flex-column align-items-center justify-content-center h-100 py-5 text-center">
                                        <div class="bg-light p-4 rounded-circle mb-3">
                                            <i class="bi bi-box-seam text-muted display-4"></i>
                                        </div>
                                        <h4 class="fw-bold">En Almacén</h4>
                                        <p class="text-muted">Tu paquete está siendo preparado para su salida.</p>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </c:if>

        </div> 
        <jsp:include page="/WEB-INF/Vistas/includes/footer.jsp" />

    </div> <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/resources/js/leaflet.js"></script>
    <script src="${pageContext.request.contextPath}/resources/js/seguimiento.js"></script>

    <c:if test="${not empty orden and orden.estado == 'EN_PROCESO'}">
        <script>
            document.addEventListener('DOMContentLoaded', function() {
                iniciarSeguimiento('${orden.codigoSeguimiento}', '${pageContext.request.contextPath}');
            });
        </script>
    </c:if>

</body>
</html>