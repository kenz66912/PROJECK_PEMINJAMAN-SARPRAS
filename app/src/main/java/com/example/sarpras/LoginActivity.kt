// File: LoginActivity.kt

package com.example.sarpras

import ResponseLogin
import UserData
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sarpras.API.ApiRetrofit
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private val api by lazy { ApiRetrofit().endpoint }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val username = findViewById<EditText>(R.id.edtUsername)
        val password = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val data = mapOf(
                "username" to username.text.toString(),
                "password" to password.text.toString()
            )

            api.login(data).enqueue(object : Callback<ResponseLogin> {
                override fun onResponse(call: Call<ResponseLogin>, response: Response<ResponseLogin>) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body?.success == true && body.data != null) {
                            val userData = body.data

                            // --- PERBAIKAN: Simpan ID User ke SharedPreferences ---
                            val sharedPreferences = getSharedPreferences("user_session", Context.MODE_PRIVATE)
                            val editor = sharedPreferences.edit()
                            editor.putInt("id_user", userData.id_user?.toIntOrNull() ?: -1)
                            editor.apply()
                            // ---------------------------------------------------

                            if (userData.role == "admin") {
                                Toast.makeText(this@LoginActivity, "Selamat datang admin", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                                intent.putExtra("USER_DATA", userData)
                                startActivity(intent)
                                finish()
                            } else {
                                Toast.makeText(this@LoginActivity, "Login user berhasil", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@LoginActivity, UserHomeActivity::class.java)
                                intent.putExtra("USER_DATA", userData)
                                startActivity(intent)
                                finish()
                            }
                        } else {
                            Toast.makeText(this@LoginActivity, body?.message ?: "Login gagal", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@LoginActivity, "Response server gagal", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ResponseLogin>, t: Throwable) {
                    Log.e("LOGIN_ERROR", t.message.toString())
                    Toast.makeText(this@LoginActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}
