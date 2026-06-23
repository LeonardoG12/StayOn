<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];

    $sql = "SELECT 1 FROM ocupaciones_propiedades WHERE  id_propiedad = ? LIMIT 1";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([ $id_propiedad]);

        if ($stmt->fetch()) {
            $response['ocupada'] = true;
            $response['message'] = "La propiedad está ocupada";
        } else {
            $response['ocupada'] = false;
            $response['message'] = "La propiedad no está ocupada";
        }

        $response['success'] = true;

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al verificar ocupación: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
