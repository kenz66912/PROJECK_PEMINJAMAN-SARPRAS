<?php
header("Content-Type: application/json");
include "config.php";

$data = json_decode(file_get_contents("php://input"), true);

$id_user = intval($_GET["id_user"] ?? 0);

if (!$id_user) {
    echo json_encode(["success" => false, "message" => "id_user wajib dikirim"]);
    exit;
}

$query = "SELECT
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
    b.nama_barang,
    b.foto as foto_barang,
    r.nama_ruangan,
    r.foto as foto_ruangan
FROM peminjaman p
LEFT JOIN barang b ON p.id_barang = b.id_barang
LEFT JOIN ruangan r ON p.id_ruangan = r.id_ruangan
WHERE p.id_user = '$id_user' AND p.status = 'dipinjam'
ORDER BY p.tanggal_pinjam DESC";

$result = mysqli_query($konek, $query);

if (!$result) {
    echo json_encode([
        "success" => false,
        "message" => "Query gagal: " . mysqli_error($konek)
    ]);
    exit;
}

$peminjaman_list = [];
while ($row = mysqli_fetch_assoc($result)) {
    $peminjaman_list[] = $row;
}

echo json_encode([
    "success" => true,
    "message" => "Data peminjaman berhasil diambil",
    "data" => $peminjaman_list
]);
?>