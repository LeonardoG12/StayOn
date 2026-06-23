<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $tipo_propiedad = $_POST['tipo_propiedad'] ?? '';
    $tipo_operacion = $_POST['tipo_operacion'] ?? '';
    $estado = $_POST['estado'] ?? '';
    $municipio = $_POST['municipio'] ?? '';
    $precio_desde = isset($_POST['precio_desde']) ? floatval($_POST['precio_desde']) : 0;
    $precio_hasta = isset($_POST['precio_hasta']) ? floatval($_POST['precio_hasta']) : PHP_FLOAT_MAX;

    try {
        $sql = "SELECT p.*, 
                (SELECT ruta 
                 FROM imagenes_propiedades ip 
                 WHERE ip.id_propiedad = p.id 
                 LIMIT 1) AS ruta_imagen
                FROM propiedades p
                WHERE p.tipo_propiedad = ?
                  AND p.tipo_operacion = ?
                  AND p.estado = ?
                  AND p.municipio = ?
                  AND p.precio BETWEEN ? AND ?
                  AND p.visible = 'si'";

        $params = [
            $tipo_propiedad,
            $tipo_operacion,
            $estado,
            $municipio,
            $precio_desde,
            $precio_hasta
        ];

        $stmt = $conn->prepare($sql);
        $stmt->execute($params);
        $propiedades = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $response['success'] = true;
        $response['propiedades'] = $propiedades;

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error en la consulta: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>