
<?php
$host = "db5017795055.hosting-data.io";
$user = "dbu4893812";
$pass = "pandaeyes12";
$db = "dbs14200548";

$conn = new mysqli($host, $user, $pass, $db);
if ($conn->connect_error) {
    die("Conexión fallida: " . $conn->connect_error);
}
?>
