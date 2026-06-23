<?php
header('Content-Type: application/json');
include_once '../../conf/conexion.php';
$conn = new conexion();

$response = [];

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    $id_usuario = $_POST['id_usuario'];
    $tipo_propiedad = $_POST['tipo_propiedad'];
    $tipo_operacion = $_POST['tipo_operacion'];
    $estado = $_POST['estado'];
    $municipio = $_POST['municipio'];
    $colonia_calle = $_POST['colonia_calle'];
    $ubicacion = $_POST['ubicacion'];
    $precio = $_POST['precio'];
    $caracteristicas = $_POST['caracteristicas'];

    $sql = "INSERT INTO propiedades (id_usuario, tipo_propiedad, tipo_operacion, estado, municipio,colonia_calle, ubicacion, precio, caracteristicas)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?,?)";

    try {
        $stmt = $conn->prepare($sql);
        $stmt->execute([$id_usuario, $tipo_propiedad, $tipo_operacion, $estado, $municipio,$colonia_calle, $ubicacion, $precio, $caracteristicas]);

        $response['success'] = true;
        $response['message'] = "Propiedad insertada correctamente";
        $response['id_propiedad'] = $conn->lastInsertId(); 

    } catch (PDOException $e) {
        $response['success'] = false;
        $response['message'] = "Error al insertar propiedad: " . $e->getMessage();
    }

} else {
    $response['success'] = false;
    $response['message'] = "Método no permitido";
}

echo json_encode($response);
?>
