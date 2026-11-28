<?php
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE");

require_once 'conexao.php';

$method = $_SERVER['REQUEST_METHOD'];
$data = json_decode(file_get_contents("php://input"), true);

switch ($method) {
    case 'GET':
        // READ: Listar todos os projetos
        try {
            $stmt = $pdo->query("SELECT p.*, u.nome AS empresa_nome FROM projetos p 
                                 JOIN usuarios u ON p.id_usuario = u.id_usuario 
                                 ORDER BY p.data_publicacao DESC");
            $projetos = $stmt->fetchAll(PDO::FETCH_ASSOC);
            echo json_encode($projetos);
        } catch (Exception $e) {
            http_response_code(500);
            echo json_encode(["error" => "Erro ao listar projetos."]);
        }
        break;

    case 'POST':
        // CREATE: Criar novo projeto
        $id_usuario = $data['id_usuario'] ?? 1; // Idealmente vir do token do usuário logado
        $titulo = $data['titulo'] ?? '';
        $descricao = $data['descricao'] ?? '';
        $categoria = $data['categoria'] ?? '';
        $orcamento = $data['orcamento'] ?? 0;
        $data_inicio = $data['data_inicio'] ?? date('Y-m-d');
        $data_termino = $data['data_termino'] ?? date('Y-m-d', strtotime('+30 days'));

        try {
            $stmt = $pdo->prepare("INSERT INTO projetos (id_usuario, titulo, descricao, categoria, orcamento, data_inicio, data_termino) VALUES (?, ?, ?, ?, ?, ?, ?)");
            $stmt->execute([$id_usuario, $titulo, $descricao, $categoria, $orcamento, $data_inicio, $data_termino]);
            http_response_code(201);
            echo json_encode(["status" => "success", "message" => "Projeto criado!", "id" => $pdo->lastInsertId()]);
        } catch (Exception $e) {
            http_response_code(500);
            echo json_encode(["error" => "Erro ao criar projeto.", "debug" => $e->getMessage()]);
        }
        break;

    case 'PUT':
        // UPDATE: Atualizar um projeto existente
        $id_projeto = $data['id_projeto'] ?? 0;
        $titulo = $data['titulo'] ?? '';
        $status = $data['status'] ?? 'Aberto'; // Aberto, Em andamento, Concluido, Cancelado

        try {
            $stmt = $pdo->prepare("UPDATE projetos SET titulo = ?, status = ? WHERE id_projeto = ?");
            $stmt->execute([$titulo, $status, $id_projeto]);
            echo json_encode(["status" => "success", "message" => "Projeto atualizado!"]);
        } catch (Exception $e) {
            http_response_code(500);
            echo json_encode(["error" => "Erro ao atualizar projeto."]);
        }
        break;

    case 'DELETE':
        // DELETE: Excluir um projeto
        $id_projeto = $data['id_projeto'] ?? $_GET['id'] ?? 0;

        try {
            $stmt = $pdo->prepare("DELETE FROM projetos WHERE id_projeto = ?");
            $stmt->execute([$id_projeto]);
            echo json_encode(["status" => "success", "message" => "Projeto excluído!"]);
        } catch (Exception $e) {
            http_response_code(500);
            echo json_encode(["error" => "Erro ao excluir projeto."]);
        }
        break;
}
?>
