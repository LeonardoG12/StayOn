<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];

    $sql = "DELETE FROM ocupaciones_propiedades WHERE id_propiedad = ?";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([ $id_propiedad ]);

        if ($stmt->rowCount() > 0) {
            $response['success'] = true;
            $response['message'] = "Ocupaciones eliminadas correctamente.";
        } else {
            $response['success'] = true;
            $response['message'] = "No se encontraron ocupaciones para eliminar.";
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al eliminar ocupaciones: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
