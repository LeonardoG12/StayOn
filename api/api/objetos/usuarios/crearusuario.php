<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $nombre = $_POST['nombre'];
    $correo = $_POST['correo'];
    $telefono = $_POST['telefono'];
    $contrasena = password_hash($_POST['contrasena'], PASSWORD_DEFAULT);
    $tipo_usuario = $_POST['tipo_usuario'];

    $sql = "INSERT INTO usuarios (nombre, correo, telefono, contrasena, tipo_usuario)
            VALUES (?, ?, ?, ?, ?)";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$nombre, $correo, $telefono, $contrasena, $tipo_usuario]);

        $response['success'] = true;
        $response['message'] = "Usuario insertado correctamente";

    } catch (PDOException $e) {
        if ($e->getCode() == 23000) { 
            $response['success'] = false;
            $response['message'] = "El correo ya está registrado";
        } else {
            $response['success'] = false;
            $response['message'] = "Error al insertar usuario: " . $e->getMessage();
        }
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
