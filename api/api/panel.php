<?php include 'db.php'; ?>
<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Panel de Administración</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        html,
        body {
            height: 100%;
            font-family: 'Segoe UI', sans-serif;
            background-color: #ffffff;
            color: #333;
        }

        /* Header */
        header {
            background-color: #a3c9f9;
            color: #ffffff;
            padding: 2.5rem;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        }

        .logo {
            display: flex;
            align-items: center;
        }

        .logo-icon {
            width: 50px;
            height: auto;
            margin-right: 0.7rem;
        }

        header h1 {
            font-size: 2.5rem;
        }

        /* Nav */
        nav a {
            color: white;
            margin-left: 2rem;
            text-decoration: none;
            font-weight: bold;
            font-size: 1rem;
            transition: opacity 0.2s ease;
        }

        nav a:hover {
            opacity: 0.8;
        }

        /* Sections */
        section {
            display: none;
            padding: 2rem;
        }

        section.active {
            display: block;
        }

        /* Table */
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 1rem;
            background-color: #f9f9f9;
            border: 1px solid #ddd;
        }

        th,
        td {
            border: 1px solid #ddd;
            padding: 10px;
            text-align: left;
        }

        th {
            background-color: #e0ecfb;
            color: #333;
        }

        /* Forms */
        form {
            display: inline-block;
            margin-bottom: 1rem;
        }

        select,
        input[type="date"],
        button {
            padding: 7px 10px;
            margin: 5px;
            border-radius: 5px;
            border: 1px solid #ccc;
            background-color: #ffffff;
        }

        button {
            background-color: #4285f4;
            color: white;
            border: none;
            cursor: pointer;
        }

        button:hover {
            background-color: #3367d6;
        }

        /* Charts */
        .graficas {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 3rem;
            padding: 2rem;
        }

        .chart-container {
            width: 80%;
            max-width: 900px;
            height: 450px;
            background-color: #f4faff;
            border-radius: 12px;
            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.08);
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 1rem;
            margin: 0 auto;
        }




        /* Modals */
        .modal,
        #usuario-modal {
            display: none;
            position: fixed;
            z-index: 999;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            background: rgba(0, 0, 0, 0.4);
        }

        .modal-content {
            background: #fff;
            margin: 5% auto;
            padding: 20px;
            width: 90%;
            max-width: 600px;
            border-radius: 10px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
            position: relative;
        }

        #usuario-modal .modal-content {
            animation: fadeIn 0.3s ease-in-out;
        }

        .close-btn,
        #cerrar-modal-usuario {
            position: absolute;
            top: 10px;
            right: 15px;
            font-size: 24px;
            cursor: pointer;
        }

        /* Carousel */
        .carousel img {
            display: none;
            width: 100%;
            height: 300px;
            object-fit: cover;
            border-radius: 5px;
        }

        .carousel img.active {
            display: block;
        }

        .carousel-controls {
            text-align: center;
            margin-top: 10px;
        }

        .carousel-controls button {
            font-size: 20px;
            padding: 5px 12px;
            margin: 0 5px;
            background-color: #a3c9f9;
            border: none;
            border-radius: 5px;
            color: #fff;
        }

        .carousel-controls button:hover {
            background-color: #87b8f4;
        }

        /* Modal user info */
        #foto-usuario {
            display: block;
            margin: 0 auto 15px;
            border-radius: 50%;
            width: 120px;
            height: 120px;
            object-fit: cover;
            box-shadow: 0 0 5px rgba(0, 0, 0, 0.2);
        }

        #usuario-modal h2 {
            text-align: center;
            margin-bottom: 1rem;
        }

        #usuario-modal p {
            margin: 8px 0;
        }

        /* Fade-in animation */
        @keyframes fadeIn {
            from {
                opacity: 0;
                transform: translateY(-10px);
            }

            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
    </style>
    <script>
        function showSection(id) {
            document.querySelectorAll("section").forEach(sec => sec.classList.remove("active"));
            document.getElementById(id).classList.add("active");

            document.querySelectorAll("nav a").forEach(link => link.classList.remove("active"));
            document.getElementById("link_" + id).classList.add("active");

            // Guardar sección actual en localStorage
            localStorage.setItem('seccionActiva', id);
        }


        window.onload = () => {
            const seccion = localStorage.getItem('seccionActiva') || 'usuarios';
            showSection(seccion);
        };

    </script>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</head>

<body>
    <header>
        <div class="logo">
            <img class="logo-icon" src="resources/logo.png" />
            <h1>Panel de Administración</h1>
        </div>
        <nav>
            <a href="#" id="link_usuarios" onclick="showSection('usuarios')">Reportes de Usuarios</a>
            <a href="#" id="link_propiedades" onclick="showSection('propiedades')">Reportes de Propiedades</a>
            <a href="#" id="link_estadisticas" onclick="showSection('estadisticas')">Estadísticas</a>

        </nav>
    </header>

    <!-- Reportes de Usuarios -->
    <section id="usuarios">
        <h2>Reportes de Usuarios</h2>
        <form method="GET">
            Ver:
            <select name="estado" onchange="this.form.submit()">
                <option value="pendiente" <?= ($_GET['estado'] ?? '') == 'pendiente' ? 'selected' : '' ?>>Pendientes
                </option>
                <option value="resuelto" <?= ($_GET['estado'] ?? '') == 'resuelto' ? 'selected' : '' ?>>Resueltos</option>
            </select>
        </form>
        <?php
        $estado_usuario = $_GET['estado'] ?? 'pendiente';
        $res = $conn->query("SELECT r.*, u1.nombre AS reportante, u2.nombre AS reportado
                         FROM reportes_usuario r
                         JOIN usuarios u1 ON r.id_reportante = u1.id
                         JOIN usuarios u2 ON r.id_reportado = u2.id
                         WHERE r.estado = '$estado_usuario'");
        ?>
        <table>
            <thead>
                <tr>
                    <th>Reportante</th>
                    <th>Reportado</th>
                    <th>Motivo</th>
                    <th>Fecha</th>
                    <th>Estado</th>
                    <th>Acción</th>
                </tr>
            </thead>
            <tbody>
                <?php while ($row = $res->fetch_assoc()): ?>
                    <tr>
                        <td><?= $row['reportante'] ?></td>
                        <td>
                            <button class="ver-usuario-btn" data-id="<?= $row['id_reportado'] ?>">
                                <?= $row['reportado'] ?>
                            </button>
                        </td>
                        <td><?= $row['motivo'] ?></td>
                        <td><?= $row['fecha_reporte'] ?></td>
                        <td><?= $row['estado'] ?></td>
                        <td>
                            <form action="acciones/cambiar_estado_usuario.php" method="POST">
                                <input type="hidden" name="id_usuario" value="<?= $row['id_reportado'] ?>">
                                <input type="hidden" name="id_reporte" value="<?= $row['id'] ?>">
                                <select name="estado_cuenta">
                                    <option value="habilitada">Habilitar</option>
                                    <option value="desactivada">Desactivar</option>
                                </select>
                                <button type="submit">Aplicar</button>
                            </form>
                        </td>
                    </tr>
                <?php endwhile; ?>
            </tbody>
        </table>
    </section>

    <!-- Reportes de Propiedades -->
    <section id="propiedades">
        <h2>Reportes de Propiedades</h2>
        <form method="GET">
            Ver:
            <select name="estado" onchange="this.form.submit()">
                <option value="pendiente" <?= ($_GET['estado'] ?? '') == 'pendiente' ? 'selected' : '' ?>>Pendientes
                </option>
                <option value="resuelto" <?= ($_GET['estado'] ?? '') == 'resuelto' ? 'selected' : '' ?>>Resueltos</option>
            </select>
        </form>
        <?php
        $estado_prop = $_GET['estado'] ?? 'pendiente';
        $res = $conn->query("SELECT r.*, u.nombre AS usuario
                         FROM reportes_propiedad r
                         JOIN usuarios u ON r.id_usuario = u.id
                         WHERE r.estado = '$estado_prop'");
        ?>
        <table>
            <thead>
                <tr>
                    <th>Usuario</th>
                    <th>Propiedad</th>
                    <th>Motivo</th>
                    <th>Fecha</th>
                    <th>Estado</th>
                    <th>Acción</th>
                </tr>
            </thead>
            <tbody>
                <?php while ($row = $res->fetch_assoc()): ?>
                    <tr>
                        <td><?= $row['usuario'] ?></td>
                        <td>
                            <button class="ver-propiedad-btn" data-id="<?= $row['id_propiedad'] ?>">Ver propiedad</button>
                        </td>
                        <td><?= $row['motivo'] ?></td>
                        <td><?= $row['fecha_reporte'] ?></td>
                        <td><?= $row['estado'] ?></td>
                        <td>
                            <form action="acciones/cambiar_visibilidad_propiedad.php" method="POST">
                                <input type="hidden" name="id_propiedad" value="<?= $row['id_propiedad'] ?>">
                                <input type="hidden" name="id_reporte" value="<?= $row['id'] ?>">
                                <select name="visible">
                                    <option value="si">Visible</option>
                                    <option value="no">No visible</option>
                                </select>
                                <button type="submit">Aplicar</button>
                            </form>
                        </td>
                    </tr>
                <?php endwhile; ?>
            </tbody>
        </table>
    </section>

    <div id="modal" class="modal">
        <div class="modal-content">
            <span class="close-btn">&times;</span>

            <div class="carousel" id="carousel">
                <!-- Imágenes se insertan aquí -->
            </div>

            <div class="datos">
                <p><strong>Tipo:</strong> <span id="tipo"></span></p>
                <p><strong>Operación:</strong> <span id="operacion"></span></p>
                <p style="display: none;"><strong>Ubicación:</strong> <span id="ubicacion"></span></p>
                <p><strong>Precio:</strong> <span id="precio"></span></p>
                <p><strong>Características:</strong> <span id="caracteristicas"></span></p>
                <button id="ver-ubicacion-btn">Ver ubicación en Google Maps</button>

            </div>

            <div class="carousel-controls">
                <button id="prev-img">⟨</button>
                <button id="next-img">⟩</button>
            </div>
        </div>

    </div>
    <div id="usuario-modal" style="display:none;">
        <div class="modal-content">
            <span id="cerrar-modal-usuario">&times;</span>
            <h2>Información del usuario</h2>
            <img id="foto-usuario" src="" alt="Foto de perfil" width="150">
            <p><strong>Nombre:</strong> <span id="nombre-usuario"></span></p>
            <p><strong>Correo:</strong> <span id="correo-usuario"></span></p>
            <p><strong>Teléfono:</strong> <span id="telefono-usuario"></span></p>
            <p><strong>Tipo de usuario:</strong> <span id="tipo-usuario"></span></p>
            <p><strong>Estado de cuenta:</strong> <span id="estado-cuenta"></span></p>
        </div>
    </div>

    <!-- Estadísticas -->
    <section id="estadisticas">
        <h2>Estadísticas del sitio</h2>
        <label>Ver por:
            <select id="periodoSelect">
                <option value="dia">Día</option>
                <option value="semana">Semana</option>
                <option value="mes">Mes</option>
                <option value="ano">Año</option>
            </select>
        </label>
        <div class="graficas">
            <div class="chart-container">
                <canvas id="usuariosChart"></canvas>
            </div>
            <div class="chart-container">
                <canvas id="propiedadesChart"></canvas>
            </div>
            <div class="chart-container">
                <canvas id="mensajesChart"></canvas>
            </div>
        </div>


        <script>
            const ctxUsuarios = document.getElementById('usuariosChart');
            const ctxPropiedades = document.getElementById('propiedadesChart');
            const ctxMensajes = document.getElementById('mensajesChart');

            let usuariosChart, propiedadesChart, mensajesChart;

            function crearGraficas(labels, usuarios, propiedades, mensajes) {
                if (usuariosChart) usuariosChart.destroy();
                if (propiedadesChart) propiedadesChart.destroy();
                if (mensajesChart) mensajesChart.destroy();

                usuariosChart = new Chart(ctxUsuarios, {
                    type: 'line',
                    data: {
                        labels: labels,
                        datasets: [{
                            label: 'Nuevos Usuarios',
                            data: usuarios,
                            borderColor: 'blue',
                            fill: false
                        }]
                    }
                });

                propiedadesChart = new Chart(ctxPropiedades, {
                    type: 'line',
                    data: {
                        labels: labels,
                        datasets: [{
                            label: 'Nuevas Propiedades',
                            data: propiedades,
                            borderColor: 'green',
                            fill: false
                        }]
                    }
                });

                mensajesChart = new Chart(ctxMensajes, {
                    type: 'line',
                    data: {
                        labels: labels,
                        datasets: [{
                            label: 'Mensajes Enviados',
                            data: mensajes,
                            borderColor: 'orange',
                            fill: false
                        }]
                    }
                });
            }

            // Cargar datos por defecto al iniciar
            window.addEventListener('DOMContentLoaded', () => {
                fetch(`getdatos.php?periodo=dia`)
                    .then(res => res.json())
                    .then(data => {
                        crearGraficas(data.labels, data.usuarios, data.propiedades, data.mensajes);
                    });
            });

            // Cargar datos al cambiar el periodo
            document.getElementById('periodoSelect').addEventListener('change', function () {
                const periodo = this.value;
                fetch(`getdatos.php?periodo=${periodo}`)
                    .then(res => res.json())
                    .then(data => {
                        crearGraficas(data.labels, data.usuarios, data.propiedades, data.mensajes);
                    });
            });

        </script>

    </section>
    <script>
        document.addEventListener('DOMContentLoaded', function () {
            // Cuando se hace clic en un nombre
            document.querySelectorAll('.ver-usuario-btn').forEach(btn => {
                btn.addEventListener('click', function () {
                    const idUsuario = this.dataset.id;

                    fetch(`obtener_usuario.php?id=${idUsuario}`)
                        .then(response => response.json())
                        .then(data => {
                            document.getElementById('foto-usuario').src = data.foto_perfil || 'img/default.png';
                            document.getElementById('nombre-usuario').textContent = data.nombre;
                            document.getElementById('correo-usuario').textContent = data.correo;
                            document.getElementById('telefono-usuario').textContent = data.telefono;
                            document.getElementById('tipo-usuario').textContent = data.tipo_usuario;
                            document.getElementById('estado-cuenta').textContent = data.estado_cuenta;

                            document.getElementById('usuario-modal').style.display = 'block';
                        });
                });
            });

            // Cerrar el modal
            document.getElementById('cerrar-modal-usuario').onclick = function () {
                document.getElementById('usuario-modal').style.display = 'none';
            };
        });
    </script>

    <script>
        let currentImg = 0;
        let imageElements = [];

        document.querySelectorAll('.ver-propiedad-btn').forEach(btn => {
            btn.addEventListener('click', function () {
                const id = this.dataset.id;

                fetch('obtener_propiedad.php', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                    body: 'id=' + id
                })
                    .then(response => response.json())
                    .then(data => {
                        // Rellenar datos normales
                        document.getElementById('tipo').textContent = data.tipo_propiedad;
                        document.getElementById('operacion').textContent = data.tipo_operacion;
                        document.getElementById('ubicacion').textContent = data.ubicacion;
                        document.getElementById('precio').textContent = '$' + parseFloat(data.precio).toFixed(2);
                        document.getElementById('caracteristicas').textContent = data.caracteristicas || 'N/A';

                        // Manejo de ubicación
                        const btnUbicacion = document.getElementById('ver-ubicacion-btn');
                        btnUbicacion.onclick = function () {
                            const coords = data.ubicacion; // Ej: "19.3059,-99.0720"
                            const url = `https://www.google.com/maps?q=${coords}`;
                            window.open(url, '_blank');
                        };

                        // Imágenes...
                        const carousel = document.getElementById('carousel');
                        carousel.innerHTML = '';
                        data.imagenes.forEach((ruta, index) => {
                            const img = document.createElement('img');
                            img.src = ruta;
                            if (index === 0) img.classList.add('active');
                            carousel.appendChild(img);
                        });

                        imageElements = Array.from(carousel.querySelectorAll('img'));
                        currentImg = 0;

                        // Mostrar modal
                        document.getElementById('modal').style.display = 'block';
                    });

            });
        });

        document.querySelector('.close-btn').addEventListener('click', () => {
            document.getElementById('modal').style.display = 'none';
        });

        // Navegación del carrusel
        document.getElementById('prev-img').addEventListener('click', () => {
            if (imageElements.length === 0) return;
            imageElements[currentImg].classList.remove('active');
            currentImg = (currentImg - 1 + imageElements.length) % imageElements.length;
            imageElements[currentImg].classList.add('active');
        });

        document.getElementById('next-img').addEventListener('click', () => {
            if (imageElements.length === 0) return;
            imageElements[currentImg].classList.remove('active');
            currentImg = (currentImg + 1) % imageElements.length;
            imageElements[currentImg].classList.add('active');
        });
    </script>
</body>

</html>