<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_usuario = $_POST['id_usuario'];
    $id_propiedad = $_POST['id_propiedad'];

    $sql = "SELECT 1 FROM favoritos WHERE id_usuario = ? AND id_propiedad = ? LIMIT 1";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id_usuario, $id_propiedad]);

        if ($stmt->fetch()) {
            $response['favorita'] = true;
            $response['message'] = "La propiedad está en favoritos";
        } else {
            $response['favorita'] = false;
            $response['message'] = "La propiedad no está en favoritos";
        }

        $response['success'] = true;

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al verificar favorito: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
