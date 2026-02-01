<?php

header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    exit(0);
}

$input = json_decode(file_get_contents('php://input'), true);
$text = $input['text'] ?? '';

if (empty($text)) {
    http_response_code(400);
    echo json_encode(['error' => 'No text provided']);
    exit;
}

$url = 'http://localhost:8080/TranslatorResource/api/TranslatorResource/translate';

$username = 'admin';
$password = 'secret123';

$ch = curl_init($url);

curl_setopt($ch, CURLOPT_HTTPAUTH, CURLAUTH_BASIC);
curl_setopt($ch, CURLOPT_USERPWD, "$username:$password");

curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_POSTFIELDS, $text);
curl_setopt($ch, CURLOPT_HTTPHEADER, ['Content-Type: text/plain']);

curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);

$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);

if (curl_errno($ch)) {
    http_response_code(500);
    echo json_encode([
        'success' => false,
        'error' => 'Connection error',
        'message' => curl_error($ch)
    ]);
    curl_close($ch);
    exit;
}

curl_close($ch);

switch ($httpCode) {
    case 200:
        echo $response;
        break;

    case 401:
        http_response_code(401);
        echo json_encode([
            'success' => false,
            'error' => 'Authentication failed',
            'message' => 'Invalid credentials for translation service'
        ]);
        break;

    case 429:
        http_response_code(429);
        echo json_encode([
            'success' => false,
            'error' => 'Rate limit exceeded',
            'message' => 'Translation service quota exceeded. Please try again later.'
        ]);
        break;

    default:
        http_response_code($httpCode);
        echo json_encode([
            'success' => false,
            'error' => 'Translation service error',
            'message' => 'HTTP ' . $httpCode,
            'response' => $response
        ]);
        break;
}
?>