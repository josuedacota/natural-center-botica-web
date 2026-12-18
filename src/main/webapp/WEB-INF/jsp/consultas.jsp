<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
    <%@ include file="header.jspf" %>
        <h1>Consultas y estadísticas</h1>
        <p class="muted">${base == '/vendedor/consultas' ? 'Solo de tu sucursal. ' : ''}Los pedidos cancelados no
            cuentan como venta (excepto en la consulta por estado).</p>
        <c:if test="${not empty error}">
            <p class="alert" role="alert">
                <c:out value="${error}" />
            </p>
        </c:if>
        <div class="consulta-filtros">
            <form class="filtros" method="get" action="${ctx}${base}">
                <label>Desde<input type="date" name="desde" value="<c:out value='${param.desde}'/>"></label>
                <label>Hasta<input type="date" name="hasta" value="<c:out value='${param.hasta}'/>"></label>
                <label>Cliente (consulta 10)<select name="cliente">
                        <option value="">Elige un cliente</option>
                        <c:forEach var="c" items="${clientes}">
                            <option value="${c.id}" ${param.cliente==c.id ? 'selected' : '' }>
                                <c:out value="${c.nombre}" /> (
                                <c:out value="${c.correo}" />)
                            </option>
                        </c:forEach>
                    </select></label>
                <button class="btn">Consultar</button>
                <a class="btn ghost" href="${ctx}${base}">Limpiar</a>
                <a class="btn ghost"
                    href="${ctx}/pdf/ventas?desde=<c:out value='${param.desde}'/>&hasta=<c:out value='${param.hasta}'/>"
                    target="_blank" rel="noopener">Reporte de ventas PDF</a>
            </form>
            <c:if test="${param.correo == 'ok'}">
                <p class="okbox" role="status">Reporte enviado por correo.</p>
            </c:if>
            <c:if test="${param.correo == 'nosmtp'}">
                <p class="alert" role="alert">El envío por correo no está configurado en el servidor.</p>
            </c:if>
            <c:if test="${param.correo == 'invalido'}">
                <p class="alert" role="alert">Escribe un correo válido.</p>
            </c:if>
            <c:if test="${param.correo == 'error'}">
                <p class="alert" role="alert">No se pudo enviar el correo. Revisa la configuración SMTP.</p>
            </c:if>
            <form class="filtros correo" method="post"
                action="${ctx}${base == '/vendedor/reportes' || base == '/vendedor/consultas' ? '/vendedor' : '/admin'}/enviar-reporte">
                <input type="hidden" name="desde" value="<c:out value='${param.desde}'/>"><input type="hidden"
                    name="hasta" value="<c:out value='${param.hasta}'/>">
                <label>Enviar reporte PDF por correo<input type="email" name="correo" placeholder="Vacío = a mi correo"
                        maxlength="120"></label>
                <button class="btn">Enviar</button>
            </form>
        </div>
        <nav class="indice" aria-label="Consultas">
            <a href="#q1"><span class="n">1</span>Más vendidos</a><a href="#q2"><span class="n">2</span>Por
                sucursal</a><a href="#q3"><span class="n">3</span>Por categoría</a><a href="#q4"><span
                    class="n">4</span>Por mes</a><a href="#q5"><span class="n">5</span>Clientes</a>
            <a href="#q6"><span class="n">6</span>Pocas existencias</a><a href="#q7"><span class="n">7</span>Por
                estado</a><a href="#q8"><span class="n">8</span>Por entrega</a><a href="#q9"><span class="n">9</span>Con
                descuento</a><a href="#q10"><span class="n">10</span>Pedidos de un cliente</a>
        </nav>

        <section class="consulta grafico" id="q1">
            <h2><span class="n">1</span> Productos más vendidos</h2>
            <c:choose>
                <c:when test="${empty q45}">
                    <p class="muted">No hay ventas en este rango.</p>
                </c:when>
                <c:otherwise>
                    <div class="chartbox"><canvas id="gBarras" role="img"
                            aria-label="Gráfico de barras: productos más vendidos"></canvas></div>
                    <div class="tablewrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Producto</th>
                                    <th>Unidades</th>
                                    <th>Valor</th>
                                </tr>
                            </thead>
                            <c:forEach var="r" items="${q45}">
                                <tr>
                                    <td>
                                        <c:out value="${r.nombre}" />
                                    </td>
                                    <td>${r.unidades}</td>
                                    <td>
                                        <fmt:formatNumber value="${r.valor}" type="currency" currencySymbol="$"
                                            maxFractionDigits="0" />
                                    </td>
                                </tr>
                            </c:forEach>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="consulta" id="q2">
            <h2><span class="n">2</span> Ventas por sucursal</h2>
            <div class="tablewrap">
                <table>
                    <thead>
                        <tr>
                            <th>Sucursal</th>
                            <th>Pedidos</th>
                            <th>Total vendido</th>
                        </tr>
                    </thead>
                    <c:forEach var="r" items="${q46}">
                        <tr>
                            <td>
                                <c:out value="${r.sucursal}" />
                            </td>
                            <td>${r.pedidos}</td>
                            <td>
                                <fmt:formatNumber value="${r.total}" type="currency" currencySymbol="$"
                                    maxFractionDigits="0" />
                            </td>
                        </tr>
                    </c:forEach>
                </table>
            </div>
        </section>

        <section class="consulta grafico" id="q3">
            <h2><span class="n">3</span> Ventas por categoría</h2>
            <c:choose>
                <c:when test="${empty q47}">
                    <p class="muted">No hay ventas en este rango.</p>
                </c:when>
                <c:otherwise>
                    <div class="chartbox chart-pie"><canvas id="gCircular" role="img"
                            aria-label="Gráfico circular: ventas por categoría"></canvas></div>
                    <div class="tablewrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Categoría</th>
                                    <th>Unidades</th>
                                    <th>Valor</th>
                                </tr>
                            </thead>
                            <c:forEach var="r" items="${q47}">
                                <tr>
                                    <td>
                                        <c:out value="${r.categoria}" />
                                    </td>
                                    <td>${r.unidades}</td>
                                    <td>
                                        <fmt:formatNumber value="${r.valor}" type="currency" currencySymbol="$"
                                            maxFractionDigits="0" />
                                    </td>
                                </tr>
                            </c:forEach>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="consulta grafico" id="q4">
            <h2><span class="n">4</span> Ventas por mes</h2>
            <c:choose>
                <c:when test="${empty q48}">
                    <p class="muted">No hay ventas en este rango.</p>
                </c:when>
                <c:otherwise>
                    <div class="chartbox"><canvas id="gLineas" role="img"
                            aria-label="Gráfico de líneas: ventas por mes"></canvas></div>
                    <div class="tablewrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Mes</th>
                                    <th>Pedidos</th>
                                    <th>Total vendido</th>
                                </tr>
                            </thead>
                            <c:forEach var="r" items="${q48}">
                                <tr>
                                    <td>${r.mes}</td>
                                    <td>${r.pedidos}</td>
                                    <td>
                                        <fmt:formatNumber value="${r.total}" type="currency" currencySymbol="$"
                                            maxFractionDigits="0" />
                                    </td>
                                </tr>
                            </c:forEach>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="consulta" id="q5">
            <h2><span class="n">5</span> Clientes que más compran</h2>
            <c:if test="${empty q49}">
                <p class="muted">No hay compras en este rango.</p>
            </c:if>
            <c:if test="${not empty q49}">
                <div class="tablewrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Cliente</th>
                                <th>Correo</th>
                                <th>Pedidos</th>
                                <th>Total comprado</th>
                            </tr>
                        </thead>
                        <c:forEach var="r" items="${q49}">
                            <tr>
                                <td>
                                    <c:out value="${r.nombre}" />
                                </td>
                                <td>
                                    <c:out value="${r.correo}" />
                                </td>
                                <td>${r.pedidos}</td>
                                <td>
                                    <fmt:formatNumber value="${r.total}" type="currency" currencySymbol="$"
                                        maxFractionDigits="0" />
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </div>
            </c:if>
        </section>

        <section class="consulta" id="q6">
            <h2><span class="n">6</span> Productos agotados o con pocas existencias <small>(5 unidades o menos)</small>
            </h2>
            <c:if test="${empty q50}">
                <p class="muted">Ningún producto tiene pocas existencias.</p>
            </c:if>
            <c:if test="${not empty q50}">
                <div class="tablewrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Sucursal</th>
                                <th>Producto</th>
                                <th>Existencias</th>
                            </tr>
                        </thead>
                        <c:forEach var="r" items="${q50}">
                            <tr>
                                <td>
                                    <c:out value="${r.sucursal}" />
                                </td>
                                <td>
                                    <c:out value="${r.producto}" />
                                </td>
                                <td class="${r.stock == 0 ? 'no' : ''}">${r.stock == 0 ? 'Agotado' : r.stock}</td>
                            </tr>
                        </c:forEach>
                    </table>
                </div>
            </c:if>
        </section>

        <section class="consulta" id="q7">
            <h2><span class="n">7</span> Pedidos según su estado</h2>
            <c:if test="${empty q51}">
                <p class="muted">No hay pedidos en este rango.</p>
            </c:if>
            <c:if test="${not empty q51}">
                <div class="tablewrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Estado</th>
                                <th>Pedidos</th>
                                <th>Total</th>
                            </tr>
                        </thead>
                        <c:forEach var="r" items="${q51}">
                            <tr>
                                <td>${r.estado}</td>
                                <td>${r.pedidos}</td>
                                <td>
                                    <fmt:formatNumber value="${r.total}" type="currency" currencySymbol="$"
                                        maxFractionDigits="0" />
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </div>
            </c:if>
        </section>

        <section class="consulta" id="q8">
            <h2><span class="n">8</span> Pedidos por tipo de entrega</h2>
            <c:if test="${empty q52}">
                <p class="muted">No hay pedidos en este rango.</p>
            </c:if>
            <c:if test="${not empty q52}">
                <div class="tablewrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Entrega</th>
                                <th>Pedidos</th>
                                <th>Total</th>
                            </tr>
                        </thead>
                        <c:forEach var="r" items="${q52}">
                            <tr>
                                <td>${r.entrega}</td>
                                <td>${r.pedidos}</td>
                                <td>
                                    <fmt:formatNumber value="${r.total}" type="currency" currencySymbol="$"
                                        maxFractionDigits="0" />
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </div>
            </c:if>
        </section>

        <section class="consulta" id="q9">
            <h2><span class="n">9</span> Productos con descuento vigente</h2>
            <c:if test="${empty q53}">
                <p class="muted">Hoy no hay descuentos vigentes.</p>
            </c:if>
            <c:if test="${not empty q53}">
                <div class="tablewrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Producto</th>
                                <th>Descuento</th>
                                <th>Vigente hasta</th>
                                <th>Precio</th>
                                <th>Precio final</th>
                            </tr>
                        </thead>
                        <c:forEach var="r" items="${q53}">
                            <tr>
                                <td>
                                    <c:out value="${r.nombre}" />
                                </td>
                                <td>${r.porcentaje}%</td>
                                <td>${r.fecha_fin}</td>
                                <td>
                                    <fmt:formatNumber value="${r.precio}" type="currency" currencySymbol="$"
                                        maxFractionDigits="0" />
                                </td>
                                <td>
                                    <fmt:formatNumber value="${r.precio_final}" type="currency" currencySymbol="$"
                                        maxFractionDigits="0" />
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </div>
            </c:if>
        </section>

        <section class="consulta" id="q10">
            <h2><span class="n">10</span> Pedidos de un cliente</h2>
            <c:choose>
                <c:when test="${empty param.cliente}">
                    <p class="muted">Elige un cliente arriba y presiona "Consultar".</p>
                </c:when>
                <c:when test="${empty q54}">
                    <p class="muted">Ese cliente no tiene pedidos en este rango.</p>
                </c:when>
                <c:otherwise>
                    <div class="tablewrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Fecha</th>
                                    <th>Sucursal</th>
                                    <th>Entrega</th>
                                    <th>Pago</th>
                                    <th>Estado</th>
                                    <th>Total</th>
                                </tr>
                            </thead>
                            <c:forEach var="r" items="${q54}">
                                <tr>
                                    <td>${r.id}</td>
                                    <td>${r.fecha.toString().substring(0,16).replace('T',' ')}</td>
                                    <td>
                                        <c:out value="${r.sucursal}" />
                                    </td>
                                    <td>${r.tipo_entrega}</td>
                                    <td>${r.metodo_pago}</td>
                                    <td>${r.estado}</td>
                                    <td>
                                        <fmt:formatNumber value="${r.total}" type="currency" currencySymbol="$"
                                            maxFractionDigits="0" />
                                    </td>
                                </tr>
                            </c:forEach>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <script src="${ctx}/js/chart.umd.js"></script>
        <script>
            (function () {
                if (typeof Chart === 'undefined') return;
                var verde = ['#2f6b3a', '#c8185a', '#e8a317', '#4f8f5b', '#1f4a2b', '#8cc084', '#a02e5a', '#b9d9b2'];
                var dinero = function (v) { return '$ ' + Number(v).toLocaleString('es-CO'); };
                var el = document.getElementById('gBarras');
                if (el) new Chart(el, { type: 'bar', data: { labels: ${ g45x }, datasets: [{ label: 'Unidades vendidas', data: ${ g45y }, backgroundColor: '#2f6b3a', borderRadius: 6 }] },
            options: { maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } } });
            el = document.getElementById('gCircular');
            if (el) new Chart(el, { type: 'pie', data: { labels: ${ g47x }, datasets: [{ data: ${ g47y }, backgroundColor: verde }] },
                options: { maintainAspectRatio: false, plugins: { tooltip: { callbacks: { label: function (c) { return c.label + ': ' + dinero(c.parsed); } } } } } });
            el = document.getElementById('gLineas');
            if (el) new Chart(el, { type: 'line', data: { labels: ${ g48x }, datasets: [{ label: 'Ventas del mes', data: ${ g48y }, borderColor: '#c8185a', backgroundColor: 'rgba(200,24,90,.12)', fill: true, tension: .3, pointRadius: 4 }] },
                options: { maintainAspectRatio: false, scales: { y: { beginAtZero: true, ticks: { callback: dinero } } }, plugins: { tooltip: { callbacks: { label: function (c) { return dinero(c.parsed.y); } } } } } });
    }) ();
        </script>
        <%@ include file="footer.jspf" %>