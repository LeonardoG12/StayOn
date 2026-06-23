<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_usuario = $_POST['id_usuario'];
    $accion = $_POST['accion'];
    $nuevos_datos = $_POST['nuevos_datos'];

    switch ($accion) {
        case 'nombre':
            $sql = "UPDATE usuarios SET nombre = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_usuario]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Nombre actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el nombre de usuario o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar el nombre de usuario: " . $e->getMessage();
            }

            break;
        case 'correo':
            $sql = "UPDATE usuarios SET correo = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_usuario]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Correo actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el correo de usuario o no hubo cambios.";
                }
            } catch (PDOException $e) {
                if ($e->getCode() == 23000) {
                    $response['success'] = false;
                    $response['message'] = "El correo ya está registrado";
                } else {
                    $response['success'] = false;
                    $response['message'] = "Error al actualizar el correo de usuario: " . $e->getMessage();
                }
            }
            break;
        case 'telefono':
            $sql = "UPDATE usuarios SET telefono = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_usuario]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Teléfono actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el teléfono de usuario o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar el teléfono de usuario: " . $e->getMessage();
            }
            break;
        case 'verificar_contrasena':
            $sql = "SELECT contrasena FROM usuarios WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$id_usuario]);
                $usuario = $stmt->fetch(PDO::FETCH_ASSOC);
                if ($usuario && password_verify($nuevos_datos, $usuario['contrasena'])) {
                    $response['success'] = true;
                    $response['message'] = "Contraseña verificada correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "Contraseña incorrecta";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al verificar la contraseña de usuario: " . $e->getMessage();
            }
            break;
        case 'contrasena':
            $contrasena = password_hash($nuevos_datos, PASSWORD_DEFAULT);
            $sql = "UPDATE usuarios SET contrasena = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$contrasena, $id_usuario]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Contraseña actualizada correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó la contraseña de usuario o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar la contraseña de usuario: " . $e->getMessage();
            }
            break;
        case 'estado':
            $sql = "UPDATE usuarios SET estado = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_usuario]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Estado actualizada correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el estado de usuario o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar el estado: " . $e->getMessage();
            }
            break;
        case 'municipio':
            $sql = "UPDATE usuarios SET municipio = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_usuario]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Municipio actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el municipio o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar el municipio: " . $e->getMessage();
            }
            break;
        default:
            $response['success'] = false;
            $response['message'] = "Acción no válida";
            break;

    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>