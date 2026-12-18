<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
  <%@ include file="header.jspf" %>
    <h1>Categorías</h1>
    <c:if test="${not empty error}">
      <p class="alert" role="alert">
        <c:out value="${error}" />
      </p>
    </c:if>
    <form class="panel" method="post" action="${ctx}/admin/categorias">
      <h3>${empty ed ? 'Nueva categoría' : 'Editar categoría #'}
        <c:out value="${ed.id}" />
      </h3>
      <input type="hidden" name="accion" value="${empty ed ? 'crear' : 'modificar'}">
      <c:if test="${not empty ed}"><input type="hidden" name="id" value="${ed.id}"></c:if>
      <div class="row"><label>Nombre<input name="nombre" maxlength="50" required
            value="<c:out value='${ed.nombre}'/>"></label>
        <label>Icono (emoji, opcional)<input name="icono" maxlength="8" value="<c:out value='${ed.icono}'/>"></label>
      </div>
      <button class="btn">${empty ed ? 'Crear categoría' : 'Guardar cambios'}</button>
      <c:if test="${not empty ed}"><a class="btn ghost" href="${ctx}/admin/categorias">Cancelar</a></c:if>
    </form>
    <form class="filtros" method="get" action="${ctx}/admin/categorias">
      <label>Buscar<input type="search" name="q" value="<c:out value='${param.q}'/>"
          placeholder="Número o nombre"></label>
      <button class="btn">Buscar</button>
      <c:if test="${not empty param.q}"><a href="${ctx}/admin/categorias">Ver todo</a></c:if>
    </form>
    <c:if test="${empty lista}">
      <p class="muted">No hay categorías con ese dato.</p>
    </c:if>
    <c:if test="${not empty lista}">
      <div class="tablewrap">
        <table>
          <tr>
            <th>#</th>
            <th>Icono</th>
            <th>Nombre</th>
            <th>Productos activos</th>
            <th>Estado</th>
            <th></th>
          </tr>
          <c:forEach var="x" items="${lista}">
            <tr class="${x.activo ? '' : 'off'}">
              <td data-label="#">${x.id}</td>
              <td data-label="Icono">
                <c:out value="${x.icono}" />
              </td>
              <td data-label="Nombre">
                <c:out value="${x.nombre}" />
              </td>
              <td data-label="Productos activos">${x.productos}</td>
              <td data-label="Estado">${x.activo ? 'Activa' : 'Inactiva'}</td>
              <td><a href="${ctx}/admin/categorias?editar=${x.id}">Editar</a>
                <form class="inline" method="post" action="${ctx}/admin/categorias"><input type="hidden" name="id"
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