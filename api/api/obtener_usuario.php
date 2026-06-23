<?php
include 'db.php'; // Ajusta el path si es diferente

if (isset($_GET['id'])) {
    $id = intval($_GET['id']);
    $stmt = $conn->prepare("SELECT nombre, correo, telefono, tipo_usuario, estado_cuenta, foto_perfil FROM usuarios WHERE id = ?");
    $stmt->bind_param("i", $id);
    $stmt->execute();
    $stmt->bind_result($nombre, $correo, $telefono, $tipo_usuario, $estado_cuenta, $foto_perfil);
    
    if ($stmt->fetch()) {
        echo json_encode([
            "nombre" => $nombre,
            "correo" => $correo,
            "telefono" => $telefono,
            "tipo_usuario" => $tipo_usuario,
            "estado_cuenta" => $estado_cuenta,
            "foto_perfil" => $foto_perfil
        ]);
    } else {
        echo json_encode(["error" => "Usuario no encontrado"]);
    }

    $stmt->close();
} else {
    echo json_encode(["error" => "ID no válido"]);
}
?>
