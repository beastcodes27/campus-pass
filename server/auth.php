<?php
// require_user($db) returns ['id' => ..., 'role' => ...] for a valid
// "Authorization: Bearer <token>" header, or answers 401 and stops.
require_once __DIR__ . '/db.php';

function bearer_token(): ?string {
    $header = $_SERVER['HTTP_AUTHORIZATION']
        ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION']
        ?? (function_exists('getallheaders') ? (getallheaders()['Authorization'] ?? null) : null);
    if ($header && preg_match('/^Bearer\s+([a-f0-9]{64})$/i', trim($header), $m)) {
        return strtolower($m[1]);
    }
    return null;
}

function require_user(mysqli $db): array {
    $token = bearer_token();
    if ($token === null) json_out(401, ['error' => 'Not logged in']);

    $stmt = $db->prepare(
        'SELECT u.id, u.role FROM auth_tokens t JOIN users u ON u.id = t.user_id WHERE t.token = ?'
    );
    $stmt->bind_param('s', $token);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();
    if (!$user) json_out(401, ['error' => 'Session expired']);
    return $user;
}
