<?php
// GET, needs "Authorization: Bearer <token>" of an organiser
// 200 {"events": [{"id": 1, "title": "...", "starts_at": "2027-01-15 09:00:00", "venue": "...", "issued": 240, "scanned": 96}]}
// 401 not logged in · 403 logged in but not an organiser
//
// Columns this needs:
//   ALTER TABLE events  ADD COLUMN organiser_id INT NULL;      -- who runs the event
//   ALTER TABLE tickets ADD COLUMN scanned_at DATETIME NULL;   -- set when checked in at the gate
require_once __DIR__ . '/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') json_out(405, ['error' => 'Method not allowed']);

try {
    $db = get_db();
    $user = require_user($db);
    if ($user['role'] !== 'organiser') json_out(403, ['error' => 'Organisers only']);
    $organiserId = (int) $user['id'];

    // Today's and future events, each with how many tickets were issued and scanned.
    $stmt = $db->prepare(
        'SELECT e.id, e.title, e.starts_at, e.venue,
                COUNT(t.code) AS issued,
                COUNT(t.scanned_at) AS scanned
         FROM events e
         LEFT JOIN tickets t ON t.event_id = e.id
         WHERE e.organiser_id = ? AND e.starts_at >= CURDATE()
         GROUP BY e.id
         ORDER BY e.starts_at'
    );
    $stmt->bind_param('i', $organiserId);
    $stmt->execute();
    $rows = $stmt->get_result()->fetch_all(MYSQLI_ASSOC);

    foreach ($rows as &$row) {
        $row['id'] = (int) $row['id'];
        $row['issued'] = (int) $row['issued'];
        $row['scanned'] = (int) $row['scanned'];
    }
    json_out(200, ['events' => $rows]);
} catch (mysqli_sql_exception $e) {
    json_out(500, ['error' => 'Server error']);
}
