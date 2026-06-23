<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];
    
    $sql = "SELECT ruta FROM imagenes_propiedades WHERE id = ?";
    $stmt = $conn->prepare($sql);
    $stmt->execute([$id_propiedad]);
    $imagenes = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    foreach ($imagenes as $imagen) {
        $ruta_imagen = '../../' . $imagen['ruta'];
    
        if (file_exists($ruta_imagen)) {
            if (!unlink($ruta_imagen)) {
                error_log("No se pudo eliminar el archivo: $ruta_imagen");
            }
        } else {
            error_log("Archivo no encontrado: $ruta_imagen");
        }
    }
    
    $sql = "DELETE FROM imagenes_propiedades WHERE id = ?";
    $stmt = $conn->prepare($sql);
    $stmt->execute([$id_propiedad]);
    
    $sql = "DELETE FROM propiedades WHERE id = ?";
    $stmt = $conn->prepare($sql);
    $stmt->execute([$id_propiedad]);
    
    if ($stmt->rowCount() > 0) {
        $response['success'] = true;
        $response['message'] = "Propiedad e imágenes eliminadas correctamente.";
    } else {
        $response['success'] = false;
        $response['message'] = "No se pudo eliminar la propiedad o no existía.";
    }
    
}else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}
echo json_encode($response);
?>