<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_remitente = $_POST['id_remitente'];

    $sql = "
        SELECT 
            u.id AS usuario_id,
            u.nombre,
            u.foto_perfil,
            mc.mensaje,
            mc.fecha_envio
        FROM (
            SELECT 
                CASE 
                    WHEN emisor_id = :mi_id THEN receptor_id 
                    ELSE emisor_id 
                END AS otro_usuario_id,
                MAX(fecha_envio) AS ultima_fecha
            FROM mensajes_chat
            WHERE emisor_id = :mi_id OR receptor_id = :mi_id
            GROUP BY otro_usuario_id
        ) ultimos
        JOIN mensajes_chat mc ON (
            (mc.emisor_id = :mi_id AND mc.receptor_id = ultimos.otro_usuario_id OR
             mc.emisor_id = ultimos.otro_usuario_id AND mc.receptor_id = :mi_id)
            AND mc.fecha_envio = ultimos.ultima_fecha
        )
        JOIN usuarios u ON u.id = ultimos.otro_usuario_id
    ";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([
            ':mi_id' => $id_remitente
        ]);
        $conversaciones = $stmt->fetchAll(PDO::FETCH_ASSOC);

        if ($conversaciones) {
            $response['success'] = true;
            $response['conversaciones'] = $conversaciones;
        } else {
            $response['success'] = true;
            $response['conversaciones'] = [];
        }

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
