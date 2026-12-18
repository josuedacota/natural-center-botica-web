<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
    <%@ include file="header.jspf" %>
        <h1>Carrito de compras</h1>
        <c:if test="${not empty error}">
            <p class="alert" role="alert">
                <c:out value="${error}" />
            </p>
        </c:if>
        <c:choose>
            <c:when test="${empty items}">
                <p>Tu carrito está vacío. <a href="${ctx}/catalogo">Ver catálogo</a></p>
            </c:when>
            <c:otherwise>
                <table class="responsive">
                    <thead>
                        <tr>
                            <th>Producto</th>
                            <th>Precio</th>
                            <th>Cant.</th>
                            <th>Subtotal</th>
                            <th></th>
                        </tr>
                    </thead>
                    <c:forEach var="i" items="${items}">
                        <tr>
                            <td data-label="Producto">
                                <c:set var="p" value="${i}" /><span class="thumb">
                                    <%@ include file="imagen.jspf" %>
                                </span> <a href="${ctx}/producto?id=${i.id}">
                                    <c:out value="${i.nombre}" />
                                </a>
                            </td>
                            <td data-label="Precio">
                                <fmt:formatNumber value="${i.precio_final}" type="currency" currencySymbol="$"
                                    maxFractionDigits="0" />
                            </td>
                            <td data-label="Cant.">
                                <form class="cant" method="post" action="${ctx}/carrito"><input type="hidden"
                                        name="accion" value="cantidad"><input type="hidden" name="id" value="${i.id}">
                                    <input class="qty" type="number" name="cantidad" value="${i.cantidad}" min="0"
                                        max="${i.stock}" aria-label="Cantidad de ${i.nombre}"><button
                                        class="link">Actualizar</button>
                                </form>
                            </td>
                            <td data-label="Subtotal">
                                <fmt:formatNumber value="${i.subtotal}" type="currency" currencySymbol="$"
                                    maxFractionDigits="0" />
                            </td>
                            <td>
                                <form method="post" action="${ctx}/carrito"><input type="hidden" name="accion"
                                        value="quitar"><input type="hidden" name="id" value="${i.id}"><button
                                        class="link">Quitar</button></form>
                            </td>
                        </tr>
                    </c:forEach>
                    <tr class="tot">
                        <td colspan="3">Total</td>
                        <td colspan="2">
                            <fmt:formatNumber value="${total}" type="currency" currencySymbol="$"
                                maxFractionDigits="0" />
                        </td>
                    </tr>
                </table>
                <p><a href="${ctx}/catalogo">← Seguir comprando</a></p>
                <c:choose>
                    <c:when test="${empty sessionScope.usuario}">
                        <p class="alert">Para confirmar tu pedido <a href="${ctx}/login">inicia sesión</a> o <a
                                href="${ctx}/registro">regístrate</a>.</p>
                    </c:when>
                    <c:otherwise>
                        <form class="panel" method="post" action="${ctx}/pedido">
                            <h3>Confirmar pedido</h3>
                            <label>Sucursal<select name="sucursal">
                                    <c:forEach var="s" items="${sucursales}">
                                        <option value="${s.id}">
                                            <c:out value="${s.nombre}" />
                                        </option>
                                    </c:forEach>
                                </select></label>
                            <label>Entrega<select name="tipo">
                                    <option value="RECOGER">Recoger en sucursal</option>
                                    <option value="DOMICILIO">Domicilio</option>
                                </select></label>
                            <label>Dirección (si es domicilio)<input name="direccion"
                                    value="<c:out value='${sessionScope.usuario.direccion}'/>"></label>
                            <fieldset class="pagos">
                                <legend>Método de pago</legend>
                                <label class="pago"><input type="radio" name="pago" value="EFECTIVO" checked>
                                    <span><strong>Efectivo</strong><small>Pagas al recoger o cuando te llegue el
                                            domicilio.</small></span></label>
                                <label class="pago"><input type="radio" name="pago" value="TRANSFERENCIA">
                                    <span><strong>Transferencia</strong><small>La sucursal te confirma los datos para
                                            transferir.</small></span></label>
                                <label class="pago"><input type="radio" name="pago" value="TARJETA">
                                    <span><strong>Tarjeta</strong><small>Pagas con datáfono al recoger o en la
                                            entrega.</small></span></label>
                            </fieldset>
                            <button class="btn">Confirmar pedido</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
        <%@ include file="footer.jspf" %>