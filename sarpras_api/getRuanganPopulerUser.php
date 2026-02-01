<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include "config.php";

$id_user = isset($_GET["id_user"]) ? (int)$_GET["id_user"] : 0;
$limit = isset($_GET["limit"]) ? (int)$_GET["limit"] : 5;

if ($id_user <= 0) {
    echo json_encode(["success" => false, "message" => "id_user wajib dikirim"]);
    exit;
}
if ($limit <= 0) $limit = 5;
if ($limit > 50) $limit = 50; // safety

// Ambil ruangan yang paling sering dipinjam oleh user ini
// Return field mengikuti getRuangan.php supaya Android bisa pakai ResponseModel yang sama.
$sql = "
SELECT
    r.id_ruangan,
    r.nama_ruangan,
    r.lokasi,
    r.kapasitas,
    r.deskripsi,
    r.fasilitas,
    r.status,
    r.foto,
    COUNT(p.id_pinjam) AS total_dipakai
FROM peminjaman p
JOIN ruangan r ON p.id_ruangan = r.id_ruangan
WHERE p.id_ruangan IS NOT NULL
  AND p.id_user = ?
GROUP BY r.id_ruangan, r.nama_ruangan, r.lokasi, r.kapasitas, r.deskripsi, r.fasilitas, r.status, r.foto
ORDER BY total_dipakai DESC
LIMIT ?
";

$stmt = $konek->prepare($sql);
if (!$stmt) {
    echo json_encode(["success" => false, "message" => "Prepare gagal: " . $konek->error]);
    exit;
}

$stmt->bind_param("ii", $id_user, $limit);
if (!$stmt->execute()) {
    echo json_encode(["success" => false, "message" => "Execute gagal: " . $stmt->error]);
    $stmt->close();
    exit;
}

$result = $stmt->get_result();
$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

$stmt->close();
$konek->close();

echo json_encode([
    "success" => true,
    "message" => "Data ruangan terpopuler berhasil diambil",
    "result" => $data
]);
?>

