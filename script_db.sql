-- ¡Ojo! Este es el script para crear nuestra base de datos en MySQL.
-- Primero creamos la base 'mascotapp' si no existe.
CREATE DATABASE IF NOT EXISTS mascotapp;
USE mascotapp;

-- Tabla de Usuarios: Aqui guardamos a todos (Admin, Vet y Clientes).
-- Uso VARCHAR(255) para la contrasena porque BCrypt genera textos largos.
CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    primer_nombre VARCHAR(50) NOT NULL,
    segundo_nombre VARCHAR(50),
    primer_apellido VARCHAR(50) NOT NULL,
    segundo_apellido VARCHAR(50),
    fecha_nacimiento DATE NOT NULL,
    tipo_documento VARCHAR(20) NOT NULL,
    numero_documento VARCHAR(50) NOT NULL,
    genero VARCHAR(20) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    rol ENUM('CLIENTE','VETERINARIO','ADMINISTRADOR') NOT NULL DEFAULT 'CLIENTE',
    foto_url VARCHAR(255),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de mascotas propias
CREATE TABLE IF NOT EXISTS mascota (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    nombre VARCHAR(50) NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raza VARCHAR(50),
    fecha_nacimiento DATE,
    foto_url VARCHAR(255),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id) ON DELETE CASCADE
);

-- Tabla de productos del catalogo
CREATE TABLE IF NOT EXISTS producto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_vendedor INT,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    categoria VARCHAR(50),
    foto_url VARCHAR(255),
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_vendedor) REFERENCES usuario(id) ON DELETE SET NULL
);

-- Tabla de pagos simulados / compras
CREATE TABLE IF NOT EXISTS pago (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'COMPLETADO',
    metodo VARCHAR(50) NOT NULL,
    referencia VARCHAR(100) UNIQUE,
    fecha_pago TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id) ON DELETE CASCADE
);

-- NUEVA: Tabla de detalles de compra (productos comprados)
CREATE TABLE IF NOT EXISTS compra_detalle (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_pago INT NOT NULL,
    id_producto INT NOT NULL,
    id_vendedor INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    fecha_compra TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pago) REFERENCES pago(id) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES producto(id) ON DELETE CASCADE,
    FOREIGN KEY (id_vendedor) REFERENCES usuario(id) ON DELETE CASCADE
);

-- Tabla de actividades / log
CREATE TABLE IF NOT EXISTS actividad (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    tipo_actividad VARCHAR(50) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    fecha_actividad TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id) ON DELETE CASCADE
);

-- NUEVA: Tabla de mascotas en adopcion
CREATE TABLE IF NOT EXISTS adopcion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    nombre_mascota VARCHAR(50) NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raza VARCHAR(50),
    edad_anios INT,
    descripcion TEXT,
    contacto VARCHAR(100),
    foto_url VARCHAR(255),
    estado ENUM('DISPONIBLE','EN_PROCESO','ADOPTADO') NOT NULL DEFAULT 'DISPONIBLE',
    fecha_publicacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id) ON DELETE CASCADE
);

-- NUEVA: Tabla de noticias
CREATE TABLE IF NOT EXISTS noticia (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    contenido TEXT NOT NULL,
    foto_url VARCHAR(255),
    fecha_publicacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id) ON DELETE CASCADE
);

-- Insertar usuario administrador por defecto (contrasena: Admin1234!)
-- Hash bcrypt de 'Admin1234!' generado previamente
INSERT IGNORE INTO usuario (primer_nombre, segundo_nombre, primer_apellido, segundo_apellido,
    fecha_nacimiento, tipo_documento, numero_documento, genero, correo, usuario, contrasena, rol)
VALUES ('Administrador', NULL, 'Sistema', NULL, '1990-01-01', 'DNI', '00000000',
    'Otro', 'admin@mascotapp.com', 'admin',
    '$2a$10$7EqJtq98hPqEX7fNZaFWoOe1D5Kdh7yEJYGjFREXq0bLvH1b7YkHO', 'ADMINISTRADOR');

-- Noticias de ejemplo
INSERT IGNORE INTO noticia (id_usuario, titulo, contenido) VALUES
(1, 'Luna busca un hogar', 'Luna es una perrita labrador de 2 anios, muy juguetona y cariñosa. Ha sido rescatada y necesita una familia que la ame. Si estas interesado contacta a nuestro equipo.'),
(1, 'Max y su historia de superacion', 'Max es un gato naranja de 3 anios que fue encontrado en las calles. Tras meses de cuidado ya esta listo para ser adoptado. Es muy tranquilo y se lleva bien con otros animales.'),
(1, 'Jornada de adopcion este sabado', 'Este sabado realizamos nuestra jornada mensual de adopcion. Mas de 20 mascotas esperan encontrar su hogar definitivo. Ven con tu familia y dale una oportunidad a un animal necesitado.');
