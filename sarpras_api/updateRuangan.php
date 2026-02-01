<?php
// Selalu set header di awal
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include "config.php"; // Hubungkan ke database

// Siapkan respons default
$response = [
    "success" => false,
    "message" => "Terjadi kesalahan yang tidak diketahui.",
    "foto" => "default_ruangan.jpg",
    "debug" => null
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

// Ambil data dari input
$id_ruangan = isset($input['id_ruangan']) ? (int)$input['id_ruangan'] : null;
$nama_ruangan = $input['nama_ruangan'] ?? null;
$lokasi = $input['lokasi'] ?? null;
$kapasitas = isset($input['kapasitas']) ? (int)$input['kapasitas'] : null;
$deskripsi = $input['deskripsi'] ?? null;
$fasilitas = $input['fasilitas'] ?? null;
$status = $input['status'] ?? 'tersedia'; // Default: tersedia sesuai enum
$foto_input = $input['foto'] ?? null;

// Validasi data wajib
if (empty($id_ruangan) || empty($nama_ruangan)) {
    http_response_code(400); // Bad Request
    $response["message"] = "ID ruangan dan nama ruangan tidak boleh kosong.";
    echo json_encode($response);
    exit;
}

$foto_filename = null; // Set null sebagai default

// --- Logika untuk memproses gambar Base64 ---
// Cek jika input foto bukan string kosong dan panjangnya lebih dari 500 karakter (Base64)
if (!empty($foto_input) && strlen($foto_input) > 500) {

    // Decode data Base64
    $image_data = base64_decode($foto_input);

    // Pastikan decode berhasil
    if ($image_data === false) {
        $response["message"] = "Gagal men-decode data Base64.";
        $response["debug"] = "Data Base64 yang diterima tidak valid.";
    } else {
        // Buat nama file unik untuk mencegah tumpang tindih
        $foto_filename = 'ruang_' . uniqid() . '.jpg';
        $upload_path = __DIR__ . '/uploads/';

        // Cek dan buat direktori jika belum ada
        if (!is_dir($upload_path)) {
            mkdir($upload_path, 0775, true); // 0775 adalah izin yang lebih aman
        }

        // Coba simpan file
        if (file_put_contents($upload_path . $foto_filename, $image_data)) {
            // Jika berhasil, nama file sudah benar
            $response["debug"] = ["info" => "Gambar berhasil disimpan sebagai " . $foto_filename];

        } else {
            // Jika gagal, set null dan catat error
            $foto_filename = null;
            $response["message"] = "Gagal menyimpan file gambar ke server. Cek izin folder 'uploads'.";
            $response["debug"] = ["error" => "Gagal menulis file ke: " . $upload_path];
        }
    }
} else {
    // Jika tidak ada foto baru (Base64), gunakan foto yang sudah ada atau null
    $foto_filename = $foto_input;
}

// Validasi status enum
$allowed_status = ['tersedia', 'dipakai', 'perbaikan'];
if (!in_array(strtolower($status), $allowed_status)) {
    $status = 'tersedia'; // Default jika tidak valid
}

// --- Logika untuk mengupdate Database ---
// Gunakan prepared statement untuk keamanan
// Sesuai struktur database: nama_ruangan, lokasi, kapasitas, deskripsi, fasilitas, status, foto
$stmt = $konek->prepare("UPDATE ruangan SET nama_ruangan = ?, lokasi = ?, kapasitas = ?, deskripsi = ?, fasilitas = ?, status = ?, foto = ? WHERE id_ruangan = ?");
$stmt->bind_param("ssissssi", $nama_ruangan, $lokasi, $kapasitas, $deskripsi, $fasilitas, $status, $foto_filename, $id_ruangan);

if ($stmt->execute()) {
    if ($stmt->affected_rows > 0) {
        http_response_code(200); // OK
        $response["success"] = true;
        $response["message"] = "Ruangan berhasil diperbarui!";
        $response["foto"] = $foto_filename;
    } else {
        http_response_code(404); // Not Found
        $response["message"] = "Ruangan dengan ID $id_ruangan tidak ditemukan.";
    }
} else {
    http_response_code(500); // Internal Server Error
    $response["message"] = "Gagal memperbarui data ruangan.";
    $response["debug"] = $stmt->error;
}

$stmt->close();
$konek->close();

// Kirim respons JSON final
echo json_encode($response);

?>