<?php
// GET ?id=…, needs "Authorization: Bearer <token>"
// 200 {"event": {"id": 1, "title": "...", "starts_at": "2027-01-08 09:00:00", "venue": "...", "description": "..."}}
// 404 no event with that id
// 401 missing or unknown token
//
// Needs a description column on events:
//   ALTER TABLE events ADD COLUMN description TEXT NULL;
require_once __DIR__ . '/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') json_out(405, ['error' => 'Method not allowed']);

$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT, ['options' => ['min_range' => 1]]);
if (!$id) json_out(400, ['error' => 'Invalid event id']);

try {
    $db = get_db();
    require_user($db);

    $stmt = $db->prepare('SELECT id, title, starts_at, venue, description FROM events WHERE id = ?');
    $stmt->bind_param('i', $id);
    $stmt->execute();
    $event = $stmt->get_result()->fetch_assoc();
    if (!$event) json_out(404, ['error' => 'Event not found']);

    $event['id'] = (int) $event['id'];
    json_out(200, ['event' => $event]);
} catch (mysqli_sql_exception $e) {
    json_out(500, ['error' => 'Server error']);
}
