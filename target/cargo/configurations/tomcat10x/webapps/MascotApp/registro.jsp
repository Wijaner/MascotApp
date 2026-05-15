<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />

    <div class="registro-page">
        <div class="registro-card animate-in">
            <div class="logo-text">MASCOTAPP</div>

            <% if (request.getParameter("error") !=null) { %>
                <div class="alert alert-error">
                    <%= request.getParameter("error") %>
                </div>
                <% } %>

                    <form action="${pageContext.request.contextPath}/RegistroServlet" method="POST"
                        enctype="multipart/form-data">
                        <div class="form-row">
                            <div class="form-group">
                                <label>Primer Nombre *</label>
                                <input type="text" name="primer_nombre" required>
                            </div>
                            <div class="form-group">
                                <label>Segundo Nombre</label>
                                <input type="text" name="segundo_nombre">
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>Primer Apellido *</label>
                                <input type="text" name="primer_apellido" required>
                            </div>
                            <div class="form-group">
                                <label>Segundo Apellido</label>
                                <input type="text" name="segundo_apellido">
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>Fecha de Nacimiento *</label>
                                <input type="date" name="fecha_nacimiento" required>
                            </div>
                            <div class="form-group">
                                <label>Genero *</label>
                                <select name="genero" required>
                                    <option value="Masculino">Masculino</option>
                                    <option value="Femenino">Femenino</option>
                                    <option value="Otro">Otro</option>
                                </select>
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>Tipo de Documento *</label>
                                <select name="tipo_documento" required>
                                    <option value="Cedula Ciudadania">Cedula Ciudadania</option>
                                    <option value="DNI">DNI</option>
                                    <option value="Pasaporte">Pasaporte</option>
                                    <option value="Carnet Extranjeria">Carnet Extranjeria</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Numero de Documento *</label>
                                <input type="text" name="numero_documento" required>
                            </div>
                        </div>
                        <div class="form-group">
                            <label>Correo Electronico *</label>
                            <input type="email" name="correo" required>
                        </div>
                        <div class="form-group">
                            <label>Rol *</label>
                            <select name="rol" required>
                                <option value="CLIENTE">Cliente (Dueno de mascota)</option>
                                <option value="VETERINARIO">Veterinario</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Usuario *</label>
                            <input type="text" name="usuario" required>
                        </div>
                        <div class="form-row">
                            <div class="form-group">
                                <label>Contrasena *</label>
                                <input type="password" name="contrasena" required>
                            </div>
                            <div class="form-group">
                                <label>Confirmar Contrasena *</label>
                                <input type="password" name="confirmar_contrasena" required>
                            </div>
                        </div>
                        <div class="form-group">
                            <label>Foto de Perfil (Opcional)</label>
                            <input type="file" name="foto" accept="image/*">
                        </div>

                        <button type="submit" class="btn btn-primary btn-block"
                            style="margin-top: 10px;">Registrarme</button>
                    </form>

                    <div class="text-center mt-20">
                        <a href="${pageContext.request.contextPath}/login.jsp" class="login-link"
                            style="color: var(--color-primary);">Ya tienes cuenta? Inicia sesion</a>
                    </div>
        </div>
    </div>

    </body>

    </html>