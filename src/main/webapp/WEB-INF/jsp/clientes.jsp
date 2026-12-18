<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
  <%@ include file="header.jspf" %>
    <c:set var="esAdmin" value="${base == '/admin/clientes'}" />
    <h1>Clientes</h1>
    <c:if test="${not empty error}">
      <p class="alert" role="alert">
        <c:out value="${error}" />
      </p>
    </c:if>
    <c:if test="${esAdmin and not empty ed}">
      <form class="panel" method="post" action="${ctx}/admin/clientes">
        <h3>Editar cliente #
          <c:out value="${ed.id}" />
        </h3>
        <input type="hidden" name="accion" value="modificar"><input type="hidden" name="id" value="${ed.id}">
        <p class="muted">Correo:
          <c:out value="${ed.correo}" /> (no se cambia desde aquí)
        </p>
        <div class="row"><label>Nombre<input name="nombre" maxlength="80" required
              value="<c:out value='${ed.nombre}'/>"></label>
          <label>Teléfono<input name="telefono" maxlength="20" value="<c:out value='${ed.telefono}'/>"></label>
        </div>
        <div class="row"><label>Dirección<input name="direccion" maxlength="120"
              value="<c:out value='${ed.direccion}'/>"></label>
          <label>Barrio<input name="barrio" maxlength="60" value="<c:out value='${ed.barrio}'/>"></label>
          <label>Municipio<input name="municipio" maxlength="60" value="<c:out value='${ed.municipio}'/>"></label>
        </div>
        <button class="btn">Guardar cambios</button> <a class="btn ghost" href="${ctx}/admin/clientes">Cancelar</a>
      </form>
    </c:if>
    <form class="filtros" method="get" action="${ctx}${base}">
      <label>Buscar<input type="search" name="q" value="<c:out value='${param.q}'/>"
          placeholder="Número, nombre o correo"></label>
      <button class="btn">Buscar</button>
      <c:if test="${not empty param.q}"><a href="${ctx}${base}">Ver todos</a></c:if>
    </form>
    <c:if test="${empty lista}">
      <p class="muted">No hay clientes con ese dato.</p>
    </c:if>
    <c:if test="${not empty lista}">
      <div class="tablewrap">
        <table>
          <tr>
            <th>#</th>
            <th>Nombre</th>
            <th>Correo</th>
            <th>Teléfono</th>
            <th>Barrio / municipio</th>
            <th>Pedidos</th>
            <th>Estado</th>
            <c:if test="${esAdmin}">
              <th></th>
            </c:if>
          </tr>
          <c:forEach var="x" items="${lista}">
            <tr class="${x.activo ? '' : 'off'}">
              <td data-label="#">${x.id}</td>
              <td data-label="Nombre">
                <c:out value="${x.nombre}" />
              </td>
              <td data-label="Correo">
                <c:out value="${x.correo}" />
              </td>
              <td data-label="Teléfono">
                <c:out value="${x.telefono}" />
              </td>
              <td data-label="Barrio / municipio">
                <c:out value="${x.barrio}" />
                <c:out value="${x.municipio}" />
              </td>
              <td data-label="Pedidos">${x.pedidos}</td>
              <td data-label="Estado">${x.activo ? 'Activo' : 'Inactivo'}</td>
              <c:if test="${esAdmin}">
                <td><a href="${ctx}/admin/clientes?editar=${x.id}">Editar</a>
                  <form class="inline" method="post" action="${ctx}/admin/clientes"><input type="hidden" name="id"
                      value="${x.id}"><input type="hidden" name="accion" value="${x.activo ? 'desactivar' : 'activar'}">
                    <button class="link">${x.activo ? 'Desactivar' : 'Activar'}</button>
                  </form>
                </td>
              </c:if>
            </tr>
          </c:forEach>
        </table>
      </div>
    </c:if>
    <%@ include file="footer.jspf" %>