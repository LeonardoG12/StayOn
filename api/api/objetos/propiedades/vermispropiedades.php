<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_usuario = $_POST['id_usuario'];
    $accion = $_POST['accion'];
    switch ($accion) {
        case 'todas':
            $sql = "SELECT 
                p.id,
                p.tipo_propiedad,
                p.tipo_operacion,
                p.estado,
                p.municipio,
                p.colonia_calle,
                p.precio,
                p.visible,
                p.estado,
                (SELECT ruta 
                 FROM imagenes_propiedades 
                 WHERE id_propiedad = p.id 
                 LIMIT 1) AS ruta_imagen
            FROM propiedades p
            WHERE p.id_usuario = ?";

            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$id_usuario]);
                $propiedades = $stmt->fetchAll(PDO::FETCH_ASSOC);

                $response['success'] = true;
                $response['propiedades_usuario'] = $propiedades;

            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al obtener propiedades: " . $e->getMessage();
            }
            break;
        case 'visibles':
            $sql = "SELECT 
                    p.id,
                    p.tipo_propiedad,
                    p.tipo_operacion,
                    p.colonia_calle,
                    p.estado,
                    p.municipio,
                    p.precio,
                    p.visible,
                    p.estado,
                    (
                        SELECT ruta 
                        FROM imagenes_propiedades 
                        WHERE id_propiedad = p.id 
                        LIMIT 1
                    ) AS ruta_imagen
                FROM propiedades p
                WHERE p.id_usuario = ?
                AND p.visible = 'si';
                ";

            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$id_usuario]);
                $propiedades = $stmt->fetchAll(PDO::FETCH_ASSOC);

                $response['success'] = true;
                $response['propiedades_usuario'] = $propiedades;

            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al obtener propiedades: " . $e->getMessage();
            }
            break;
        case 'invisibles':
            $sql = "SELECT 
                    p.id,
                    p.tipo_propiedad,
                    p.tipo_operacion,
                    p.estado,
                    p.colonia_calle,
                    p.municipio,
                    p.precio,
                    p.visible,
                    p.estado,
                    (
                        SELECT ruta 
                        FROM imagenes_propiedades 
                        WHERE id_propiedad = p.id 
                        LIMIT 1
                    ) AS ruta_imagen
                FROM propiedades p
                WHERE p.id_usuario = ?
                AND p.visible = 'no';
                ";
            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$id_usuario]);
                $propiedades = $stmt->fetchAll(PDO::FETCH_ASSOC);

                $response['success'] = true;
                $response['propiedades_usuario'] = $propiedades;

            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al obtener propiedades: " . $e->getMessage();
            }
            break;
        case 'ocupadas':
            $sql = "SELECT
                p.id,
                p.tipo_propiedad,
                p.tipo_operacion,
                p.estado,
                p.municipio,
                p.precio,
                p.visible,
                (
                    SELECT ruta
                    FROM imagenes_propiedades
                    WHERE id_propiedad = p.id
                    LIMIT 1
                ) AS ruta_imagen
            FROM propiedades p
            JOIN ocupaciones_propiedades o ON p.id = o.id_propiedad
            WHERE p.id_usuario = ?
              AND p.tipo_operacion = 'alquiler'";

            try {
                $stmt = $conn->prepare($sql);
                $stmt->execute([$id_usuario]);
                $propiedades = $stmt->fetchAll(PDO::FETCH_ASSOC);

                $response['success'] = true;
                $response['propiedades_usuario'] = $propiedades;

            } catch (PDOException $e) {
                $response['success'] = false;
                $response['message'] = "Error al obtener propiedades ocupadas: " . $e->getMessage();
            }
            break;

            break;

    }
} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>