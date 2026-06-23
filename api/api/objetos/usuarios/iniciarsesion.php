<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $correo = $_POST['correo'];
    $contrasena = $_POST['contrasena'];

    $sql = "SELECT id, tipo_usuario, contrasena, estado_cuenta FROM usuarios WHERE correo = ?";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$correo]);
        $usuario = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($usuario && password_verify($contrasena, $usuario['contrasena'])) {
            $response['success'] = true;
            $response['id_usuario'] = $usuario['id'];
            $response['tipo_usuario'] = $usuario['tipo_usuario'];
            $response['estado_cuenta'] = $usuario['estado_cuenta'];
        } else {
            $response['success'] = false;
            $response['message'] = "Correo o contraseña incorrectos";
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
