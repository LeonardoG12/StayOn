<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_remitente = $_POST['id_remitente'];
    $id_receptor = $_POST['id_receptor'];
    $mensaje = trim($_POST['mensaje']);

    if (!empty($mensaje)) {
        $sql_insert = "INSERT INTO mensajes_chat (emisor_id, receptor_id, mensaje) VALUES (?, ?, ?)";

        try {
            $stmt = $conn->prepare($sql_insert);
            $stmt->execute([$id_remitente, $id_receptor, $mensaje]);

            $response['success'] = true;
            $response['message'] = 'Mensaje enviado correctamente';

        } catch (PDOException $e) {
            $response['success'] = false;
            $response['message'] = "Error al insertar el mensaje: " .  $e->getMessage();
        }

    } else {
        $response['success'] = false;
        $response['message'] = "El mensaje no puede estar vacío";
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>