<?php
// cadastro.php
error_reporting(0);
ini_set('display_errors', 0);

header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Methods: POST");

require_once 'conexao.php';

$rawInput = file_get_contents('php://input');
$data = json_decode($rawInput, true);

if (!$data) {
    $data = $_POST;
}

$nome         = isset($data['nome'])         ? trim($data['nome'])         : '';
$email        = isset($data['email'])        ? trim($data['email'])        : '';
$senha        = isset($data['senha'])        ? trim($data['senha'])        : '';
$documento    = isset($data['documento'])    ? trim($data['documento'])    : '';
$telefone     = isset($data['telefone'])     ? trim($data['telefone'])     : null;
$cidade       = isset($data['cidade'])       ? trim($data['cidade'])       : null;
$estado       = isset($data['estado'])       ? trim($data['estado'])       : null;
$tipo_conta   = isset($data['tipo_conta'])   ? trim($data['tipo_conta'])   : 'Freelancer';

// Normaliza o tipo_conta para o enum do banco
$mapa_tipos = [
    'freelancer' => 'Freelancer',
    'empresa'    => 'Empresa',
    'admin'      => 'Admin',
    'Freelancer' => 'Freelancer',
    'Empresa'    => 'Empresa',
    'Admin'      => 'Admin',
];
if (!isset($mapa_tipos[$tipo_conta])) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "Tipo de conta inválido."]);
    exit();
}
$tipo_conta = $mapa_tipos[$tipo_conta];

// Validação dos campos obrigatórios
if (empty($nome) || empty($email) || empty($senha)) {
    http_response_code(400);
    echo json_encode([
        "status"  => "error",
        "message" => "Nome, email e senha são obrigatórios."
    ]);
    exit();
}

// Se for Freelancer, exige documento (CPF). Se for Empresa, também é bom ter o CNPJ.
if (empty($documento)) {
    http_response_code(400);
    echo json_encode([
        "status"  => "error",
        "message" => "O documento (CPF/CNPJ) é obrigatório."
    ]);
    exit();
}

try {
    // Verifica e-mail duplicado
    $stmtCheck = $pdo->prepare("SELECT id_usuario FROM usuarios WHERE email = ? LIMIT 1");
    $stmtCheck->execute([$email]);
    if ($stmtCheck->fetch()) {
        http_response_code(409);
        echo json_encode(["status" => "error", "message" => "E-mail já cadastrado!"]);
        exit();
    }

    // Verifica documento duplicado
    $stmtDoc = $pdo->prepare("SELECT id_usuario FROM usuarios WHERE documento = ? LIMIT 1");
    $stmtDoc->execute([$documento]);
    if ($stmtDoc->fetch()) {
        http_response_code(409);
        echo json_encode(["status" => "error", "message" => "Documento já cadastrado!"]);
        exit();
    }

    // Gera hash da senha (essencial para o login funcionar)
    $senhaHash = password_hash($senha, PASSWORD_DEFAULT);

    $stmt = $pdo->prepare(
        "INSERT INTO usuarios (nome, email, senha, documento, telefone, cidade, estado, tipo_conta)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
    );
    $stmt->execute([$nome, $email, $senhaHash, $documento, $telefone, $cidade, $estado, $tipo_conta]);

    http_response_code(201);
    echo json_encode([
        "status"  => "success",
        "message" => "Usuário cadastrado com sucesso!"
    ]);

} catch (Exception $e) {
    http_response_code(500);
    echo json_encode([
        "status"  => "error",
        "message" => "Erro ao realizar cadastro.",
        "debug"   => $e->getMessage() // ⚠️ Isso ajuda a ver o erro real no app
    ]);
}
?>
