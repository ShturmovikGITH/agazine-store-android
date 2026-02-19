package com.example.magazine2;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etPhone, etAddress, etPassword;
    private Button btnMyOrders, btnSave;
    private ImageButton btnBack;
    private DatabaseHelper dbHelper;
    private int clientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        clientId = getIntent().getIntExtra("CLIENT_ID", -1);
        dbHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etProfileName);
        etPhone = findViewById(R.id.etProfilePhone);
        etAddress = findViewById(R.id.etProfileAddress);
        etPassword = findViewById(R.id.etProfilePassword);
        btnMyOrders = findViewById(R.id.btnMyOrders);
        btnSave = findViewById(R.id.btnSaveProfile);
        btnBack = findViewById(R.id.btnBack);

        loadProfileData();

        btnBack.setOnClickListener(v -> finish());

        btnMyOrders.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, OrdersActivity.class);
            intent.putExtra("CLIENT_ID", clientId);
            startActivity(intent);
        });

        btnSave.setOnClickListener(v -> saveProfileData());
    }

    private void loadProfileData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name, phone, address, password FROM Clients WHERE id = ?",
                new String[]{String.valueOf(clientId)});

        if (cursor != null && cursor.moveToFirst()) {
            etName.setText(cursor.getString(0));
            etPhone.setText(cursor.getString(1));
            etAddress.setText(cursor.getString(2));
            etPassword.setText(cursor.getString(3));
            cursor.close();
        }
    }

    private void saveProfileData() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "ФИО и телефон обязательны", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("phone", phone);
        cv.put("address", address);
        cv.put("password", password);

        int result = db.update("Clients", cv, "id = ?", new String[]{String.valueOf(clientId)});

        if (result > 0) {
            Toast.makeText(this, "Данные успешно обновлены", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Ошибка при обновлении", Toast.LENGTH_SHORT).show();
        }
    }
}