<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();
$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_usuario = $_POST['id_usuario'];
    $imagen_base64 = $_POST['imagen_base64'];

    $sql = "SELECT foto_perfil FROM usuarios WHERE id = ?";
    $stmt = $conn->prepare($sql);
    $stmt->execute([$id_usuario]);
    $usuario = $stmt->fetch(PDO::FETCH_ASSOC);

    if ($usuario) {
        if (!empty($usuario['foto_perfil'])) {
            $ruta_actual = '../../' . $usuario['foto_perfil'];
            if (file_exists($ruta_actual)) {
                if (!unlink($ruta_actual)) {
                    error_log("No se pudo eliminar la foto actual: $ruta_actual");
                }
            } else {
                error_log("Foto de perfil no encontrada: $ruta_actual");
            }
        }

        $directorio = '../../uploads/perfiles/';
        if (!file_exists($directorio)) {
            mkdir($directorio, 0777, true);
        }

        $nombre_archivo = uniqid('perfil_') . '.jpg';
        $ruta_completa = $directorio . $nombre_archivo;

        if (strpos($imagen_base64, 'base64,') !== false) {
            $imagen_base64 = explode('base64,', $imagen_base64)[1];
        }

        $imagen_binaria = base64_decode($imagen_base64);

        if (file_put_contents($ruta_completa, $imagen_binaria)) {

            $ruta_guardada = 'uploads/perfiles/' . $nombre_archivo;

            $sql_update = "UPDATE usuarios SET foto_perfil = ? WHERE id = ?";
            $stmt_update = $conn->prepare($sql_update);

            if ($stmt_update->execute([$ruta_guardada, $id_usuario])) {
                $response['success'] = true;
                $response['message'] = "Foto de perfil actualizada correctamente";
                $response['ruta'] = $ruta_guardada;
            } else {
                $response['success'] = false;
                $response['message'] = "Error al actualizar la foto en la base de datos.";
            }

        } else {
            $response['success'] = false;
            $response['message'] = "No se pudo guardar la nueva imagen en el servidor.";
        }

    } else {
        $response['success'] = false;
        $response['message'] = "Usuario no encontrado.";
    }
} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido.";
}

echo json_encode($response);

?>
