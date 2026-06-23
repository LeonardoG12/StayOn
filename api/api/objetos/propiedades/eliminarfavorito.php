<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_usuario = $_POST['id_usuario'];
    $id_propiedad = $_POST['id_propiedad'];

    $sql = "DELETE FROM favoritos WHERE id_usuario = ? AND id_propiedad = ?";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id_usuario, $id_propiedad]);

        if ($stmt->rowCount() > 0) {
            $response['success'] = true;
            $response['message'] = "Propiedad eliminada de favoritos correctamente";
        } else {
            $response['success'] = false;
            $response['message'] = "No se encontró la propiedad en favoritos";
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al eliminar de favoritos: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
