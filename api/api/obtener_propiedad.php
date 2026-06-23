<?php
if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['id'])) {
    require 'db.php';

    $id = intval($_POST['id']);

    // Datos de la propiedad
    $stmt = $conn->prepare("SELECT tipo_propiedad, tipo_operacion, ubicacion, precio, caracteristicas FROM propiedades WHERE id = ?");
    $stmt->bind_param("i", $id);
    $stmt->execute();
    $propiedad = $stmt->get_result()->fetch_assoc();

    // Imágenes
    $stmt_imgs = $conn->prepare("SELECT ruta FROM imagenes_propiedades WHERE id_propiedad = ?");
    $stmt_imgs->bind_param("i", $id);
    $stmt_imgs->execute();
    $resultado_imgs = $stmt_imgs->get_result();

    $imagenes = [];
    while ($fila = $resultado_imgs->fetch_assoc()) {
        $imagenes[] = $fila['ruta'];
    }

    $propiedad['imagenes'] = $imagenes;

    header('Content-Type: application/json');
    echo json_encode($propiedad);
}
?>
