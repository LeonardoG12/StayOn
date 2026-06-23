<?php
include '../db.php';

$periodo = $_GET['periodo'] ?? 'dia';

switch ($periodo) {
    case 'semana':
        $interval = '7 DAY';
        $groupFormat = '%Y-%m-%d';
        $limit = 7;
        break;
    case 'mes':
        $interval = '30 DAY';
        $groupFormat = '%Y-%m-%d';
        $limit = 30;
        break;
    case 'ano':
        $interval = '1 YEAR';
        $groupFormat = '%Y-%m';
        $limit = 12;
        break;
    case 'dia':
    default:
        $interval = '1 DAY';
        $groupFormat = '%Y-%m-%d %H';
        $limit = 24;
        break;
}

function getData($conn, $table, $field, $groupFormat, $interval) {
    $query = $conn->query("
        SELECT DATE_FORMAT($field, '$groupFormat') AS periodo, COUNT(*) AS total
        FROM $table
        WHERE $field >= NOW() - INTERVAL $interval
        GROUP BY periodo
        ORDER BY periodo ASC
    ");
    $data = [];
    while ($row = $query->fetch_assoc()) {
        $data[$row['periodo']] = $row['total'];
    }
    return $data;
}

$usuarios = getData($conn, 'usuarios', 'fecha_registro', $groupFormat, $interval);
$propiedades = getData($conn, 'propiedades', 'fecha_creacion', $groupFormat, $interval);
$mensajes = getData($conn, 'mensajes_chat', 'fecha_envio', $groupFormat, $interval);

// Ejes
$labels = array_unique(array_merge(array_keys($usuarios), array_keys($propiedades), array_keys($mensajes)));
sort($labels);

// Preparar arrays alineados
function fillData($labels, $data) {
    $result = [];
    foreach ($labels as $label) {
        $result[] = $data[$label] ?? 0;
    }
    return $result;
}

echo json_encode([
    'labels' => $labels,
    'usuarios' => fillData($labels, $usuarios),
    'propiedades' => fillData($labels, $propiedades),
    'mensajes' => fillData($labels, $mensajes),
]);
?>
