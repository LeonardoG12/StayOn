<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_reportante = $_POST['id_reportante'];
    $id_reportado = $_POST['id_reportado'];
    $motivo = $_POST['motivo'];

    $sql = "INSERT INTO reportes_usuario (id_reportante, id_reportado, motivo)
            VALUES (?, ?, ?)";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id_reportante, $id_reportado, $motivo]);

        $response['success'] = true;
        $response['message'] = "Reporte enviado correctamente";

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al enviar el reporte: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
