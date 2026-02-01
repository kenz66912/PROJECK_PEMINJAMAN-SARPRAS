<?php
header('Content-Type: application/json');
header("Access-Control-Allow-Origin: *");
error_reporting(E_ALL);
ini_set('display_errors', 1);

include "config.php";

// Baca JSON input
$data = json_decode(file_get_contents("php://input"), true);

// Fallback jika pakai x-www-form-urlencoded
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

$id             = $data['id'];
$username       = $data['username'] ?? '';
$role           = $data['role'] ?? 'user';
$nama           = $data['nama_lengkap'] ?? '';
$no_telp        = $data['no_telp'] ?? null;
$jenis_kelamin  = $data['jenis_kelamin'] ?? null; // male / female
$status         = $data['status'] ?? 'tidak_aktif';
$password       = $data['password'] ?? '';
$foto           = $data['foto'] ?? null;

// Validasi minimal
if(empty($username) || empty($nama)){
    echo json_encode([
        "success" => false,
        "message" => "Username dan nama lengkap wajib diisi"
    ]);
    exit;
}

// Escape untuk mencegah SQL injection
$id = mysqli_real_escape_string($konek, $id);
$username = mysqli_real_escape_string($konek, $username);
$role = mysqli_real_escape_string($konek, $role);
$nama = mysqli_real_escape_string($konek, $nama);
$no_telp = $no_telp ? mysqli_real_escape_string($konek, $no_telp) : 'NULL';
$jenis_kelamin = $jenis_kelamin ? mysqli_real_escape_string($konek, $jenis_kelamin) : 'NULL';
$status = mysqli_real_escape_string($konek, $status);
$foto = $foto ? mysqli_real_escape_string($konek, $foto) : 'default.png';

// Jika password diisi → update password juga
if(!empty($password)){
    $passwordNew = password_hash($password, PASSWORD_DEFAULT);
    $passwordNew = mysqli_real_escape_string($konek, $passwordNew);

    $query = "UPDATE users SET 
                username='$username',
                password='$passwordNew',
                role='$role',
                nama_lengkap='$nama',
                no_telp=" . ($no_telp === 'NULL' ? 'NULL' : "'$no_telp'") . ",
                jenis_kelamin=" . ($jenis_kelamin === 'NULL' ? 'NULL' : "'$jenis_kelamin'") . ",
                status='$status',
                foto='$foto'
              WHERE id='$id'";
} 
// Jika password kosong → jangan ubah password
else {
    $query = "UPDATE users SET 
                username='$username',
                role='$role',
                nama_lengkap='$nama',
                no_telp=" . ($no_telp === 'NULL' ? 'NULL' : "'$no_telp'") . ",
                jenis_kelamin=" . ($jenis_kelamin === 'NULL' ? 'NULL' : "'$jenis_kelamin'") . ",
                status='$status',
                foto='$foto'
              WHERE id='$id'";
}

if(mysqli_query($konek, $query)){
    echo json_encode([
        "success" => true,
        "message" => "User berhasil diperbarui"
    ]);
}else{
    echo json_encode([
        "success" => false,
        "message" => "Gagal update user: " . mysqli_error($konek)
    ]);
}
?>
