<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_propiedad = $_POST['id_propiedad'];

    $sql = "SELECT 
                op.*, 
                u.nombre AS nombre_usuario 
            FROM 
                ocupaciones_propiedades op
            JOIN 
                usuarios u ON op.id_usuario = u.id
            WHERE 
                op.id_propiedad = ?";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([ $id_propiedad ]);
        $ocupacion = $stmt->fetchAll(PDO::FETCH_ASSOC);

        if ($ocupacion) {
            $response['success'] = true;
            $response['ocupacion'] = $ocupacion;
        } else {
            $response['success'] = true;
            $response['ocupacion'] = [];
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al verificar ocupación: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
