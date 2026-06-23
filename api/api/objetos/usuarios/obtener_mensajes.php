<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_remitente = $_POST['id_remitente'];
    $id_receptor = $_POST['id_receptor'];

    $sql_usuario = "SELECT id, nombre, foto_perfil FROM usuarios WHERE id = ?";

    try {
        $stmt = $conn->prepare($sql_usuario);
        $stmt->execute([$id_receptor]);
        $usuario = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($usuario) {
            $response['success'] = true;
            $response['usuario'] = $usuario;

            $sql_mensajes = "SELECT * FROM mensajes_chat WHERE emisor_id = ? AND  receptor_id = ? OR emisor_id =  ? AND  receptor_id = ? ORDER BY fecha_envio ASC;";
            $stmt_mensajes = $conn->prepare($sql_mensajes);
            $stmt_mensajes->execute([$id_remitente, $id_receptor, $id_receptor, $id_remitente]);
            $mensajes = $stmt_mensajes->fetchAll(PDO::FETCH_ASSOC);
            if ($mensajes) {
                $response['mensajes'] = $mensajes;
            } else {
                $response['mensajes'] = null;
            }
        } else {
            $response['success'] = false;
            $response['usuario'] = null;
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>