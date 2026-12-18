<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
  <%@ include file="header.jspf" %>
    <h1>${base == '/vendedor/pedidos' ? 'Pedidos de mi sucursal' : 'Pedidos de clientes'}</h1>
    <form class="filtros" method="get" action="${ctx}${base}">
      <label>Buscar pedido<input type="search" name="q" value="<c:out value='${param.q}'/>"
          placeholder="Número o nombre del cliente"></label>
      <button class="btn">Buscar</button>
      <c:if test="${not empty param.q}"><a href="${ctx}${base}">Ver todos</a></c:if>
    </form>
    <c:if test="${empty pedidos}">
      <p>No hay pedidos para mostrar.</p>
    </c:if>
    <c:if test="${not empty pedidos}">
      <table>
        <tr>
          <th>#</th>
          <th>Fecha</th>
          <th>Cliente</th>
          <th>Sucursal</th>
          <th>Entrega</th>
          <th>Pago</th>
          <th>Total</th>
          <th>Estado</th>
          <th>PDF</th>
        </tr>
        <c:forEach var="p" items="${pedidos}">
          <tr>
            <td>${p.id}</td>
            <td>${p.fecha.toString().substring(0,16)}</td>
            <td>${p.cliente}</td>
            <td>${p.sucursal}</td>
            <td>${p.tipo_entrega}<c:if test="${p.tipo_entrega == 'DOMICILIO'}"><br><small>${p.direccion_entrega}</small>
              </c:if>
            </td>
            <td>
              <%@ include file="etiqueta-pago.jspf" %>${etiquetaPago}
            </td>
            <td>
              <fmt:formatNumber value="${p.total}" type="currency" currencySymbol="$" maxFractionDigits="0" />
            </td>
            <td>
              <form class="inline" method="post" action="${ctx}${base}"><input type="hidden" name="id" value="${p.id}">
                <select name="estado" style="width:auto" ${p.estado=='CANCELADO' ? 'disabled' : '' }>
                  <c:forEach var="e" items="${estados}">
                    <option ${e==p.estado ? 'selected' : '' }>${e}</option>
                  </c:forEach>
                </select>
                <button class="btn" ${p.estado=='CANCELADO' ? 'disabled' : '' }>Guardar</button>
              </form>
            </td>
            <td><a href="${ctx}/pdf/comprobante?id=${p.id}" target="_blank" rel="noopener">Comprobante</a></td>
          </tr>
        </c:forEach>
      </table>
      <p class="muted">Marca cada pedido como LISTO cuando esté alistado y ENTREGADO cuando se despache. Al marcarlo
        como CANCELADO, las unidades vuelven al inventario de su sucursal. Un pedido cancelado ya no se puede cambiar.
      </p>
    </c:if>
    <%@ include file="footer.jspf" %>