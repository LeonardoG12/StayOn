<?php
include 'db.php';
$periodo = $_GET['periodo'] ?? 'dia';

function agruparPor($formato, $conn) {
    $res = [
        'usuarios' => [],
        'propiedades' => [],
        'mensajes' => [],
        'labels' => []
    ];

    $f = match($formato) {
        'dia' => '%Y-%m-%d',
        'semana' => '%Y-%u',
        'mes' => '%Y-%m',
        'ano' => '%Y',
        default => '%Y-%m-%d',
    };

    $usuarios = $conn->query("SELECT DATE_FORMAT(fecha_registro, '$f') as p, COUNT(*) as t 
                               FROM usuarios GROUP BY p ORDER BY p");
    while ($r = $usuarios->fetch_assoc()) {
        $res['labels'][] = $r['p'];
        $res['usuarios'][] = $r['t'];
    }

    $propiedades = $conn->query("SELECT DATE_FORMAT(fecha_creacion, '$f') as p, COUNT(*) as t 
                                  FROM propiedades GROUP BY p ORDER BY p");
    while ($r = $propiedades->fetch_assoc()) {
        $res['propiedades'][] = $r['t'];
    }

    $mensajes = $conn->query("SELECT DATE_FORMAT(fecha_envio, '$f') as p, COUNT(*) as t 
                               FROM mensajes_chat GROUP BY p ORDER BY p");
    while ($r = $mensajes->fetch_assoc()) {
        $res['mensajes'][] = $r['t'];
    }

    return $res;
}

header('Content-Type: application/json');
echo json_encode(agruparPor($periodo, $conn));
