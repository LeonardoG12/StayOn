<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();
$response = []; 
if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];
    $id_usuario = $_POST['id_usuario'];
    $dia_pago = $_POST['dia_pago'];

    $sql = "INSERT INTO ocupaciones_propiedades (id_propiedad, id_usuario, dia_pago) VALUES (?, ?, ?)";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id_propiedad, $id_usuario, $dia_pago]);

        if ($stmt->rowCount() > 0) {
            $response['success'] = true;
            $response['message'] = "Ocupación insertada correctamente";
        } else {
            $response['success'] = false;
            $response['message'] = "No se pudo insertar la ocupación";
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al insertar ocupación: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}
echo json_encode($response);
?>