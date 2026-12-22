<?php
// GET, needs "Authorization: Bearer <token>"
// 200 {"events": [{"id": 1, "title": "...", "starts_at": "2026-01-09 09:00:00", "venue": "..."}]}
// 401 missing or unknown token
//
// Table:
//   CREATE TABLE events (
//     id INT PRIMARY KEY AUTO_INCREMENT,
//     title VARCHAR(150) NOT NULL,
//     starts_at DATETIME NOT NULL,
//     venue VARCHAR(100) NOT NULL
//   );
require_once __DIR__ . '/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') json_out(405, ['error' => 'Method not allowed']);

try {
    $db = get_db();
    require_user($db);

    $rows = $db->query(
        'SELECT id, title, starts_at, venue FROM events WHERE starts_at >= NOW() ORDER BY starts_at'
    )->fetch_all(MYSQLI_ASSOC);

    foreach ($rows as &$row) $row['id'] = (int) $row['id'];
    json_out(200, ['events' => $rows]);
} catch (mysqli_sql_exception $e) {
    json_out(500, ['error' => 'Server error']);
}
