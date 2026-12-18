<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" isErrorPage="true" %>
    <%@ include file="header.jspf" %>
        <c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}" />
        <section class="vacio">
            <h1>${codigo == 404 ? 'No encontramos esa página' : 'Algo salió mal'}</h1>
            <p>${codigo == 404 ? 'La dirección no existe o el producto ya no está disponible.' : 'No pudimos completar
                la acción. Intenta de nuevo en un momento.'}</p>
            <a class="btn" href="${ctx}/catalogo">Volver al catálogo</a>
        </section>
        <%@ include file="footer.jspf" %>