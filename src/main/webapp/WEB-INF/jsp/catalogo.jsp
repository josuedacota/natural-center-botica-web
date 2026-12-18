<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
  <%@ include file="header.jspf" %>
    <c:choose>
      <c:when
        test="${empty param.q and empty param.cat and (empty sessionScope.usuario or sessionScope.usuario.rol == 'CLIENTE')}">
        <section class="hero">
          <div>
            <h1>Naturaleza para cuidar tu salud</h1>
            <p>Plantas medicinales, suplementos, homeopatía e infusiones. Recoge tu pedido en Andalucía o Bugalagrande,
              o pídelo a domicilio.</p>
            <a class="btn" href="#productos">Ver productos</a>
          </div>
          <figure class="hero-art">
            <img class="nc" src="${ctx}/img/logo-natural-center.jpg" alt="Logo de Natural Center" width="640"
              height="480">
            <img class="bo" src="${ctx}/img/logo-botica.jpg" alt="Logo de Botica" width="640" height="480">
          </figure>
        </section>
        <h2 class="titulo-sec" id="productos">Catálogo de productos</h2>
      </c:when>
      <c:otherwise>
        <h1 id="productos">Catálogo de productos</h1>
      </c:otherwise>
    </c:choose>
    <form class="filtros" method="get" action="${ctx}/catalogo">
      <input name="q" value="<c:out value='${param.q}'/>" placeholder="Buscar producto..." aria-label="Buscar producto">
      <select name="cat" aria-label="Categoría">
        <option value="">Todas las categorías</option>
        <c:forEach var="k" items="${categorias}">
          <option value="${k.id}" ${param.cat==k.id ? 'selected' : '' }>${k.icono}
            <c:out value="${k.nombre}" />
          </option>
        </c:forEach>
      </select>
      <button class="btn">Buscar</button>
    </form>
    <c:if test="${empty productos}">
      <p>No se encontraron productos.</p>
    </c:if>
    <div class="grid">
      <c:forEach var="p" items="${productos}">
        <%@ include file="tarjeta-producto.jspf" %>
      </c:forEach>
    </div>
    <%@ include file="footer.jspf" %>