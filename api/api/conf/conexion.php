<?php
class Conexion extends PDO
{
    private $host = 'localhost';
    private $db_name = 'stayondb';
    private $username = 'root';
    private $password = '';

    public function __construct()
    {
        $dsn = 'mysql:host=' . $this->host . ';dbname=' . $this->db_name . ';charset=utf8';
        parent::__construct($dsn, $this->username, $this->password);
        $this->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    }
}
?>
