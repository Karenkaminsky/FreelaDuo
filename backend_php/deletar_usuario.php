<?php
header("Content-Type: application/json; charset=UTF-8");
require_once 'conexao.php';

$data = json_decode(file_get_contents("php://input"), true);

if (empty($data['id_usuario'])) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "ID do usuário não informado."]);
    exit;
}

try {
    $stmt = $pdo->prepare("DELETE FROM usuarios WHERE id_usuario = ?");
    $stmt->execute([$data['id_usuario']]);
    
    if ($stmt->rowCount() > 0) {
        echo json_encode(["status" => "success", "message" => "Usuário deletado com sucesso."]);
    } else {
        http_response_code(404);
        echo json_encode(["status" => "error", "message" => "Usuário não encontrado."]);
    }
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["status" => "error", "message" => "Erro ao deletar usuário."]);
}
?>
