<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];
    $accion = $_POST['accion'];
    $nuevos_datos = $_POST['nuevos_datos'];

    switch ($accion) {
        case 'tipo_propiedad':
            $sql = "UPDATE propiedades SET tipo_propiedad = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Tipo de propiedad actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el tipo de propiedad o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar el tipo de propiedad: " . $e->getMessage();
            }

            break;
        case 'tipo_operacion':
            $sql = "UPDATE propiedades SET tipo_operacion = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Tipo de operación actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el tipo de operación o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar el tipo de operación: " . $e->getMessage();
            }
            break;
        case 'estado':
            $sql = "UPDATE propiedades SET estado = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Estado actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó la dirección o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar la dirección: " . $e->getMessage();
            }
            break;
        case 'municipio':
            $sql = "UPDATE propiedades SET municipio = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Municipio actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó la dirección o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar la dirección: " . $e->getMessage();
            }
            break;
            case 'colonia_calle':
                $sql = "UPDATE propiedades SET colonia_calle = ? WHERE id = ?";
                try {
                    $stmt = $conn->prepare($sql);
                    $stmt->execute([$nuevos_datos, $id_propiedad]);
                    if ($stmt->rowCount() > 0) {
                        $response['success'] = true;
                        $response['message'] = "Colonia y calle  actualizado correctamente";
                    } else {
                        $response['success'] = false;
                        $response['message'] = "No se actualizó la dirección o no hubo cambios.";
                    }
                } catch (PDOException $e) {
                    $response['success'] = false;
                    $response['message'] = "Error al actualizar la dirección: " . $e->getMessage();
                }
                break;
        case 'ubicacion':
            $sql = "UPDATE propiedades SET ubicacion = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Ubicación actualizada correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó la ubicación o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar la ubicación: " . $e->getMessage();
            }
            break;
        case 'precio':
            $sql = "UPDATE propiedades SET precio = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Precio actualizado correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó el precio o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar el precio: " . $e->getMessage();
            }
            break;
        case 'caracteristicas':
            $sql = "UPDATE propiedades SET caracteristicas = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Características actualizadas correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó las características o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar las características: " . $e->getMessage();
            }
            break;
        case 'visible':
            $sql = "UPDATE propiedades SET visible = ? WHERE id = ?";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos, $id_propiedad]);
                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Visibilidad actualizada correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se actualizó la visibilidad o no hubo cambios.";
                }
            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al actualizar la visibilidad: " . $e->getMessage();
            }
            break;

        case 'eliminar_imagen':

            $sql = "SELECT ruta FROM imagenes_propiedades WHERE id = ?";
            $stmt = $conn->prepare($sql);
            $stmt->execute([$nuevos_datos]);
            $imagen = $stmt->fetch(PDO::FETCH_ASSOC);
            if ($imagen) {

                $ruta_imagen = '../../' . $imagen['ruta'];

                if (file_exists($ruta_imagen)) {
                    if (unlink($ruta_imagen)) {
                    } else {
                        error_log("No se pudo eliminar el archivo: $ruta_imagen");
                    }
                } else {
                    error_log("Archivo no encontrado: $ruta_imagen");
                }

                $sql = "DELETE FROM imagenes_propiedades WHERE id = ?";
                $stmt = $conn->prepare($sql);
                $stmt->execute([$nuevos_datos]);

                if ($stmt->rowCount() > 0) {
                    $response['success'] = true;
                    $response['message'] = "Imagen eliminada correctamente";
                } else {
                    $response['success'] = false;
                    $response['message'] = "No se eliminó la imagen o no hubo cambios.";
                }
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