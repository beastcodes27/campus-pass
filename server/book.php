<?php
// POST event_id (form-encoded), needs "Authorization: Bearer <token>"
// 201 {"ticket": {...}}  new ticket
// 200 {"ticket": {...}}  you already had a ticket for this event (same one returned)
// 409 sold out · 404 no such event · 401 not logged in
//
// Tables:
//   ALTER TABLE events ADD COLUMN capacity INT NOT NULL DEFAULT 100;
//   CREATE TABLE tickets (
//     code CHAR(16) PRIMARY KEY,
//     event_id INT NOT NULL,
//     user_id INT NOT NULL,
//     created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
//     UNIQUE KEY one_per_user (event_id, user_id)
//   );
require_once __DIR__ . '/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') json_out(405, ['error' => 'Method not allowed']);

$eventId = filter_input(INPUT_POST, 'event_id', FILTER_VALIDATE_INT, ['options' => ['min_range' => 1]]);
if (!$eventId) json_out(400, ['error' => 'Invalid event id']);

function ticket_json(mysqli $db, string $code): array {
    $stmt = $db->prepare(
        'SELECT t.code, e.title AS event_title, e.venue, e.starts_at, u.name AS holder_name
         FROM tickets t JOIN events e ON e.id = t.event_id JOIN users u ON u.id = t.user_id
         WHERE t.code = ?'
    );
    $stmt->bind_param('s', $code);
    $stmt->execute();
    return $stmt->get_result()->fetch_assoc();
}

try {
    $db = get_db();
    $user = require_user($db);
    $userId = (int) $user['id'];

    $db->begin_transaction();

    // Lock the event row so two people can't both take the last seat.
    $stmt = $db->prepare('SELECT capacity FROM events WHERE id = ? FOR UPDATE');
    $stmt->bind_param('i', $eventId);
    $stmt->execute();
    $event = $stmt->get_result()->fetch_assoc();
    if (!$event) { $db->rollback(); json_out(404, ['error' => 'Event not found']); }

    // Already booked? Return the same ticket instead of a second one.
    $stmt = $db->prepare('SELECT code FROM tickets WHERE event_id = ? AND user_id = ?');
    $stmt->bind_param('ii', $eventId, $userId);
    $stmt->execute();
    $existing = $stmt->get_result()->fetch_assoc();
    if ($existing) {
        $db->commit();
        json_out(200, ['ticket' => ticket_json($db, $existing['code'])]);
    }

    $stmt = $db->prepare('SELECT COUNT(*) AS taken FROM tickets WHERE event_id = ?');
    $stmt->bind_param('i', $eventId);
    $stmt->execute();
    $taken = (int) $stmt->get_result()->fetch_assoc()['taken'];
    if ($taken >= (int) $event['capacity']) { $db->rollback(); json_out(409, ['error' => 'Sold out']); }

    $code = strtoupper(bin2hex(random_bytes(8)));
    $stmt = $db->prepare('INSERT INTO tickets (code, event_id, user_id) VALUES (?, ?, ?)');
    $stmt->bind_param('sii', $code, $eventId, $userId);
    $stmt->execute();
    $db->commit();

    json_out(201, ['ticket' => ticket_json($db, $code)]);
} catch (mysqli_sql_exception $e) {
    json_out(500, ['error' => 'Server error']);
}
