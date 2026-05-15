<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="java.util.*" %>
        <%@ page import="com.mascotapp.modelo.Usuario" %>
            <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
            <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

            <!-- 
    Este es el panel de ventas. Como tiene el mismo formato de sidebar y encabezado que el resto de paginas,
    lo importamos por medio de los fragmentos de JSP.
    Lo que hace distinto a esta pagina de las demas es el contenido principal, que es el que se cambia segun el rol del usuario.
    Obtenemos el usuario logeado y el rol que tiene para saber que mostrarle a cada quien
    Si el usuario no esta logeado no puedes acceder a esta pagina
-->

            <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); List<Map<String, Object>> ventas =
                (List<Map<String, Object>>) request.getAttribute("ventas");
                    Double totalRecaudado = (Double) request.getAttribute("totalRecaudado");
                    %>

                    <div class="page-header animate-in">
                        <div style="display: flex; justify-content: space-between; align-items: flex-end; width: 100%;">
                            <div>
                                <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592;
                                    Volver al Inicio</a>
                                <h2 class="section-title">&#128181; Control de Ventas</h2>
                                <p style="color: var(--color-text-light);">Seguimiento de productos vendidos y
                                    recaudación total</p>
                            </div>
                            <div
                                style="text-align: right; background: var(--color-bg-secondary); padding: 15px 25px; border-radius: 12px; border-left: 4px solid var(--color-success); box-shadow: var(--shadow-sm);">
                                <span
                                    style="font-size: 0.9rem; color: var(--color-text-light); display: block; margin-bottom: 5px;">Total
                                    Recaudado</span>
                                <span style="font-size: 1.8rem; font-weight: 800; color: var(--color-success);">$<%=
                                        String.format("%.2f", totalRecaudado !=null ? totalRecaudado : 0.0) %></span>
                            </div>
                        </div>
                    </div>

                    <div class="table-container animate-in" style="margin-top: 30px;">
                        <% if (ventas !=null && !ventas.isEmpty()) { %>
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Fecha</th>
                                        <th>Producto</th>
                                        <th>Cliente</th>
                                        <th>Cantidad</th>
                                        <th>Precio Unit.</th>
                                        <th>Subtotal</th>
                                        <th>Ref. Pago</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% for (Map<String, Object> v : ventas) { %>
                                        <tr>
                                            <td>
                                                <%= v.get("fecha") %>
                                            </td>
                                            <td>
                                                <div style="display: flex; align-items: center; gap: 10px;">
                                                    <% if (v.get("fotoUrl") !=null && !((String)
                                                        v.get("fotoUrl")).isEmpty()) { %>
                                                        <img src="${pageContext.request.contextPath}/imagenes/<%= v.get("fotoUrl") %>" class="table-img" style="width: 35px; height: 35px; border-radius: 6px;">
                                                        <% } else { %>
                                                            <div
                                                                style="width: 35px; height: 35px; background: #eee; display: flex; align-items: center; justify-content: center; border-radius: 6px;">
                                                                📦</div>
                                                            <% } %>
                                                                <strong>
                                                                    <%= v.get("producto") %>
                                                                </strong>
                                                </div>
                                            </td>
                                            <td>
                                                <%= v.get("comprador") %>
                                            </td>
                                            <td>
                                                <%= v.get("cantidad") %>
                                            </td>
                                            <td>$<%= String.format("%.2f", v.get("precioUnitario")) %>
                                            </td>
                                            <td><strong style="color: var(--color-success);">$<%= String.format("%.2f",
                                                        v.get("subtotal")) %></strong></td>
                                            <td><code
                                                    style="background: #f0f0f0; padding: 2px 6px; border-radius: 4px; font-size: 0.85rem;"><%= v.get("referencia") %></code>
                                            </td>
                                        </tr>
                                        <% } %>
                                </tbody>
                            </table>
                            <% } else { %>
                                <div
                                    style="padding: 60px; text-align: center; background: var(--color-bg-secondary); border-radius: 15px; border: 2px dashed var(--color-border);">
                                    <div style="font-size: 3rem; margin-bottom: 20px;">💰</div>
                                    <h3 style="margin-bottom: 10px;">Aún no tienes ventas registradas</h3>
                                    <p style="color: var(--color-text-light); max-width: 400px; margin: 0 auto;">Cuando
                                        los clientes compren tus productos, aparecerán aquí con todos los detalles de la
                                        transacción.</p>
                                    <a href="${pageContext.request.contextPath}/panel/ProductoServlet?accion=listar"
                                        class="btn btn-primary" style="margin-top: 25px;">Ver mis Productos</a>
                                </div>
                                <% } %>
                    </div>

                    <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />