<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {

    $id_usuario = $_POST['id_usuario'];

    $sql = "
       SELECT 
            p.id,
            p.tipo_propiedad,
            p.tipo_operacion,
            p.estado,
            p.municipio,
            p.ubicacion,
            p.precio,
            p.caracteristicas,
            i.ruta AS ruta_imagen
        FROM favoritos f
        JOIN propiedades p ON f.id_propiedad = p.id
        LEFT JOIN imagenes_propiedades i ON i.id_propiedad = p.id
        WHERE f.id_usuario = ? AND p.visible = 'si'
        GROUP BY p.id;
    ";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id_usuario]);
        $favoritos = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $response['success'] = true;
        $response['propiedades'] = $favoritos;

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al obtener favoritos: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
