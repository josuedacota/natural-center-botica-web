<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
  <%@ include file="header.jspf" %>
    <h1>Sucursales</h1>
    <c:if test="${not empty error}">
      <p class="alert" role="alert">
        <c:out value="${error}" />
      </p>
    </c:if>
    <form class="panel" method="post" action="${ctx}/admin/sucursales">
      <h3>${empty ed ? 'Nueva sucursal' : 'Editar sucursal #'}
        <c:out value="${ed.id}" />
      </h3>
      <input type="hidden" name="accion" value="${empty ed ? 'crear' : 'modificar'}">
      <c:if test="${not empty ed}"><input type="hidden" name="id" value="${ed.id}"></c:if>
      <div class="row"><label>Nombre<input name="nombre" maxlength="60" required
            value="<c:out value='${ed.nombre}'/>"></label>
        <label>Ciudad<input name="ciudad" maxlength="40" required value="<c:out value='${ed.ciudad}'/>"></label>
      </div>
      <div class="row"><label>Dirección<input name="direccion" maxlength="120"
            value="<c:out value='${ed.direccion}'/>"></label>
        <label>Teléfono<input name="telefono" maxlength="20" value="<c:out value='${ed.telefono}'/>"></label>
      </div>
      <button class="btn">${empty ed ? 'Crear sucursal' : 'Guardar cambios'}</button>
      <c:if test="${not empty ed}"><a class="btn ghost" href="${ctx}/admin/sucursales">Cancelar</a></c:if>
    </form>
    <form class="filtros" method="get" action="${ctx}/admin/sucursales">
      <label>Buscar<input type="search" name="q" value="<c:out value='${param.q}'/>"
          placeholder="Número, nombre o ciudad"></label>
      <button class="btn">Buscar</button>
      <c:if test="${not empty param.q}"><a href="${ctx}/admin/sucursales">Ver todo</a></c:if>
    </form>
    <c:if test="${empty lista}">
      <p class="muted">No hay sucursales con ese dato.</p>
    </c:if>
    <c:if test="${not empty lista}">
      <div class="tablewrap">
        <table>
          <tr>
            <th>#</th>
            <th>Nombre</th>
            <th>Ciudad</th>
            <th>Dirección</th>
            <th>Teléfono</th>
            <th>Estado</th>
            <th></th>
          </tr>
          <c:forEach var="x" items="${lista}">
            <tr class="${x.activo ? '' : 'off'}">
              <td data-label="#">${x.id}</td>
              <td data-label="Nombre">
                <c:out value="${x.nombre}" />
              </td>
              <td data-label="Ciudad">
                <c:out value="${x.ciudad}" />
              </td>
              <td data-label="Dirección">
                <c:out value="${x.direccion}" />
              </td>
              <td data-label="Teléfono">
                <c:out value="${x.telefono}" />
              </td>
              <td data-label="Estado">${x.activo ? 'Activa' : 'Inactiva'}</td>
              <td><a href="${ctx}/admin/sucursales?editar=${x.id}">Editar</a>
                <form class="inline" method="post" action="${ctx}/admin/sucursales"><input type="hidden" name="id"
                    value="${x.id}"><input type="hidden" name="accion" value="${x.activo ? 'desactivar' : 'activar'}">
                  <button class="link">${x.activo ? 'Desactivar' : 'Activar'}</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </table>
      </div>
    </c:if>
    <%@ include file="footer.jspf" %>