<?php
header("Content-Type: application/json; charset=UTF-8");
require_once 'conexao.php';

$data = json_decode(file_get_contents("php://input"), true);

if (empty($data['id_usuario']) || empty($data['conteudo'])) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "Dados incompletos."]);
    exit;
}

try {
    $stmt = $pdo->prepare("INSERT INTO posts (id_usuario, conteudo) VALUES (?, ?)");
    $stmt->execute([$data['id_usuario'], $data['conteudo']]);

    http_response_code(201);
    echo json_encode(["status" => "success", "message" => "Publicado com sucesso!"]);
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["status" => "error", "message" => "Erro ao publicar.", "debug" => $e->getMessage()]);
}
?>
