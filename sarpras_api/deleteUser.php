<?php
header('Content-Type: application/json');
header("Access-Control-Allow-Origin: *");
error_reporting(E_ALL);
ini_set('display_errors', 1);

include "config.php";

// Baca JSON input
$data = json_decode(file_get_contents("php://input"), true);

// Fallback jika pakai form
if(!$data){
    $data = $_POST;
}

if(!isset($data['id'])){
    echo json_encode([
        "success" => false,
        "message" => "ID User wajib dikirim!"
    ]);
    exit;
}

$id = intval($data['id']); // pastikan integer

// Cek apakah user ada
$cek = mysqli_query($konek, "SELECT id FROM users WHERE id='$id'");
if(mysqli_num_rows($cek) == 0){
    echo json_encode([
        "success" => false,
        "message" => "User tidak ditemukan"
    ]);
    exit;
}

// Hapus user
$sql = "DELETE FROM users WHERE id='$id'";

if(mysqli_query($konek, $sql)){
    echo json_encode([
        "success" => true,
        "message" => "User berhasil dihapus"
    ]);
}else{
    echo json_encode([
        "success" => false,
        "message" => "Gagal menghapus user",
        "error" => mysqli_error($konek)
    ]);
}
?>
