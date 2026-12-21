<?php
// POST email, password (form-encoded)
// 200 {"token": "...", "role": "student|organiser"}
// 401 {"error": "Invalid email or password"}
//
// Expected tables:
//   users(id INT PK AUTO_INCREMENT, email VARCHAR(255) UNIQUE, password_hash VARCHAR(255),
//         role ENUM('student','organiser'))
//   auth_tokens(token CHAR(64) PK, user_id INT, created_at DATETIME DEFAULT CURRENT_TIMESTAMP)
// Store passwords with password_hash($plain, PASSWORD_DEFAULT) when registering.

header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['error' => 'Method not allowed']);
    exit;
}

$email = trim($_POST['email'] ?? '');
$password = $_POST['password'] ?? '';

if ($email === '' || $password === '') {
    http_response_code(400);
    echo json_encode(['error' => 'Email and password are required']);
    exit;
}

mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
try {
    $db = new mysqli('localhost', 'root', '', 'campuspass');
    $db->set_charset('utf8mb4');

    $stmt = $db->prepare('SELECT id, password_hash, role FROM users WHERE email = ?');
    $stmt->bind_param('s', $email);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();

    if (!$user || !password_verify($password, $user['password_hash'])) {
        http_response_code(401);
        echo json_encode(['error' => 'Invalid email or password']);
        exit;
    }

    $token = bin2hex(random_bytes(32));
    $stmt = $db->prepare('INSERT INTO auth_tokens (token, user_id) VALUES (?, ?)');
    $stmt->bind_param('si', $token, $user['id']);
    $stmt->execute();

    echo json_encode(['token' => $token, 'role' => $user['role']]);
} catch (mysqli_sql_exception $e) {
    http_response_code(500);
    echo json_encode(['error' => 'Server error']);
}
