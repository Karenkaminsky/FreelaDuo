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
    $stmt = $pdo->prepare("UPDATE usuarios SET nome = ?, telefone = ?, cidade = ?, estado = ? WHERE id_usuario = ?");
    $stmt->execute([
        $data['nome'], 
        $data['telefone'] ?? null, 
        $data['cidade'] ?? null, 
        $data['estado'] ?? null, 
        $data['id_usuario']
    ]);
    echo json_encode(["status" => "success", "message" => "Perfil atualizado com sucesso!"]);
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(["status" => "error", "message" => "Erro ao atualizar.", "debug" => $e->getMessage()]);
}
?>
