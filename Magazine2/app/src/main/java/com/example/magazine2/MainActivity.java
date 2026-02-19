package com.example.magazine2;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etLogin, etPassword;
    private Button btnLogin, btnExitApp;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnExitApp = findViewById(R.id.btnExitApp);

        btnLogin.setOnClickListener(v -> {
            String login = etLogin.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (login.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            handleLogin(login, pass);
        });

        btnExitApp.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Выход из приложения")
                    .setMessage("Закрыть приложение?")
                    .setPositiveButton("Да", (dialog, which) -> {
                        finishAffinity();
                        System.exit(0);
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }

    private void handleLogin(String login, String pass) {
        // Проверка сотрудников
        Cursor staffCursor = dbHelper.checkStaff(login, pass);
        if (staffCursor != null && staffCursor.moveToFirst()) {
            int userId = staffCursor.getInt(staffCursor.getColumnIndexOrThrow("id"));
            String role = staffCursor.getString(staffCursor.getColumnIndexOrThrow("role_name"));

            Toast.makeText(this, "Вы вошли как " + role, Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(MainActivity.this, UserManagementActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("USER_ROLE", role);
            startActivity(intent);

            staffCursor.close();
            finish();
            return;
        }
        if (staffCursor != null) staffCursor.close();

        // Проверка клиентов
        Cursor clientCursor = dbHelper.checkClient(login, pass);
        if (clientCursor != null && clientCursor.moveToFirst()) {
            int idColumnIndex = clientCursor.getColumnIndexOrThrow("id");
            int clientId = clientCursor.getInt(idColumnIndex);

            Toast.makeText(this, "Добро пожаловать!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(MainActivity.this, CatalogActivity.class);
            intent.putExtra("CLIENT_ID", clientId);
            startActivity(intent);

            clientCursor.close();
            finish();
        } else {
            Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
        }
        if (clientCursor != null) clientCursor.close();
    }
}