<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id = $_POST['id_usuario'];

    $sql = "SELECT estado_cuenta FROM usuarios WHERE id = ?";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id]);
        $usuario = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($usuario) {
            $response['success'] = true;
            $response['estado_cuenta'] = $usuario['estado_cuenta'];
        } else {
            $response['success'] = false;
            $response['message'] = "La cuenta ha sido desactivada o no existe";
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al iniciar sesión: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
