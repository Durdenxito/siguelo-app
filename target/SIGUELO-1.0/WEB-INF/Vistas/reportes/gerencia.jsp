<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <title>Reportes Gerenciales | GoodFellas</title>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css">
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/dashboard.css">
    
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
    <script src="https://cdnjs.cloudflare.com/ajax/libs/html2pdf.js/0.10.1/html2pdf.bundle.min.js"></script>
    <style>
        /* Estilos exclusivos para el PDF o impresión */
        .pdf-header {
            display: none; /* Oculto en web, visible en PDF (lo activaremos por JS) */
            text-align: center;
            margin-bottom: 20px;
        }
        .pdf-header img {
            height: 50px;
        }

        /* ESTILOS PARA EL PDF */
        #area-reporte {
            background: white;
            padding: 20px;
        }

        .card {
            break-inside: avoid;
            margin-bottom: 30px !important;
            border: 1px solid #eee !important;
            box-shadow: none !important;
        }

        canvas {
            max-height: 300px !important;
            width: 100% !important;
        }

        .col-lg-6 {
            width: 100% !important;
            flex: 0 0 100% !important;
            max-width: 100% !important;
            display: block !important;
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
                <li class="menu-header">Navegación</li>
                <li><a href="${pageContext.request.contextPath}/dashboard" class="sidebar-link"><i class="bi bi-grid-1x2-fill"></i> Dashboard</a></li>
                
                <li class="menu-header">Administración</li>
                <li><a href="${pageContext.request.contextPath}/usuario/listar" class="sidebar-link"><i class="bi bi-people-fill"></i> Usuarios</a></li>
                <li><a href="${pageContext.request.contextPath}/empleados/listar" class="sidebar-link"><i class="bi bi-person-badge"></i> Empleados</a></li>
                <li><a href="${pageContext.request.contextPath}/reportes/gerencia" class="sidebar-link active"><i class="bi bi-graph-up-arrow"></i> Reportes</a></li>
            </ul>
        </nav>

        <main class="admin-content">
            <header class="topbar">
                <h5 class="fw-bold m-0 text-dark">Inteligencia de Negocio</h5>
                <div class="d-flex align-items-center">
                    <span class="fw-bold text-dark small me-2">${sessionScope.usuario.nickname}</span>
                    <div class="rounded-circle bg-light border d-flex align-items-center justify-content-center" style="width: 35px; height: 35px;">
                        <i class="bi bi-person-fill text-secondary"></i>
                    </div>
                </div>
            </header>

            <div class="p-4">
                
                <div class="card border-0 shadow-sm rounded-4 mb-4">
                    <div class="card-body p-4">
                        <form method="get" action="${pageContext.request.contextPath}/reportes/gerencia" class="row g-3 align-items-end">
                            <div class="col-md-4">
                                <label class="form-label small fw-bold text-muted">Fecha Inicio</label>
                                <input type="date" name="inicio" value="${inicio}" class="form-control" required>
                            </div>
                            <div class="col-md-4">
                                <label class="form-label small fw-bold text-muted">Fecha Fin</label>
                                <input type="date" name="fin" value="${fin}" class="form-control" required>
                            </div>
                            <div class="col-md-4 d-flex gap-2">
                                <button type="submit" class="btn btn-primary w-100 fw-bold">
                                    <i class="bi bi-funnel me-1"></i> Filtrar
                                </button>
                                <button type="button" onclick="generarPDF()" class="btn btn-danger w-100 fw-bold">
                                    <i class="bi bi-file-pdf-fill me-1"></i> PDF
                                </button>
                                <a href="${pageContext.request.contextPath}/reportes/gerencia" class="btn btn-light border w-100 text-muted">
                                    Limpiar
                                </a>
                            </div>
                        </form>
                    </div>
                </div>

                <div class="row g-4" id="area-reporte">
                    <div class="col-12 pdf-header" id="pdf-header-title" style="display:none;">
                        <h2 class="fw-bold text-primary">Reporte Gerencial GoodFellas</h2>
                        <p class="text-muted">Periodo: ${inicio} al ${fin}</p>
                        <hr>
                    </div>
                    
                    <div class="col-lg-6">
                        <div class="card border-0 shadow-sm rounded-4 h-100">
                            <div class="card-header bg-white p-4 border-bottom-0 d-flex justify-content-between align-items-center">
                                <h6 class="fw-bold m-0 text-dark">Rendimiento de Personal</h6>
                                <a href="${pageContext.request.contextPath}/reportes/gerencia/export?tipo=rendimiento&inicio=${inicio}&fin=${fin}" 
                                   class="btn btn-sm btn-outline-success rounded-pill px-3" title="Descargar Excel/CSV" data-html2canvas-ignore="true">
                                    <i class="bi bi-file-earmark-spreadsheet me-1"></i> Exportar
                                </a>
                            </div>
                            <div class="card-body p-4 pt-0" style="height: ${50 + (rendimiento.size() * 30)}px; min-height: 300px;">
                                <canvas id="chartRendimiento"></canvas>
                            </div>
                        </div>
                    </div>

                    <div class="col-lg-6">
                        <div class="card border-0 shadow-sm rounded-4 h-100">
                            <div class="card-header bg-white p-4 border-bottom-0 d-flex justify-content-between align-items-center">
                                <h6 class="fw-bold m-0 text-dark">Ingresos Diarios (S/)</h6>
                                <a href="${pageContext.request.contextPath}/reportes/gerencia/export?tipo=ingresos&inicio=${inicio}&fin=${fin}" 
                                   class="btn btn-sm btn-outline-success rounded-pill px-3" data-html2canvas-ignore="true">
                                    <i class="bi bi-file-earmark-spreadsheet me-1"></i> Exportar
                                </a>
                            </div>
                            <div class="card-body p-4 pt-0">
                                <canvas id="chartIngresos" style="max-height: 300px;"></canvas>
                            </div>
                        </div>
                    </div>

                    <div class="col-12">
                        <div class="card border-0 shadow-sm rounded-4">
                            <div class="card-header bg-white p-4 border-bottom-0 d-flex justify-content-between align-items-center">
                                <h6 class="fw-bold m-0 text-dark">KPI Mensual: Volumen vs Ingresos</h6>
                                <a href="${pageContext.request.contextPath}/reportes/gerencia/export?tipo=kpi&inicio=${inicio}&fin=${fin}" 
                                   class="btn btn-sm btn-outline-success rounded-pill px-3" data-html2canvas-ignore="true">
                                    <i class="bi bi-file-earmark-spreadsheet me-1"></i> Exportar
                                </a>
                            </div>
                            <div class="card-body p-4 pt-0">
                                <canvas id="chartKPI" style="max-height: 350px;"></canvas>
                            </div>
                        </div>
                    </div>

                </div>
            </div>
        </main>
    </div>

    <script>
        // --- CONFIGURACIÓN COMÚN ---
        Chart.defaults.font.family = "'Segoe UI', 'Helvetica', 'Arial', sans-serif";
        Chart.defaults.color = '#64748b';

        // 1. Rendimiento Repartidor
        const repCtx = document.getElementById('chartRendimiento');
        new Chart(repCtx, {
            type: 'bar',
            data: {
                labels: [
                    <c:forEach var="fila" items="${rendimiento}">'${fila.nombre}',</c:forEach>
                ],
                datasets: [
                    { label: 'Completadas', data: [<c:forEach var="fila" items="${rendimiento}">${fila.completadas},</c:forEach>], backgroundColor: '#10b981', borderRadius: 4 },
                    { label: 'Canceladas', data: [<c:forEach var="fila" items="${rendimiento}">${fila.canceladas},</c:forEach>], backgroundColor: '#ef4444', borderRadius: 4 },
                    { label: 'Ingresos (S/)', data: [<c:forEach var="fila" items="${rendimiento}">${fila.ingresos},</c:forEach>], backgroundColor: '#3b82f6', type: 'line', yAxisID: 'y1', tension: 0.3 }
                ]
            },
            options: {
                indexAxis: 'y',
                responsive: true,
                maintainAspectRatio: false,
                interaction: { mode: 'index', intersect: false },
                plugins: { legend: { position: 'bottom' } },
                scales: {
                    y: { beginAtZero: true, grid: { display: false } },
                    y1: { position: 'right', grid: { display: false } }
                }
            }
        });

        // 2. Ingresos Diarios
        const ingCtx = document.getElementById('chartIngresos');
        new Chart(ingCtx, {
            type: 'line',
            data: {
                labels: [<c:forEach var="fila" items="${ingresosDiarios}">'${fila.fecha}',</c:forEach>],
                datasets: [{
                    label: 'Ingresos (S/)',
                    data: [<c:forEach var="fila" items="${ingresosDiarios}">${fila.ingresos},</c:forEach>],
                    borderColor: '#0ea5e9',
                    backgroundColor: 'rgba(14, 165, 233, 0.1)',
                    fill: true,
                    tension: 0.4,
                    pointRadius: 4,
                    pointHoverRadius: 6
                }]
            },
            options: {
                responsive: true,
                plugins: { legend: { display: false } },
                scales: { y: { beginAtZero: true, grid: { color: '#f1f5f9' } }, x: { grid: { display: false } } }
            }
        });

        // 3. KPI Mensual
        const kpiCtx = document.getElementById('chartKPI');
        new Chart(kpiCtx, {
            type: 'bar',
            data: {
                labels: [<c:forEach var="fila" items="${kpiMensual}">'${fila.mes}',</c:forEach>],
                datasets: [
                    { label: 'Órdenes', data: [<c:forEach var="fila" items="${kpiMensual}">${fila.ordenes},</c:forEach>], backgroundColor: '#8b5cf6', borderRadius: 6, barPercentage: 0.6 },
                    { label: 'Ingresos (S/)', data: [<c:forEach var="fila" items="${kpiMensual}">${fila.ingresos},</c:forEach>], backgroundColor: '#f59e0b', type: 'line', yAxisID: 'y1', tension: 0.3, borderWidth: 3 }
                ]
            },
            options: {
                responsive: true,
                plugins: { legend: { position: 'top' } },
                scales: {
                    y: { beginAtZero: true, title: { display: true, text: 'Volumen Órdenes' } },
                    y1: { position: 'right', grid: { display: false }, title: { display: true, text: 'Total Soles' } }
                }
            }
        });
    </script>

    <script>
        function generarPDF() {
            const element = document.getElementById('area-reporte');
            const titulo = document.getElementById('pdf-header-title');
            titulo.style.display = 'block';
            document.body.classList.add('pdf-mode');

            const opt = {
                margin:       [0.5, 0.5, 0.5, 0.5],
                filename:     'Reporte_Gerencial_${inicio}_${fin}.pdf',
                image:        { type: 'jpeg', quality: 0.98 },
                html2canvas:  {
                    scale: 2,
                    useCORS: true,
                    scrollY: 0
                },
                jsPDF:        { unit: 'in', format: 'a4', orientation: 'portrait' },
                pagebreak:    { mode: ['avoid-all', 'css', 'legacy'] }
            };

            html2pdf().set(opt).from(element).save().then(function() {
                titulo.style.display = 'none';
                document.body.classList.remove('pdf-mode');
            });
        }
    </script>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>