-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 22-05-2025 a las 07:07:25
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `stayondb`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `favoritos`
--

CREATE TABLE `favoritos` (
  `id_usuario` int(11) NOT NULL,
  `id_propiedad` int(11) NOT NULL,
  `fecha_agregado` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `imagenes_propiedades`
--

CREATE TABLE `imagenes_propiedades` (
  `id` int(11) NOT NULL,
  `id_propiedad` int(11) NOT NULL,
  `ruta` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `imagenes_propiedades`
--

INSERT INTO `imagenes_propiedades` (`id`, `id_propiedad`, `ruta`) VALUES
(1, 1, 'uploads/propiedades/img_682ea31fcf596.jpg'),
(3, 1, 'uploads/propiedades/img_682ea31fd6ee0.jpg'),
(5, 18, 'uploads/propiedades/img_682ea43a51291.jpg'),
(6, 18, 'uploads/propiedades/img_682ea43a8d2c6.jpg'),
(7, 20, 'uploads/propiedades/img_682ea4594595f.jpg'),
(8, 11, 'uploads/propiedades/img_682ea46cc1c5a.jpg'),
(9, 11, 'uploads/propiedades/img_682ea46cc1d93.jpg'),
(10, 12, 'uploads/propiedades/img_682ea48636975.jpg'),
(11, 12, 'uploads/propiedades/img_682ea4864b5e9.jpg'),
(12, 13, 'uploads/propiedades/img_682ea6763a702.jpg'),
(13, 13, 'uploads/propiedades/img_682ea67651378.jpg'),
(14, 16, 'uploads/propiedades/img_682ea69738c88.jpg'),
(15, 16, 'uploads/propiedades/img_682ea69f356db.jpg'),
(16, 17, 'uploads/propiedades/img_682ea6aacb81d.jpg'),
(17, 17, 'uploads/propiedades/img_682ea6aae766b.jpg');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `mensajes_chat`
--

CREATE TABLE `mensajes_chat` (
  `id` int(11) NOT NULL,
  `emisor_id` int(11) NOT NULL,
  `receptor_id` int(11) NOT NULL,
  `mensaje` text NOT NULL,
  `fecha_envio` timestamp NOT NULL DEFAULT current_timestamp(),
  `leido` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `ocupaciones_propiedades`
--

CREATE TABLE `ocupaciones_propiedades` (
  `id` int(11) NOT NULL,
  `id_propiedad` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `fecha_inicio` timestamp NOT NULL DEFAULT current_timestamp(),
  `dia_pago` int(2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `propiedades`
--

CREATE TABLE `propiedades` (
  `id` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `tipo_propiedad` varchar(50) NOT NULL,
  `tipo_operacion` enum('venta','alquiler') NOT NULL,
  `estado` varchar(255) NOT NULL,
  `municipio` varchar(255) CHARACTER SET utf8 COLLATE utf8_spanish_ci NOT NULL,
  `colonia_calle` varchar(255) NOT NULL,
  `ubicacion` varchar(100) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `caracteristicas` text DEFAULT NULL,
  `visible` enum('si','no') NOT NULL DEFAULT 'no',
  `fecha_creacion` timestamp NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `propiedades`
--

INSERT INTO `propiedades` (`id`, `id_usuario`, `tipo_propiedad`, `tipo_operacion`, `estado`, `municipio`, `colonia_calle`, `ubicacion`, `precio`, `caracteristicas`, `visible`, `fecha_creacion`) VALUES
(11, 2, 'Casa', 'venta', 'Puebla', 'Acatlan', 'Colonia Centro', '18.202100, -98.048700', 250000.00, '3 recámaras, 2 baños, patio trasero', 'si', '2025-05-22 04:12:18'),
(12, 2, 'Departamento', 'venta', 'Puebla', 'Acatlan', 'Zona Norte', '18.202300, -98.048400', 180000.00, '2 recámaras, cocina integral, balcón', 'no', '2025-05-22 04:12:18'),
(13, 2, 'Oficina', 'venta', 'Puebla', 'Acatlan', 'Colonia Reforma', '18.201800, -98.048900', 300000.00, 'Espacio abierto, 2 privados, 1 baño', 'si', '2025-05-22 04:12:18'),
(16, 2, 'Cuarto', 'alquiler', 'Puebla', 'Acatlan', 'Barrio Centro', '18.202000, -98.048600', 1800.00, 'Baño privado, amueblado, internet incluido', 'no', '2025-05-22 04:12:18'),
(17, 2, 'Local', 'alquiler', 'Puebla', 'Acatlan', 'Zona Comercial', '18.202200, -98.048300', 4000.00, 'Espacio abierto, cortina metálica, baño propio', 'si', '2025-05-22 04:12:18'),
(18, 2, 'Nave industrial', 'alquiler', 'Puebla', 'Acatlan', 'Zona Industrial', '18.201700, -98.048800', 15000.00, '800 m², entrada para tráiler, techado', 'si', '2025-05-22 04:12:18'),
(20, 2, 'Departamento en zona turística', 'alquiler', 'Puebla', 'Acatlan', 'Centro Histórico', '18.202400, -98.048100', 5000.00, 'Amueblado, aire acondicionado, cercano a atracciones', 'no', '2025-05-22 04:12:18'),
(21, 3, 'Departamento', 'venta', 'Oaxaca', 'Abejones', 'Col. Reforma', '17.808300, -97.778600', 190000.00, '2 recámaras, 1 baño, cerca del centro', 'no', '2025-05-22 04:30:20'),
(22, 3, 'Local', 'alquiler', 'Morelos', 'Cuernavaca', 'Zona Centro', '18.926100, -99.230800', 4200.00, 'Local comercial, buena ubicación, baño incluido', 'no', '2025-05-22 04:30:20');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `reportes_propiedad`
--

CREATE TABLE `reportes_propiedad` (
  `id` int(11) NOT NULL,
  `id_usuario` int(11) NOT NULL,
  `id_propiedad` int(11) NOT NULL,
  `motivo` varchar(255) NOT NULL,
  `fecha_reporte` timestamp NOT NULL DEFAULT current_timestamp(),
  `estado` varchar(20) DEFAULT 'pendiente'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `reportes_usuario`
--

CREATE TABLE `reportes_usuario` (
  `id` int(11) NOT NULL,
  `id_reportante` int(11) NOT NULL,
  `id_reportado` int(11) NOT NULL,
  `motivo` varchar(100) NOT NULL,
  `fecha_reporte` timestamp NOT NULL DEFAULT current_timestamp(),
  `estado` varchar(20) DEFAULT 'pendiente'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `estado` varchar(100) DEFAULT NULL,
  `municipio` varchar(100) DEFAULT NULL,
  `correo` varchar(100) NOT NULL,
  `telefono` varchar(10) NOT NULL,
  `contrasena` varchar(255) NOT NULL,
  `tipo_usuario` enum('inquilino','propietario') NOT NULL,
  `fecha_registro` timestamp NOT NULL DEFAULT current_timestamp(),
  `foto_perfil` varchar(255) DEFAULT NULL,
  `estado_cuenta` varchar(50) NOT NULL DEFAULT 'habilitada'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `nombre`, `estado`, `municipio`, `correo`, `telefono`, `contrasena`, `tipo_usuario`, `fecha_registro`, `foto_perfil`, `estado_cuenta`) VALUES
(1, 'Leonardo Garcia Mejia', 'Puebla', 'Acatlan', 'leoggarciamejia@gmail.com', '9532382130', '$2y$10$anGL6TlVvqqXTKPeF0a/d.gSATX3c5qfeik2p/eF8E4g9r2gXJSm6', 'inquilino', '2025-05-22 03:52:08', NULL, 'habilitada'),
(2, 'Braulio Vidals Leon', NULL, NULL, 'leogarciauwu@gmail.com', '9532382130', '$2y$10$t24q09cqAaprkpVOiunRWeRwAYKkWtDEO9pHu3c0evccPcOySFrcS', 'propietario', '2025-05-22 03:53:34', 'uploads/perfiles/perfil_682ea6ef2bbe5.jpg', 'habilitada'),
(3, 'Paulina Rosas Reyes', NULL, NULL, 'leogarciamejia96@gmail.com', '9532382130', '$2y$10$B2F1f6k.ASEMVl58.cOveO/hNHwvEaTzUjULoJAdm4JI2yDa9/Egu', 'propietario', '2025-05-22 04:26:45', NULL, 'habilitada');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `favoritos`
--
ALTER TABLE `favoritos`
  ADD PRIMARY KEY (`id_usuario`,`id_propiedad`),
  ADD KEY `id_propiedad` (`id_propiedad`);

--
-- Indices de la tabla `imagenes_propiedades`
--
ALTER TABLE `imagenes_propiedades`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_propiedad` (`id_propiedad`);

--
-- Indices de la tabla `mensajes_chat`
--
ALTER TABLE `mensajes_chat`
  ADD PRIMARY KEY (`id`),
  ADD KEY `emisor_id` (`emisor_id`),
  ADD KEY `receptor_id` (`receptor_id`);

--
-- Indices de la tabla `ocupaciones_propiedades`
--
ALTER TABLE `ocupaciones_propiedades`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_propiedad` (`id_propiedad`),
  ADD KEY `id_usuario` (`id_usuario`);

--
-- Indices de la tabla `propiedades`
--
ALTER TABLE `propiedades`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_usuario` (`id_usuario`);

--
-- Indices de la tabla `reportes_propiedad`
--
ALTER TABLE `reportes_propiedad`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_usuario` (`id_usuario`),
  ADD KEY `id_propiedad` (`id_propiedad`);

--
-- Indices de la tabla `reportes_usuario`
--
ALTER TABLE `reportes_usuario`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_reportante` (`id_reportante`),
  ADD KEY `id_reportado` (`id_reportado`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `correo` (`correo`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `imagenes_propiedades`
--
ALTER TABLE `imagenes_propiedades`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT de la tabla `mensajes_chat`
--
ALTER TABLE `mensajes_chat`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `ocupaciones_propiedades`
--
ALTER TABLE `ocupaciones_propiedades`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `propiedades`
--
ALTER TABLE `propiedades`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT de la tabla `reportes_propiedad`
--
ALTER TABLE `reportes_propiedad`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `reportes_usuario`
--
ALTER TABLE `reportes_usuario`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `favoritos`
--
ALTER TABLE `favoritos`
  ADD CONSTRAINT `favoritos_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `favoritos_ibfk_2` FOREIGN KEY (`id_propiedad`) REFERENCES `propiedades` (`id`);

--
-- Filtros para la tabla `imagenes_propiedades`
--
ALTER TABLE `imagenes_propiedades`
  ADD CONSTRAINT `imagenes_propiedades_ibfk_1` FOREIGN KEY (`id_propiedad`) REFERENCES `propiedades` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `mensajes_chat`
--
ALTER TABLE `mensajes_chat`
  ADD CONSTRAINT `mensajes_chat_ibfk_1` FOREIGN KEY (`emisor_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `mensajes_chat_ibfk_2` FOREIGN KEY (`receptor_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE;

--
-- Filtros para la tabla `ocupaciones_propiedades`
--
ALTER TABLE `ocupaciones_propiedades`
  ADD CONSTRAINT `ocupaciones_propiedades_ibfk_1` FOREIGN KEY (`id_propiedad`) REFERENCES `propiedades` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `ocupaciones_propiedades_ibfk_2` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `propiedades`
--
ALTER TABLE `propiedades`
  ADD CONSTRAINT `propiedades_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `reportes_propiedad`
--
ALTER TABLE `reportes_propiedad`
  ADD CONSTRAINT `reportes_propiedad_ibfk_1` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `reportes_propiedad_ibfk_2` FOREIGN KEY (`id_propiedad`) REFERENCES `propiedades` (`id`);

--
-- Filtros para la tabla `reportes_usuario`
--
ALTER TABLE `reportes_usuario`
  ADD CONSTRAINT `reportes_usuario_ibfk_1` FOREIGN KEY (`id_reportante`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `reportes_usuario_ibfk_2` FOREIGN KEY (`id_reportado`) REFERENCES `usuarios` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
