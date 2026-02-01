<?php
// Selalu set header di awal
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include "config.php"; // Hubungkan ke database

// Query untuk mengambil semua data ruangan sesuai struktur database terbaru
$query = "SELECT id_ruangan, nama_ruangan, lokasi, kapasitas, deskripsi, fasilitas, status, foto FROM ruangan ORDER BY id_ruangan DESC";

$result = $konek->query($query);

if ($result) {
    $data = array();

    while ($row = $result->fetch_assoc()) {
        $data[] = array(
            "id_ruangan" => $row['id_ruangan'],
            "nama_ruangan" => $row['nama_ruangan'],
            "lokasi" => $row['lokasi'],
            "kapasitas" => $row['kapasitas'],
            "deskripsi" => $row['deskripsi'],
            "fasilitas" => $row['fasilitas'],
            "status" => $row['status'],
            "foto" => $row['foto']
        );
    }

    // Respons sukses
    echo json_encode(array(
        "success" => true,
        "message" => "Data ruangan berhasil diambil",
        "data" => $data
    ));

} else {
    // Respons gagal
    http_response_code(500);
    echo json_encode(array(
        "success" => false,
        "message" => "Gagal mengambil data ruangan: " . $konek->error,
        "data" => array()
    ));
}

$konek->close();
?>