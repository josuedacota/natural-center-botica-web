<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
    <%@ include file="header.jspf" %>
        <h1>Administración de productos</h1>
        <p><a class="btn ghost" href="${ctx}/pdf/productos" target="_blank" rel="noopener">Listado de productos en
                PDF</a></p>
        <c:if test="${not empty ok}">
            <p class="okbox" role="status">
                <c:out value="${ok}" />
            </p>
        </c:if>
        <c:if test="${not empty error}">
            <p class="alert" role="alert">
                <c:out value="${error}" />
            </p>
        </c:if>
        <form class="panel" method="post" action="${ctx}/admin">
            <h3>
                <c:choose>
                    <c:when test="${empty ed.id}">Nuevo producto</c:when>
                    <c:otherwise>Editar producto #${ed.id}</c:otherwise>
                </c:choose>
            </h3>
            <input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${ed.id}">
            <label>Nombre<input name="nombre" value="<c:out value='${ed.nombre}'/>" maxlength="100" required></label>
            <label>Descripción<textarea name="descripcion" rows="2"
                    maxlength="2000"><c:out value="${ed.descripcion}" /></textarea></label>
            <div class="row"><label>Presentación<input name="presentacion" value="<c:out value='${ed.presentacion}'/>"
                        maxlength="60"></label>
                <label>Categoría<select name="categoria_id" required>
                        <c:forEach var="k" items="${categorias}">
                            <option value="${k.id}" ${ed.categoria_id==k.id ? 'selected' : '' }>
                                <c:out value="${k.nombre}" />
                            </option>
                        </c:forEach>
                    </select></label>
            </div>
            <div class="row"><label>Precio (COP)<input type="number" step="100" min="0" name="precio"
                        value="<c:out value='${ed.precio}'/>" required></label>
            </div>
            <div class="campo">Imagen del producto (opcional)
                <div id="dz" class="dz" tabindex="0" role="button"
                    aria-label="Subir imagen: arrastra una imagen aquí o presiona para elegir un archivo">
                    <img id="vista" class="dz-vista" alt="Vista previa de la imagen" hidden>
                    <div class="dz-msg" id="dz-msg">
                        <svg class="ico" aria-hidden="true">
                            <use href="#i-subir" />
                        </svg>
                        <strong>Arrastra una imagen aquí</strong>
                        <span>o haz clic para elegirla (JPG, PNG, WEBP o GIF, hasta 5 MB)</span>
                    </div>
                    <input type="file" id="archivo" accept="image/jpeg,image/png,image/webp,image/gif" hidden>
                </div>
                <p id="dz-estado" class="dz-estado" role="status" aria-live="polite"></p>
                <p class="dz-acc"><button type="button" id="dz-cambiar" class="link" hidden>Cambiar imagen</button>
                    <button type="button" id="dz-quitar" class="link" hidden>Quitar imagen</button>
                </p>
            </div>
            <label>…o pega la dirección (URL) de una imagen<input id="imagen_url" name="imagen_url"
                    value="<c:out value='${ed.imagen_url}'/>" maxlength="255"
                    placeholder="https://... o img/productos/archivo.svg"></label>
            <h4 class="sub">Stock por sucursal</h4>
            <div class="row">
                <c:forEach var="s" items="${sucursales}"><label>Stock
                        <c:out value="${s.ciudad}" /><input type="number" min="0" max="1000000" name="stock_${s.id}"
                            value="<c:out value='${empty stocks[s.id] ? 0 : stocks[s.id]}'/>">
                    </label></c:forEach>
            </div>
            <div class="acciones">
                <button class="btn">${empty ed.id ? 'Crear producto' : 'Guardar cambios'}</button>
                <c:if test="${not empty ed}"><a href="${ctx}/admin">${empty ed.id ? 'Limpiar' : 'Cancelar'}</a></c:if>
            </div>
        </form>
        <form class="filtros" method="get" action="${ctx}/admin">
            <label>Buscar producto<input type="search" name="q" value="<c:out value='${param.q}'/>"
                    placeholder="Número o nombre"></label>
            <button class="btn">Buscar</button>
            <c:if test="${not empty param.q}"><a href="${ctx}/admin">Ver todos</a></c:if>
        </form>
        <table class="responsive">
            <thead>
                <tr>
                    <th>#</th>
                    <th>Producto</th>
                    <th>Precio</th>
                    <th>Desc.</th>
                    <th>Stock por sucursal</th>
                    <th>Estado</th>
                    <th></th>
                </tr>
            </thead>
            <c:forEach var="p" items="${productos}">
                <tr class="${p.activo ? '' : 'off'}">
                    <td data-label="#">${p.id}</td>
                    <td data-label="Producto"><span class="thumb">
                            <%@ include file="imagen.jspf" %>
                        </span>
                        <c:out value="${p.nombre}" />
                    </td>
                    <td data-label="Precio">
                        <fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$"
                            maxFractionDigits="0" />
                    </td>
                    <td data-label="Desc.">${p.descuento_pct}%</td>
                    <td data-label="Stock">
                        <c:out value="${stockDetalle[p.id]}" default="Sin registro" /> <small>(total ${p.stock})</small>
                    </td>
                    <td data-label="Estado">${p.activo ? 'Visible' : 'Oculto'}</td>
                    <td class="acc"><a href="${ctx}/admin?editar=${p.id}">Editar</a>
                        <form class="inline" method="post" action="${ctx}/admin" <c:if test="${p.activo}">
                            onsubmit="return confirm('¿Ocultar este producto del catálogo? Los pedidos anteriores no se
                            afectan y puedes reactivarlo después.');"</c:if>>
                            <input type="hidden" name="id" value="${p.id}"><input type="hidden" name="accion"
                                value="${p.activo ? 'ocultar' : 'activar'}"><button class="link">${p.activo ? 'Eliminar'
                                : 'Reactivar'}</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
        <script>
            (function () {
                var i = document.getElementById('imagen_url'), v = document.getElementById('vista'), ctx = '${ctx}',
                    dz = document.getElementById('dz'), f = document.getElementById('archivo'), msg = document.getElementById('dz-msg'),
                    est = document.getElementById('dz-estado'), cambiar = document.getElementById('dz-cambiar'), quitar = document.getElementById('dz-quitar');
                function act() {
                    var u = i.value.trim(), hay = !!u;
                    v.hidden = !hay; msg.hidden = hay; cambiar.hidden = quitar.hidden = !hay;
                    dz.classList.toggle('con-imagen', hay);
                    if (hay) v.src = /^https?:\/\//.test(u) ? u : ctx + (u.charAt(0) === '/' ? '' : '/') + u;
                }
                function aviso(t, mal) { est.textContent = t || ''; est.classList.toggle('mal', !!mal); }
                function subir(file) {
                    if (!file) return;
                    if (!/^image\/(jpeg|png|webp|gif)$/.test(file.type)) { aviso('Usa una imagen JPG, PNG, WEBP o GIF.', true); return; }
                    if (file.size > 5 * 1024 * 1024) { aviso('La imagen pesa más de 5 MB.', true); return; }
                    var fd = new FormData(); fd.append('archivo', file);
                    dz.classList.add('subiendo'); aviso('Subiendo imagen…');
                    fetch(ctx + '/admin/imagen', { method: 'POST', body: fd, credentials: 'same-origin' })
                        .then(function (r) { return r.json().then(function (j) { return { ok: r.ok, j: j }; }); })
                        .then(function (x) {
                            if (!x.ok) throw new Error(x.j.error || 'No se pudo subir la imagen.');
                            i.value = x.j.url; act(); aviso('Imagen lista. Presiona "Guardar" para aplicarla al producto.');
                        })
                        .catch(function (e) { aviso(e.message || 'No se pudo subir la imagen.', true); })
                        .then(function () { dz.classList.remove('subiendo'); f.value = ''; });
                }
                dz.addEventListener('click', function () { f.click(); });
                dz.addEventListener('keydown', function (e) { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); f.click(); } });
                f.addEventListener('click', function (e) { e.stopPropagation(); });
                f.addEventListener('change', function () { subir(f.files[0]); });
                ['dragenter', 'dragover'].forEach(function (n) { dz.addEventListener(n, function (e) { e.preventDefault(); dz.classList.add('arrastrando'); }); });
                ['dragleave', 'drop'].forEach(function (n) { dz.addEventListener(n, function (e) { e.preventDefault(); dz.classList.remove('arrastrando'); }); });
                dz.addEventListener('drop', function (e) { subir(e.dataTransfer.files[0]); });
                cambiar.addEventListener('click', function () { f.click(); });
                quitar.addEventListener('click', function () { i.value = ''; act(); aviso('Imagen quitada. Presiona "Guardar" para aplicar el cambio.'); });
                i.addEventListener('input', act);
                v.onerror = function () { v.hidden = true; msg.hidden = false; dz.classList.remove('con-imagen'); };
                window.addEventListener('dragover', function (e) { if (!dz.contains(e.target)) e.preventDefault(); });
                window.addEventListener('drop', function (e) { if (!dz.contains(e.target)) e.preventDefault(); });
                act();
            })();
        </script>
        <%@ include file="footer.jspf" %>