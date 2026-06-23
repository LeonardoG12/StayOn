<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];

    // Consulta para obtener los datos de la propiedad y del usuario
    $sql_propiedad = "SELECT 
                        p.id,
                        p.id_usuario,
                        p.tipo_propiedad,
                        p.tipo_operacion,
                        p.estado,
                        p.municipio,
                        p.colonia_calle,
                        p.ubicacion,
                        p.precio,
                        p.caracteristicas,
                        p.visible,
                        u.nombre AS nombre_propietario,
                        u.telefono AS telefono,
                        u.foto_perfil AS foto_perfil
                      FROM propiedades p
                      INNER JOIN usuarios u ON p.id_usuario = u.id
                      WHERE p.id = ?";

    // Consulta para obtener las imágenes de la propiedad
    $sql_imagenes = "SELECT id, ruta FROM imagenes_propiedades WHERE id_propiedad = ?";

    try {
        // Obtener datos de la propiedad + usuario
        $stmt = $conn->prepare($sql_propiedad);
        $stmt->execute([$id_propiedad]);
        $propiedad = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($propiedad) {
            $stmt_img = $conn->prepare($sql_imagenes);
            $stmt_img->execute([$id_propiedad]);
            $imagenes = $stmt_img->fetchAll(PDO::FETCH_ASSOC);

            $propiedad['imagenes'] = $imagenes;

            $response['success'] = true;
            $response['propiedad'] = $propiedad;
        } else {
            $response['success'] = false;
            $response['message'] = 'Propiedad no encontrada';
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al obtener los datos: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
