<?php
include '../db.php';
$id_prop = $_POST['id_propiedad'];
$vis = $_POST['visible'];
$id_reporte = $_POST['id_reporte'];
$conn->query("UPDATE propiedades SET visible = '$vis' WHERE id = $id_prop");
$conn->query("UPDATE reportes_propiedad SET estado = 'resuelto' WHERE id = $id_reporte");
header("Location: ../index.php#propiedades");

