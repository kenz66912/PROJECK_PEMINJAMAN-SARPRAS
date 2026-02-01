<?php
header('Content-Type: application/json');
header("Access-Control-Allow-Origin: *");
include "config.php";

$data = json_decode(file_get_contents("php://input"), true);

$username       = $data['username'] ?? '';
$password       = $data['password'] ?? '';
$role           = $data['role'] ?? 'user';
$nama           = $data['nama_lengkap'] ?? '';
$no_telp        = $data['no_telp'] ?? null;
$jenis_kelamin  = $data['jenis_kelamin'] ?? null; // male / female
$status         = $data['status'] ?? 'tidak_aktif';
$foto           = $data['foto'] ?? 'default.png';

if (empty($username) || empty($password) || empty($nama)) {
    echo json_encode([
        "success" => false,
        "message" => "Username, password, dan nama lengkap wajib diisi!"
    ]);
    exit;
}

$passwordHash = password_hash($password, PASSWORD_DEFAULT);

$query = "INSERT INTO users 
(username, password, role, nama_lengkap, no_telp, jenis_kelamin, status, foto)
VALUES
('$username', '$passwordHash', '$role', '$nama', '$no_telp', '$jenis_kelamin', '$status', '$foto')";

if (mysqli_query($konek, $query)) {
    echo json_encode([
        "success" => true,
        "message" => "User berhasil ditambahkan"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal menambahkan user",
        "error" => mysqli_error($konek)
    ]);
}
?>
