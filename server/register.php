<?php
// POST name, email, password, role (form-encoded)
// 201 {"token": "...", "role": "student|organiser"}   (the new user is logged in)
// 400 {"error": "..."}  invalid input
// 409 {"error": "..."}  email already registered
//
// Needs a `name` column on users:
//   ALTER TABLE users ADD COLUMN name VARCHAR(100) NOT NULL DEFAULT '' AFTER id;

header('Content-Type: application/json');

function fail(int $status, string $message): void {
    http_response_code($status);
    echo json_encode(['error' => $message]);
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    fail(405, 'Method not allowed');
}

$name = trim($_POST['name'] ?? '');
$email = trim($_POST['email'] ?? '');
$password = $_POST['password'] ?? '';
$role = $_POST['role'] ?? '';

if ($name === '' || mb_strlen($name) > 100) fail(400, 'Enter your name');
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) fail(400, 'Enter a valid email');
if (strlen($password) < 8) fail(400, 'Password must be at least 8 characters');
if (!in_array($role, ['student', 'organiser'], true)) fail(400, 'Invalid role');

mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
try {
    $db = new mysqli('localhost', 'root', '', 'campuspass');
    $db->set_charset('utf8mb4');

    $hash = password_hash($password, PASSWORD_DEFAULT);
    $stmt = $db->prepare('INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)');
    $stmt->bind_param('ssss', $name, $email, $hash, $role);
    try {
        $stmt->execute();
    } catch (mysqli_sql_exception $e) {
        if ($e->getCode() === 1062) fail(409, 'Email already registered'); // duplicate UNIQUE email
        throw $e;
    }
    $userId = $db->insert_id;

    $token = bin2hex(random_bytes(32));
    $stmt = $db->prepare('INSERT INTO auth_tokens (token, user_id) VALUES (?, ?)');
    $stmt->bind_param('si', $token, $userId);
    $stmt->execute();

    http_response_code(201);
    echo json_encode(['token' => $token, 'role' => $role]);
} catch (mysqli_sql_exception $e) {
    fail(500, 'Server error');
}
