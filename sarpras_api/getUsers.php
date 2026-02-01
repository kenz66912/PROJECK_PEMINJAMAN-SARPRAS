<?php
// Selalu set header di awal
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include "config.php"; // Hubungkan ke database

// Query untuk mengambil semua data users sesuai struktur database
$query = "SELECT id, username, nama_lengkap, no_telp, jenis_kelamin, role, status, foto FROM users ORDER BY id DESC";

$result = $konek->query($query);

if ($result) {
    $data = array();

    while ($row = $result->fetch_assoc()) {
        $data[] = array(
            "id" => (int)$row['id'],
            "username" => $row['username'],
            "nama_lengkap" => $row['nama_lengkap'],
            "no_telp" => $row['no_telp'],
            "jenis_kelamin" => $row['jenis_kelamin'],
            "role" => $row['role'],
            "status" => $row['status'],
            "foto" => $row['foto']
        );
    }

    // Respons sukses
    echo json_encode(array(
        "success" => true,
        "message" => "Data users berhasil diambil",
        "data" => $data
    ));

} else {
    // Respons gagal
    http_response_code(500);
    echo json_encode(array(
        "success" => false,
        "message" => "Gagal mengambil data users: " . $konek->error,
        "data" => array()
    ));
}

$konek->close();
?>
