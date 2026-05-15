<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="java.util.List" %>
        <%@ page import="com.mascotapp.modelo.Pago" %>
            <%@ page import="com.mascotapp.modelo.Usuario" %>
                <%@ page import="java.util.*" %>
                    <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
                    <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

                    <!-- 
    Este es el panel de pagos. Como tiene el mismo formato de sidebar y encabezado que el resto de paginas,
    lo importamos por medio de los fragmentos de JSP.
    Lo que hace distinto a esta pagina de las demas es el contenido principal, que es el que se cambia segun el rol del usuario.
    Obtenemos el usuario logeado y el rol que tiene para saber que mostrarle a cada quien
    Si el usuario no esta logeado no puedes acceder a esta pagina
-->

                    <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); Map<Integer, List<Map<String,
                        Object>>> detallesCompras = (Map<Integer, List<Map<String, Object>>>)
                            request.getAttribute("detallesCompras");
                            if (detallesCompras == null) detallesCompras = new HashMap<>();
                                %>

                                <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592;
                                    Volver al Inicio</a>
                                <h2 class="section-title">&#128179; Historial de Compras</h2>

                                <% if (request.getParameter("mensaje") !=null) { %>
                                    <div class="alert alert-success">¡Compra realizada exitosamente! Referencia: <%=
                                            request.getParameter("referencia") %>
                                    </div>
                                    <% } %>

                                        <div class="table-container">
                                            <% List<Pago> pagos = (List<Pago>) request.getAttribute("pagos");
                                                    if (pagos != null && !pagos.isEmpty()) {
                                                    for (Pago p : pagos) {
                                                    List<Map<String, Object>> detalles = detallesCompras.get(p.getId());
                                                        %>
                                                        <div
                                                            style="margin-bottom: 25px; padding: 15px; border: 1px solid var(--color-border); border-radius: 8px; background: var(--color-bg-secondary);">
                                                            <div
                                                                style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
                                                                <div>
                                                                    <h4 style="margin: 0 0 5px 0;">Referencia: <strong>
                                                                            <%= p.getReferencia() %>
                                                                        </strong></h4>
                                                                    <p
                                                                        style="margin: 0; color: var(--color-text-light);">
                                                                        Fecha: <%= p.getFechaPago() %>
                                                                    </p>
                                                                </div>
                                                                <div style="text-align: right;">
                                                                    <p style="margin: 0; font-size: 0.9em;">
                                                                        <strong>Método:</strong>
                                                                        <%= p.getMetodo() %>
                                                                    </p>
                                                                    <p style="margin: 5px 0 0 0;"><span
                                                                            class="badge badge-completado">
                                                                            <%= p.getEstado() %>
                                                                        </span></p>
                                                                </div>
                                                            </div>

                                                            <% if (detalles !=null && !detalles.isEmpty()) { %>
                                                                <div class="table-container"
                                                                    style="margin-bottom: 15px;">
                                                                    <table class="data-table" style="font-size: 0.9em;">
                                                                        <thead>
                                                                            <tr>
                                                                                <th>Foto</th>
                                                                                <th>Producto</th>
                                                                                <th>Vendedor</th>
                                                                                <th>Cantidad</th>
                                                                                <th>Precio Unitario</th>
                                                                                <th>Subtotal</th>
                                                                            </tr>
                                                                        </thead>
                                                                        <tbody>
                                                                            <% double totalDetalle=0; for (Map<String,
                                                                                Object> detalle : detalles) {
                                                                                double subtotal = (Double)
                                                                                detalle.get("subtotal");
                                                                                totalDetalle += subtotal;
                                                                                %>
                                                                                <tr>
                                                                                    <td>
                                                                                        <% if (detalle.get("fotoUrl")
                                                                                            !=null && !((String)
                                                                                            detalle.get("fotoUrl")).isEmpty())
                                                                                            { %>
                                                                                            <img src="${pageContext.request.contextPath}/imagenes/<%= detalle.get("fotoUrl") %>" class="table-img" style="width: 40px; height: 40px;">
                                                                                            <% } else { %>
                                                                                                <div
                                                                                                    style="width: 40px; height: 40px; background: #ddd; display: flex; align-items: center; justify-content: center;">
                                                                                                    📦</div>
                                                                                                <% } %>
                                                                                    </td>
                                                                                    <td><strong>
                                                                                            <%= detalle.get("producto")
                                                                                                %>
                                                                                        </strong></td>
                                                                                    <td>
                                                                                        <%= detalle.get("vendedor") %>
                                                                                    </td>
                                                                                    <td>
                                                                                        <%= detalle.get("cantidad") %>
                                                                                    </td>
                                                                                    <td>$<%= String.format("%.2f",
                                                                                            detalle.get("precioUnitario"))
                                                                                            %>
                                                                                    </td>
                                                                                    <td
                                                                                        style="font-weight: bold; color: var(--color-success);">
                                                                                        $<%= String.format("%.2f",
                                                                                            subtotal) %>
                                                                                    </td>
                                                                                </tr>
                                                                                <% } %>
                                                                        </tbody>
                                                                    </table>
                                                                </div>
                                                                <div
                                                                    style="text-align: right; padding: 10px 0; border-top: 2px solid var(--color-border);">
                                                                    <p style="margin: 8px 0;"><strong>Total
                                                                            Pagado:</strong> <span
                                                                            style="font-size: 1.1em; color: var(--color-success);">$
                                                                            <%= String.format("%.2f", p.getMonto()) %>
                                                                                </span></p>
                                                                </div>
                                                                <% } else { %>
                                                                    <p
                                                                        style="color: var(--color-text-light); text-align: center; margin: 0;">
                                                                        No hay detalles disponibles para esta compra.
                                                                    </p>
                                                                    <% } %>
                                                        </div>
                                                        <% } } else { %>
                                                            <div
                                                                style="padding: 40px; text-align: center; color: var(--color-text-light);">
                                                                <p style="font-size: 1.1em;">No tienes compras
                                                                    registradas.</p>
                                                                <a href="${pageContext.request.contextPath}/panel/ProductoServlet"
                                                                    class="btn btn-primary" style="margin-top: 15px;">Ir
                                                                    a Comprar Productos</a>
                                                            </div>
                                                            <% } %>
                                        </div>

                                        <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />