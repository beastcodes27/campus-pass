<?php
// GET, needs "Authorization: Bearer <token>"
// 200 {"tickets": [{"code": "...", "event_title": "...", "venue": "...", "starts_at": "...", "holder_name": "..."}]}
require_once __DIR__ . '/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') json_out(405, ['error' => 'Method not allowed']);

try {
    $db = get_db();
    $user = require_user($db);
    $userId = (int) $user['id'];

    $stmt = $db->prepare(
        'SELECT t.code, e.title AS event_title, e.venue, e.starts_at, u.name AS holder_name
         FROM tickets t JOIN events e ON e.id = t.event_id JOIN users u ON u.id = t.user_id
         WHERE t.user_id = ?
         ORDER BY e.starts_at'
    );
    $stmt->bind_param('i', $userId);
    $stmt->execute();
    json_out(200, ['tickets' => $stmt->get_result()->fetch_all(MYSQLI_ASSOC)]);
} catch (mysqli_sql_exception $e) {
    json_out(500, ['error' => 'Server error']);
}
