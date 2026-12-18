<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
  <%@ include file="header.jspf" %>
    <h1>Usuarios</h1>
    <c:if test="${not empty error}">
      <p class="alert" role="alert">
        <c:out value="${error}" />
      </p>
    </c:if>
    <form class="panel" method="post" action="${ctx}/admin/usuarios">
      <h3>${empty ed ? 'Crear administrador o vendedor' : 'Editar usuario #'}
        <c:out value="${ed.id}" />
      </h3>
      <input type="hidden" name="accion" value="${empty ed ? 'crear' : 'modificar'}">
      <c:if test="${not empty ed}"><input type="hidden" name="id" value="${ed.id}"></c:if>
      <div class="row"><label>Nombre<input name="nombre" maxlength="80" required
            value="<c:out value='${ed.nombre}'/>"></label>
        <label>Correo<input type="email" name="correo" maxlength="100" required
            value="<c:out value='${ed.correo}'/>"></label>
      </div>
      <div class="row"><label>${empty ed ? 'Contraseña' : 'Contraseña nueva (vacía = no cambia)'}<input type="password"
            name="clave" minlength="6" autocomplete="new-password" ${empty ed ? 'required' : '' }></label>
        <label>Teléfono<input name="telefono" maxlength="20" value="<c:out value='${ed.telefono}'/>"></label>
      </div>
      <c:if test="${not empty ed}">
        <div class="row"><label>Dirección<input name="direccion" maxlength="120"
              value="<c:out value='${ed.direccion}'/>"></label></div>
      </c:if>
      <div class="row"><label>Rol<select name="rol">
            <option value="VENDEDOR" ${ed.rol=='VENDEDOR' ? 'selected' : '' }>Vendedor</option>
            <option value="ADMIN" ${ed.rol=='ADMIN' ? 'selected' : '' }>Administrador</option>
          </select></label>
        <label>Sucursal (solo vendedor)<select name="sucursal_id">
            <c:forEach var="s" items="${sucursales}">
              <option value="${s.id}" ${ed.sucursal_id==s.id ? 'selected' : '' }>
                <c:out value="${s.nombre}" />
              </option>
            </c:forEach>
          </select></label>
      </div>
      <button class="btn">${empty ed ? 'Crear usuario' : 'Guardar cambios'}</button>
      <c:if test="${not empty ed}"><a class="btn ghost" href="${ctx}/admin/usuarios">Cancelar</a></c:if>
    </form>
    <form class="filtros" method="get" action="${ctx}/admin/usuarios">
      <label>Buscar<input type="search" name="q" value="<c:out value='${param.q}'/>"
          placeholder="Número, nombre o correo"></label>
      <button class="btn">Buscar</button>
      <c:if test="${not empty param.q}"><a href="${ctx}/admin/usuarios">Ver todo</a></c:if>
    </form>
    <c:if test="${empty usuarios}">
      <p class="muted">No hay usuarios con ese dato.</p>
    </c:if>
    <c:if test="${not empty usuarios}">
      <div class="tablewrap">
        <table>
          <tr>
            <th>#</th>
            <th>Nombre</th>
            <th>Correo</th>
            <th>Rol</th>
            <th>Sucursal</th>
            <th>Estado</th>
            <th></th>
          </tr>
          <c:forEach var="x" items="${usuarios}">
            <tr class="${x.activo ? '' : 'off'}">
              <td data-label="#">${x.id}</td>
              <td data-label="Nombre">
                <c:out value="${x.nombre}" />
              </td>
              <td data-label="Correo">
                <c:out value="${x.correo}" />
              </td>
              <td data-label="Rol">${x.rol}</td>
              <td data-label="Sucursal">
                <c:out value="${x.sucursal}" />
              </td>
              <td data-label="Estado">${x.activo ? 'Activo' : 'Inactivo'}</td>
              <td>
                <c:choose>
                  <c:when test="${x.rol == 'CLIENTE'}"><a href="${ctx}/admin/clientes?editar=${x.id}">Editar cliente</a>
                  </c:when>
                  <c:otherwise><a href="${ctx}/admin/usuarios?editar=${x.id}">Editar</a></c:otherwise>
                </c:choose>
                <form class="inline" method="post" action="${ctx}/admin/usuarios"><input type="hidden" name="id"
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