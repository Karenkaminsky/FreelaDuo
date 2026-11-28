<?php
header("Content-Type: application/json; charset=UTF-8");
require_once 'conexao.php';

// Pega o corpo da requisição enviada pelo Retrofit (JSON)
$data = json_decode(file_get_contents("php://input"));

if (!empty($data->email) && !empty($data->senha)) {
    $email = $data->email;
    $senha = $data->senha;

    try {
        // Busca o usuário pelo e-mail
        $stmt = $pdo->prepare("SELECT * FROM usuarios WHERE email = :email");
        $stmt->bindParam(":email", $email);
        $stmt->execute();
        
        $usuario = $stmt->fetch(PDO::FETCH_ASSOC);

        if ($usuario && password_verify($senha, $usuario['senha'])) {
           
        // Login bem-sucedido
            echo json_encode([
                "status" => "sucesso",
                "message" => "Login realizado com sucesso!",
                "id_usuario" => $usuario['id_usuario'],
                "nome" => $usuario['nome'],
                "email" => $usuario['email'],
                "tipo_conta" => $usuario['tipo_conta']
            ]);
        } else {

            //Campo que identifica se o E-mail ou a senha estão inválidos
            echo json_encode([
                "status" => "error",
                "message" => "E-mail ou senha incorretos."
            ]);
        }
    } catch (PDOException $e) {
        echo json_encode([
            "status" => "error",
            "message" => "Erro no servidor: " . $e->getMessage()
        ]);
    }
} else {
    echo json_encode([
        "status" => "error",
        "message" => "Preencha todos os campos."
    ]);
}
?>