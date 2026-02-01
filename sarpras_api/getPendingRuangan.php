<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include "config.php";

// Ambil semua peminjaman ruangan yang statusnya 'menunggu'
$sql = "
SELECT
    p.id_pinjam,
    p.id_user,
    p.id_barang,
    p.id_ruangan,
    p.tanggal_pinjam,
    p.tanggal_kembali,
    p.status,
    p.kondisi_setelah,
    p.catatan_pengembalian,
    p.jumlah,
    p.catatan,
    p.nama_peminjam,
    NULL AS nama_barang,
    r.nama_ruangan,
    NULL AS foto_barang,
    r.foto AS foto_ruangan
FROM peminjaman p
JOIN ruangan r ON p.id_ruangan = r.id_ruangan
WHERE p.id_ruangan IS NOT NULL
  AND p.status = 'menunggu'
ORDER BY p.tanggal_pinjam ASC
";

$result = $konek->query($sql);

if (!$result) {
    echo json_encode([
        "success" => false,
        "message" => "Query gagal: " . $konek->error
    ]);
    exit;
}

$data = [];
while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

$konek->close();

echo json_encode([
    "success" => true,
    "message" => "Data peminjaman ruangan yang menunggu persetujuan",
    "data" => $data
]);
?>

