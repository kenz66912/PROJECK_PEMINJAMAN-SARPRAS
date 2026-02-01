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

// Ambil barang yang paling sering dipinjam oleh user ini
// Return field mengikuti getBarang.php supaya Android bisa pakai ResponseModel yang sama.
$sql = "
SELECT
    b.id_barang,
    b.nama_barang,
    b.stok,
    b.kondisi,
    b.foto,
    COUNT(p.id_pinjam) AS total_dipinjam
FROM peminjaman p
JOIN barang b ON p.id_barang = b.id_barang
WHERE p.id_barang IS NOT NULL
  AND p.id_user = ?
GROUP BY b.id_barang, b.nama_barang, b.stok, b.kondisi, b.foto
ORDER BY total_dipinjam DESC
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
    // biar konsisten: field tambahan total_dipinjam tetap ikut, tapi Android akan ignore kalau tidak dipakai
    $data[] = $row;
}

$stmt->close();
$konek->close();

echo json_encode([
    "success" => true,
    "message" => "Data barang terpopuler berhasil diambil",
    "data" => $data
]);
?>

