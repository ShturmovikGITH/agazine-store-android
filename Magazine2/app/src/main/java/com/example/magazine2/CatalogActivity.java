package com.example.magazine2;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CatalogActivity extends AppCompatActivity {

    private RecyclerView rvCatalog;
    private ImageButton btnCart, btnProfile;
    private DatabaseHelper dbHelper;
    private List<Lift> liftList;
    private int clientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalog);

        dbHelper = new DatabaseHelper(this);

        clientId = getIntent().getIntExtra("CLIENT_ID", -1);

        rvCatalog = findViewById(R.id.rvCatalog);
        btnCart = findViewById(R.id.btnCart);
        btnProfile = findViewById(R.id.btnProfile);

        rvCatalog.setLayoutManager(new LinearLayoutManager(this));

        loadLiftsFromDatabase();

        btnCart.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, CartActivity.class);
            intent.putExtra("CLIENT_ID", clientId);
            startActivity(intent);
        });

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(CatalogActivity.this, ProfileActivity.class);
            intent.putExtra("CLIENT_ID", clientId);
            startActivity(intent);
        });
    }

    private void loadLiftsFromDatabase() {
        liftList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT id, name, capacity, description FROM " +
                DatabaseHelper.TABLE_LIFTS + " WHERE is_active = 1", null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                liftList.add(new Lift(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getString(3)
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }

        LiftAdapter adapter = new LiftAdapter(this, liftList, clientId);
        rvCatalog.setAdapter(adapter);
    }

    public void addToCart(int liftId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long orderId = getOrCreateOrderId();

        ContentValues values = new ContentValues();
        values.put("order_id", orderId);
        values.put("lift_id", liftId);
        values.put("quantity", 1);

        db.insertWithOnConflict(DatabaseHelper.TABLE_ORDER_ITEMS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        Toast.makeText(this, "Добавлено в корзину", Toast.LENGTH_SHORT).show();
    }

    private long getOrCreateOrderId() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT id FROM " + DatabaseHelper.TABLE_ORDERS +
                " WHERE client_id = ? AND status_id = 1 LIMIT 1", new String[]{String.valueOf(clientId)});

        if (cursor != null && cursor.moveToFirst()) {
            long id = cursor.getLong(0);
            cursor.close();
            return id;
        }

        ContentValues values = new ContentValues();
        values.put("client_id", clientId);
        values.put("status_id", 1);
        return db.insert(DatabaseHelper.TABLE_ORDERS, null, values);
    }
}