<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="java.util.List" %>
        <%@ page import="com.mascotapp.modelo.CarritoCompra" %>
            <%@ page import="com.mascotapp.modelo.Usuario" %>
                <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
                <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />


                                <% 
                    // Se obtiene el usuario logeado
                    Usuario usuario = (Usuario) session.getAttribute("usuarioLogeado");
                    // Se obtiene el carrito de compras
                    CarritoCompra carrito = (CarritoCompra) request.getAttribute("carrito");
                    // Si el carrito es null, se crea uno nuevo
                    if (carrito == null) {
                        carrito = new CarritoCompra();
                    }
                %>

                    <a href="${pageContext.request.contextPath}/panel/ProductoServlet" class="back-link">&#8592; Volver
                        a Productos</a>
                    <h2 class="section-title">&#128722; Carrito de Compras</h2>

                    <% if (request.getParameter("error") !=null) { %>
                        <div class="alert alert-danger">Error al procesar tu solicitud. Intenta nuevamente.</div>
                        <% } %>

                            <div class="flex-split">
                                <div class="panel-left">
                                    <div class="form-panel">
                                        <!-- Si el carrito esta vacio, se muestra un mensaje de carrito vacio -->
                                        <% if (carrito.estaVacio()) { %>
                                            <h3>Carrito Vacío</h3>
                                            <p>No tienes productos en tu carrito. <a
                                                    href="${pageContext.request.contextPath}/panel/ProductoServlet">Continúa
                                                    comprando</a></p>
                                            <!-- Si el carrito no esta vacio, se muestra el resumen de compra -->
                                            <% } else { %>
                                                <h3>Resumen de Compra</h3>
                                                <!-- Se muestra una tabla con los productos del carrito -->
                                                <div class="table-container">
                                                    <table class="data-table" style="font-size: 0.9em;">
                                                        <thead>
                                                            <tr>
                                                                <th>Foto</th>
                                                                <th>Producto</th>
                                                                <th>Precio</th>
                                                                <th>Cantidad</th>
                                                                <th>Subtotal</th>
                                                                <th>Acción</th>
                                                            </tr>
                                                        </thead>
                                                        <tbody>
                                                            <% for (CarritoCompra.ItemCarrito item : carrito.getItems())
                                                                { %>
                                                                <tr>
                                                                    <td>
                                                                        <!-- Si el producto tiene foto, se muestra la foto -->
                                                                        <% if (item.getFotoUrl() !=null) { %>
                                                                            <img src="${pageContext.request.contextPath}/imagenes/<%= item.getFotoUrl() %>"
                                                                                class="table-img"
                                                                                style="width: 40px; height: 40px;">
                                                                            <!-- Si el producto no tiene foto, se muestra un icono -->
                                                                            <% } else { %>
                                                                                <div
                                                                                    style="width: 40px; height: 40px; background: #ddd; display: flex; align-items: center; justify-content: center;">
                                                                                    &#128722;</div>
                                                                                <% } %>
                                                                    </td>
                                                                    <td><strong>
                                                                            <%= item.getNombreProducto() %>
                                                                        </strong></td>
                                                                    <td>$<%= String.format("%.2f",
                                                                            item.getPrecioUnitario()) %>
                                                                    </td>
                                                                    <td>
                                                                        <!-- Se muestra el formulario para actualizar la cantidad del producto -->
                                                                        <form
                                                                            action="${pageContext.request.contextPath}/panel/CarritoServlet?accion=actualizar"
                                                                            method="GET" style="display: inline;">
                                                                            <input type="hidden" name="accion"
                                                                                value="actualizar">
                                                                            <input type="hidden" name="id"
                                                                                value="<%= item.getIdProducto() %>">
                                                                            <input type="number" name="cantidad"
                                                                                value="<%= item.getCantidad() %>"
                                                                                min="1" max="100" style="width: 50px;">
                                                                            <button type="submit" class="btn btn-sm"
                                                                                style="padding: 4px 8px;">Actualizar</button>
                                                                        </form>
                                                                    </td>
                                                                    <!-- Se muestra el subtotal del producto -->
                                                                    <td>$<%= String.format("%.2f", item.getSubtotal())
                                                                            %>
                                                                    </td>
                                                                    <td>
                                                                        <!-- Se muestra el boton para eliminar el producto -->
                                                                        <a href="${pageContext.request.contextPath}/panel/CarritoServlet?accion=eliminar&id=<%= item.getIdProducto() %>"
                                                                            class="btn btn-danger btn-sm"
                                                                            onclick="return confirm('¿Eliminar este producto?');">Eliminar</a>
                                                                    </td>
                                                                </tr>
                                                                <% } %>
                                                        </tbody>
                                                    </table>
                                                </div>

                                                <div
                                                    style="margin-top: 20px; padding-top: 20px; border-top: 2px solid var(--color-border);">
                                                    <!-- Se muestra el total del carrito -->
                                                    <div
                                                        style="display: flex; justify-content: space-between; font-size: 1.1em; font-weight: bold; margin-bottom: 20px;">
                                                        <span>Total:</span>
                                                        <span style="color: var(--color-success);">$<%=
                                                                String.format("%.2f", carrito.getTotal()) %></span>
                                                    </div>
                                                    <!-- Se muestra el formulario para procesar el pago -->
                                                    <form
                                                        action="${pageContext.request.contextPath}/panel/CarritoServlet"
                                                        method="POST">
                                                        <input type="hidden" name="monto"
                                                            value="<%= carrito.getTotal() %>">

                                                        <div class="form-group">
                                                            <label>Método de Pago</label>
                                                            <select name="metodo" required>
                                                                <option value="Tarjeta de Credito">Tarjeta de Crédito
                                                                </option>
                                                                <option value="PayPal">PayPal</option>
                                                                <option value="Transferencia">Transferencia Bancaria
                                                                </option>
                                                            </select>
                                                        </div>
                                                        <!-- Se muestra el boton para procesar el pago -->
                                                        <button type="submit" class="btn btn-success btn-block"
                                                            style="font-size: 1.1em; padding: 12px;">
                                                            Procesar Pago Simulado
                                                        </button>
                                                    </form>
                                                    <!-- Se muestra el boton para continuar comprando -->
                                                    <a href="${pageContext.request.contextPath}/panel/ProductoServlet"
                                                        class="btn btn-secondary btn-block" style="margin-top: 10px;">
                                                        Continuar Comprando
                                                    </a>
                                                </div>
                                                <% } %>
                                    </div>
                                </div>
                                <!-- panel derecho -->
                                <div class="panel-right">
                                    <div class="form-panel">
                                        <h3>Información de Compra</h3>
                                        <div
                                            style="padding: 15px; background: var(--color-bg-secondary); border-radius: 8px;">
                                            <p><strong>Cliente:</strong><br>
                                                <%= usuario.getPrimerNombre() %>
                                                    <%= usuario.getPrimerApellido() %>
                                            </p>
                                            <p style="margin-top: 10px;"><strong>Correo:</strong><br>
                                                <%= usuario.getCorreo() %>
                                            </p>
                                            <p style="margin-top: 10px;"><strong>Total de Productos:</strong><br>
                                                <%= carrito.getTotalProductos() %>
                                            </p>
                                            <p style="margin-top: 10px;"><strong>Total a Pagar:</strong><br><span
                                                    style="color: var(--color-success); font-size: 1.2em; font-weight: bold;">$
                                                    <%= String.format("%.2f", carrito.getTotal()) %></span></p>
                                        </div>
                                        <!-- Se muestra un panel con informacion importante sobre la compra -->
                                        <div
                                            style="margin-top: 20px; padding: 15px; background: var(--color-bg-secondary); border-radius: 8px; border-left: 4px solid var(--color-info);">
                                            <h4 style="margin-top: 0;">📋 Términos Importantes</h4>
                                            <p style="font-size: 0.9em; margin: 8px 0;">
                                                • Este es un pago simulado para demostración<br>
                                                • Tus datos están protegidos<br>
                                                • El dinero será acreditado a los vendedores<br>
                                                • Recibirás un correo de confirmación
                                            </p>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />