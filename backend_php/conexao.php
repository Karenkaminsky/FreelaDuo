<?php
$host = 'localhost';
$port = '3306';
$user = 'root';
$pass = '';
$dbname = 'BD_Freela';

try {
    $pdo = new PDO("mysql:host=$host;port=$port;dbname=$dbname;charset=utf8", $user, $pass);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);

} catch (PDOException $e) {
    echo json_encode(["status" => "error", "message" => "Erro na conexao com o banco de dados: " . $e->getMessage()]);
    exit;
    
}
?>