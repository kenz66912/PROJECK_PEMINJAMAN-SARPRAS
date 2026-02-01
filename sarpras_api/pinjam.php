<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

include "config.php";

$input = json_decode(file_get_contents("php://input"), true);

if (!$input) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "Body harus JSON"]);
    exit;
}

$id_user       = isset($input["id_user"]) ? (int)$input["id_user"] : 0;
$id_barang     = isset($input["id_barang"]) ? (int)$input["id_barang"] : 0;
$id_ruangan    = isset($input["id_ruangan"]) ? (int)$input["id_ruangan"] : 0;
$nama_peminjam = $input["nama_peminjam"] ?? "";
$jumlah        = isset($input["jumlah"]) ? (int)$input["jumlah"] : 1;
$catatan       = $input["catatan"] ?? "";

if ($id_user <= 0) {
    echo json_encode(["success" => false, "message" => "id_user wajib"]);
    exit;
}

// Helper: response error dan tutup koneksi
function fail($message, $code = 400) {
    http_response_code($code);
    echo json_encode(["success" => false, "message" => $message]);
    exit;
}

// -------------------- PINJAM RUANGAN --------------------
if ($id_ruangan > 0) {
    // Cek status ruangan
    $stmt = $konek->prepare("SELECT status FROM ruangan WHERE id_ruangan = ?");
    $stmt->bind_param("i", $id_ruangan);
    $stmt->execute();
    $result = $stmt->get_result();
    if ($result->num_rows === 0) {
        $stmt->close();
        fail("Ruangan tidak ditemukan");
    }
    $row = $result->fetch_assoc();
    $statusRuangan = strtolower($row["status"]);
    $stmt->close();

    if ($statusRuangan !== "tersedia") {
        fail("Ruangan sedang $statusRuangan, tidak bisa dipinjam");
    }

    // Cek apakah ada peminjaman aktif atau menunggu approve untuk ruangan ini
    $stmt = $konek->prepare("SELECT COUNT(*) as cnt FROM peminjaman WHERE id_ruangan = ? AND status IN ('menunggu','dipinjam')");
    $stmt->bind_param("i", $id_ruangan);
    $stmt->execute();
    $res = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (($res["cnt"] ?? 0) > 0) {
        fail("Ruangan sudah ada pengajuan/peminjaman aktif, tunggu sampai selesai");
    }

    // Insert peminjaman dengan status MENUNGGU (belum mengubah status ruangan)
    $sql = "INSERT INTO peminjaman (id_user, id_ruangan, nama_peminjam, jumlah, catatan, status, tanggal_pinjam) VALUES (?,?,?,?,?,'menunggu', NOW())";
    $stmt = $konek->prepare($sql);
    $stmt->bind_param("iisis", $id_user, $id_ruangan, $nama_peminjam, $jumlah, $catatan);

    if (!$stmt->execute()) {
        $err = $stmt->error;
        $stmt->close();
        fail("Gagal menyimpan peminjaman: $err", 500);
    }
    $stmt->close();

    echo json_encode(["success" => true, "message" => "Pengajuan peminjaman ruangan dikirim, menunggu persetujuan admin"]);
    exit;
}

// -------------------- PINJAM BARANG --------------------
if ($id_barang > 0) {
    // Cek stok barang
    $stmt = $konek->prepare("SELECT stok FROM barang WHERE id_barang = ?");
    $stmt->bind_param("i", $id_barang);
    $stmt->execute();
    $result = $stmt->get_result();
    if ($result->num_rows === 0) {
        $stmt->close();
        fail("Barang tidak ditemukan");
    }
    $row = $result->fetch_assoc();
    $stok = (int)$row["stok"];
    $stmt->close();

    if ($jumlah <= 0) $jumlah = 1;
    if ($stok < $jumlah) {
        fail("Stok barang tidak mencukupi");
    }

    // Insert peminjaman
    $sql = "INSERT INTO peminjaman (id_user, id_barang, nama_peminjam, jumlah, catatan, status, tanggal_pinjam) VALUES (?,?,?,?,?,'dipinjam', NOW())";
    $stmt = $konek->prepare($sql);
    $stmt->bind_param("iisis", $id_user, $id_barang, $nama_peminjam, $jumlah, $catatan);

    if (!$stmt->execute()) {
        $err = $stmt->error;
        $stmt->close();
        fail("Gagal menyimpan peminjaman: $err", 500);
    }
    $stmt->close();

    // Kurangi stok
    $stmt = $konek->prepare("UPDATE barang SET stok = stok - ? WHERE id_barang = ?");
    $stmt->bind_param("ii", $jumlah, $id_barang);
    $stmt->execute();
    $stmt->close();

    echo json_encode(["success" => true, "message" => "Barang berhasil dipinjam"]);
    exit;
}

fail("Harus mengirim id_ruangan atau id_barang");
