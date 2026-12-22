<?php
// Shared MySQL connection. Change the credentials to match your server.
function get_db(): mysqli {
    mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
    $db = new mysqli('localhost', 'root', '', 'campuspass');
    $db->set_charset('utf8mb4');
    return $db;
}

function json_out(int $status, array $body): void {
    http_response_code($status);
    header('Content-Type: application/json');
    echo json_encode($body);
    exit;
}
