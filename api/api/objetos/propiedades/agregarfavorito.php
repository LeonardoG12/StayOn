<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_usuario = $_POST['id_usuario'];
    $id_propiedad = $_POST['id_propiedad'];

    $sql = "INSERT INTO favoritos (id_usuario, id_propiedad) VALUES (?, ?)";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id_usuario, $id_propiedad]);

        $response['success'] = true;
        $response['message'] = "Propiedad agregada a favoritos correctamente";

    } catch (PDOException $e) {
        $response['success'] = false;
        if ($e->getCode() == 23000) {
            $response['message'] = "Esta propiedad ya está en tus favoritos.";
        } else {
            $response['message'] = "Error al agregar a favoritos: " . $e->getMessage();
        }
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
