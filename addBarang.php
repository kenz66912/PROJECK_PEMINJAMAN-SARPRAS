<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

// Disable error reporting to prevent malformed JSON responses
// error_reporting(E_ALL);
// ini_set('display_errors', 1);

include "config.php";

$input = json_decode(file_get_contents("php://input"), true);
if (!$input) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Body harus JSON"]);
    exit;
}

$nama_barang = $input['nama_barang'] ?? null;
$stok = isset($input['stok']) ? (int)$input['stok'] : 0;
$kondisi = $input['kondisi'] ?? 'baik';
$foto_input = $input['foto'] ?? 'default_barang.jpg';

$foto_filename = 'default_barang.jpg';
if (strpos($foto_input, 'data:image') === 0) {
    // Handle base64 image data
    $foto_filename = uniqid('barang_', true) . '.jpg';
    $foto_path = __DIR__ . '/uploads/' . $foto_filename;

    // Extract base64 data from data URL
    $base64_data = explode(',', $foto_input)[1];
    $image_data = base64_decode($base64_data);

    // Ensure uploads directory exists with proper permissions
    $uploads_dir = __DIR__ . '/uploads';
    if (!is_dir($uploads_dir)) {
        $mkdir_result = mkdir($uploads_dir, 0777, true);
        if (!$mkdir_result) {
            error_log("Failed to create uploads directory: $uploads_dir");
            $foto_filename = 'default_barang.jpg';
        }
    }

    // Check if directory is writable
    if (!is_writable($uploads_dir)) {
        error_log("Uploads directory is not writable: $uploads_dir");
        $foto_filename = 'default_barang.jpg';
    } else {
        $bytes_written = file_put_contents($foto_path, $image_data);
        if ($bytes_written === false) {
            error_log("Failed to write image file to: $foto_path");
            $foto_filename = 'default_barang.jpg';
        } else {
            error_log("Successfully saved image: $foto_path ($bytes_written bytes)");
        }
    }
} elseif ($foto_input !== 'default_barang.jpg') {
    // Handle uploaded file path
    $foto_filename = $foto_input;
}

if (!$nama_barang) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "nama_barang wajib"]);
    exit;
}

$stmt = $konek->prepare("INSERT INTO barang(nama_barang, stok, kondisi, foto) VALUES (?,?,?,?)");
$stmt->bind_param("siss", $nama_barang, $stok, $kondisi, $foto_filename);

if ($stmt->execute()) {
    // Check if file actually exists
    $file_exists = file_exists(__DIR__ . '/uploads/' . $foto_filename);
    $current_dir = getcwd();
    $full_path = realpath(__DIR__ . '/uploads/' . $foto_filename);

    echo json_encode([
        "success" => true,
        "message" => "Barang berhasil ditambahkan",
        "foto" => $foto_filename,
        "debug" => [
            "file_exists" => $file_exists,
            "current_dir" => $current_dir,
            "script_dir" => __DIR__,
            "full_path" => $full_path,
            "foto_input_length" => strlen($foto_input)
        ]
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Gagal menambahkan barang",
        "error" => $stmt->error
    ]);
}

$stmt->close();
?>