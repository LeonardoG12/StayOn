<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];
    $imagen_base64 = $_POST['imagen_base64'];

    $directorio = '../../uploads/propiedades/';
    if (!file_exists($directorio)) {
        mkdir($directorio, 0777, true);
    }

    $nombre_archivo = uniqid('img_') . '.jpg';
    $ruta_completa = $directorio . $nombre_archivo;

    if (strpos($imagen_base64, 'base64,') !== false) {
        $imagen_base64 = explode('base64,', $imagen_base64)[1];
    }

    $imagen_binaria = base64_decode($imagen_base64);
    if (file_put_contents($ruta_completa, $imagen_binaria)) {

        $ruta_guardada = 'uploads/propiedades/' . $nombre_archivo;

        $sql = "INSERT INTO imagenes_propiedades (id_propiedad, ruta) VALUES (?, ?)";
        try {
            $stmt = $conn->prepare($sql);
            $stmt->execute([$id_propiedad, $ruta_guardada]);

            $response['success'] = true;
            $response['message'] = "Imagen guardada correctamente";
            $response['ruta'] = $ruta_guardada;

        } catch (PDOException $e) {
            $response['success'] = false;
            $response['message'] = "Error al guardar ruta en BD: " . $e->getMessage();
        }

    } else {
        $response['success'] = false;
        $response['message'] = "No se pudo guardar la imagen en el servidor.";
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
