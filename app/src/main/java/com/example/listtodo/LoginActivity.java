package com.example.listtodo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText edUsername, edPassword;
    Button btnLogin;
    CheckBox chkRememberMe;

    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Ánh xạ các view
        edUsername = findViewById(R.id.edUsername);
        edPassword = findViewById(R.id.edPassword);
        btnLogin = findViewById(R.id.btnLogin);
        chkRememberMe = findViewById(R.id.chkRememberMe);

        // Khởi tạo SharedPreferences
        sharedPreferences = getSharedPreferences("MyLogin", MODE_PRIVATE);

        // Thiết lập sự kiện click cho nút Login
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });
    }

    private void handleLogin() {
        String username = edUsername.getText().toString();
        String password = edPassword.getText().toString();

        // Kiểm tra thông tin đăng nhập
        if (username.equals("admin") && password.equals("123456")) {
            Toast.makeText(getApplicationContext(), "Login successful", Toast.LENGTH_SHORT).show();

            // Nếu người dùng chọn "Remember Me", lưu thông tin
            if (chkRememberMe.isChecked()) {
                saveLoginState(username);
            }

            // Chuyển sang MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);

            // === THÊM DÒNG NÀY VÀO ===
            // Gửi một tín hiệu để báo cho MainActivity biết đây là một lần đăng nhập mới
            intent.putExtra("LOGIN_SUCCESS", true);
            // ==========================

            startActivity(intent);
            finish(); // Đóng LoginActivity để không quay lại được bằng nút Back

        } else {
            // Nếu sai thông tin, hiển thị thông báo lỗi
            Toast.makeText(getApplicationContext(), "Invalid username or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveLoginState(String username) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("USERNAME", username);
        editor.putBoolean("IS_LOGGED_IN", true); // Lưu trạng thái đã đăng nhập
        editor.apply(); // Lưu thay đổi
    }
}
