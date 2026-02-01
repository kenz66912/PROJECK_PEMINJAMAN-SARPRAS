<?php
// Selalu set header di awal
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include "config.php"; // Hubungkan ke database

// Siapkan respons default
$response = [
    "success" => false,
    "message" => "Terjadi kesalahan yang tidak diketahui."
];

// Terima input JSON dari body request
$input = json_decode(file_get_contents("php://input"), true);

// Validasi input awal
if (!$input) {
    http_response_code(400); // Bad Request
    $response["message"] = "Input tidak valid atau bukan format JSON.";
    echo json_encode($response);
    exit;
}

// Ambil ID ruangan dari input
$id_ruangan = isset($input['id_ruangan']) ? (int)$input['id_ruangan'] : null;

// Validasi ID ruangan
if (empty($id_ruangan)) {
    http_response_code(400); // Bad Request
    $response["message"] = "ID ruangan wajib diisi.";
    echo json_encode($response);
    exit;
}

// --- Logika untuk menghapus dari Database ---
// Gunakan prepared statement untuk keamanan
$stmt = $konek->prepare("DELETE FROM ruangan WHERE id_ruangan = ?");
$stmt->bind_param("i", $id_ruangan);

if ($stmt->execute()) {
    if ($stmt->affected_rows > 0) {
        http_response_code(200); // OK
        $response["success"] = true;
        $response["message"] = "Ruangan berhasil dihapus!";
    } else {
        http_response_code(404); // Not Found
        $response["message"] = "Ruangan dengan ID $id_ruangan tidak ditemukan.";
    }
} else {
    http_response_code(500); // Internal Server Error
    $response["message"] = "Gagal menghapus ruangan.";
    $response["debug"] = $stmt->error;
}

$stmt->close();
$konek->close();

// Kirim respons JSON final
echo json_encode($response);

?>