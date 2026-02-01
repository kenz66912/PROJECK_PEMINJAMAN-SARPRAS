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

$id_pinjam = isset($input["id_pinjam"]) ? (int)$input["id_pinjam"] : 0;
$action    = strtolower(trim($input["action"] ?? "approve")); // approve / reject

if ($id_pinjam <= 0) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "id_pinjam wajib"]);
    exit;
}

// Ambil data peminjaman
$stmt = $konek->prepare("SELECT id_ruangan, status FROM peminjaman WHERE id_pinjam = ?");
$stmt->bind_param("i", $id_pinjam);
$stmt->execute();
$result = $stmt->get_result();

if ($result->num_rows === 0) {
    $stmt->close();
    echo json_encode(["success" => false, "message" => "Data peminjaman tidak ditemukan"]);
    exit;
}

$row = $result->fetch_assoc();
$stmt->close();

$id_ruangan = (int)$row["id_ruangan"];
$current_status = strtolower($row["status"]);

if ($id_ruangan <= 0) {
    echo json_encode(["success" => false, "message" => "Peminjaman ini bukan untuk ruangan"]);
    exit;
}

if ($current_status !== "menunggu") {
    echo json_encode(["success" => false, "message" => "Status peminjaman sudah diproses"]);
    exit;
}

if ($action === "approve") {
    // Set peminjaman menjadi dipinjam dan ruangan menjadi dipakai
    $stmt = $konek->prepare("UPDATE peminjaman SET status = 'dipinjam' WHERE id_pinjam = ?");
    $stmt->bind_param("i", $id_pinjam);
    if (!$stmt->execute()) {
        $err = $stmt->error;
        $stmt->close();
        echo json_encode(["success" => false, "message" => "Gagal mengubah status peminjaman: $err"]);
        exit;
    }
    $stmt->close();

    $stmt = $konek->prepare("UPDATE ruangan SET status = 'dipakai' WHERE id_ruangan = ?");
    $stmt->bind_param("i", $id_ruangan);
    if (!$stmt->execute()) {
        $err = $stmt->error;
        $stmt->close();
        echo json_encode(["success" => false, "message" => "Gagal mengubah status ruangan: $err"]);
        exit;
    }
    $stmt->close();

    echo json_encode(["success" => true, "message" => "Peminjaman ruangan disetujui"]);
    exit;
}

// Jika bukan approve -> anggap sebagai reject
$stmt = $konek->prepare("UPDATE peminjaman SET status = 'ditolak' WHERE id_pinjam = ?");
$stmt->bind_param("i", $id_pinjam);
if (!$stmt->execute()) {
    $err = $stmt->error;
    $stmt->close();
    echo json_encode(["success" => false, "message" => "Gagal mengubah status peminjaman: $err"]);
    exit;
}
$stmt->close();

// Pastikan ruangan tetap tersedia
$stmt = $konek->prepare("UPDATE ruangan SET status = 'tersedia' WHERE id_ruangan = ?");
$stmt->bind_param("i", $id_ruangan);
$stmt->execute();
$stmt->close();

echo json_encode(["success" => true, "message" => "Peminjaman ruangan ditolak"]);
?>

