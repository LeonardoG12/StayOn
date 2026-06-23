
<?php
include '../db.php';
$id_usuario = $_POST['id_usuario'];
$estado = $_POST['estado_cuenta'];
$id_reporte = $_POST['id_reporte'];
$conn->query("UPDATE usuarios SET estado_cuenta = '$estado' WHERE id = $id_usuario");
$conn->query("UPDATE reportes_usuario SET estado = 'resuelto' WHERE id = $id_reporte");
header("Location: ../index.php#usuarios");

