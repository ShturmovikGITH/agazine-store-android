package com.example.magazine2;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private DatabaseHelper dbHelper;
    private int clientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        dbHelper = new DatabaseHelper(this);
        clientId = getIntent().getIntExtra("CLIENT_ID", -1);

        rvOrders = findViewById(R.id.rvOrders);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        loadOrders();
    }

    private void loadOrders() {
        List<Order> orderList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try {
            String orderQuery = "SELECT o.id, o.order_date, s.name FROM Orders o " +
                    "JOIN Status s ON o.status_id = s.id " +
                    "WHERE o.client_id = ? ORDER BY o.id DESC";

            Cursor cursor = db.rawQuery(orderQuery, new String[]{String.valueOf(clientId)});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int orderId = cursor.getInt(0);
                    String date = cursor.getString(1);
                    String status = cursor.getString(2);

                    StringBuilder sb = new StringBuilder();
                    String itemsQuery = "SELECT l.name, oi.quantity FROM OrderItems oi " +
                            "JOIN Lifts l ON oi.lift_id = l.id " +
                            "WHERE oi.order_id = ?";

                    Cursor itemsCursor = db.rawQuery(itemsQuery, new String[]{String.valueOf(orderId)});
                    if (itemsCursor != null && itemsCursor.moveToFirst()) {
                        do {
                            sb.append("• ").append(itemsCursor.getString(0))
                                    .append(" — ").append(itemsCursor.getInt(1)).append(" шт.\n");
                        } while (itemsCursor.moveToNext());
                        itemsCursor.close();
                    }

                    String details = sb.toString().trim();
                    if (details.isEmpty()) details = "Товары не указаны";

                    orderList.add(new Order(orderId, date, status, details));
                } while (cursor.moveToNext());
                cursor.close();
            }
        } catch (Exception e) {
            Log.e("OrdersActivity", "Ошибка БД: " + e.getMessage());
        }

        rvOrders.setAdapter(new OrderAdapter(orderList));
    }
}