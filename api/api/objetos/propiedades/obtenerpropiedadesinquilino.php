<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $estado = $_POST['estado'] ?? '';
    $municipio = $_POST['municipio'] ?? '';
    $tipo_operacion = $_POST['tipo_operacion'] ?? '';

    // Asegurar que excluir_ids sea siempre un array
    $excluirIds = [];
    if (isset($_POST['excluir_ids'])) {
        if (is_array($_POST['excluir_ids'])) {
            $excluirIds = $_POST['excluir_ids'];
        } else {
            $excluirIds = [$_POST['excluir_ids']];
        }
    }

    $limite = 10;

    try {
        $sqlCount = "SELECT COUNT(*) as total FROM propiedades 
                     WHERE estado = ? AND municipio = ? 
                     AND tipo_operacion = ? AND visible = 'si'";

        $paramsCount = [$estado, $municipio, $tipo_operacion];

        if (count($excluirIds) > 0) {
            $placeholders = implode(',', array_fill(0, count($excluirIds), '?'));
            $sqlCount .= " AND id NOT IN ($placeholders)";
            $paramsCount = array_merge($paramsCount, $excluirIds);
        }

        $stmtCount = $conn->prepare($sqlCount);
        $stmtCount->execute($paramsCount);
        $total = $stmtCount->fetch(PDO::FETCH_ASSOC)['total'];

        if ($total == 0) {
            $response['success'] = true;
            $response['propiedades'] = [];
        } else {
            // 2. Consulta para obtener propiedades aleatorias
            $offset = rand(0, max(0, $total - $limite));

            $sql = "SELECT p.*, 
            (SELECT ruta 
                    FROM imagenes_propiedades ip 
                    WHERE ip.id_propiedad = p.id 
                    LIMIT 1) AS ruta_imagen
                    FROM propiedades p
                    WHERE p.estado = ? AND p.municipio = ? 
                    AND p.tipo_operacion = ? AND p.visible = 'si'";


            $params = [$estado, $municipio, $tipo_operacion];

            if (count($excluirIds) > 0) {
                $sql .= " AND id NOT IN ($placeholders)";
                $params = array_merge($params, $excluirIds);
            }

            $sql .= " LIMIT $limite OFFSET $offset";

            $stmt = $conn->prepare($sql);
            $stmt->execute($params);
            $propiedades = $stmt->fetchAll(PDO::FETCH_ASSOC);

            $response['success'] = true;
            $response['propiedades'] = $propiedades;
        }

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
