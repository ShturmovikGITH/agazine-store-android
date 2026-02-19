package com.example.magazine2;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.magazine2.DatabaseHelper;
import com.example.magazine2.Lift;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartChangedListener {

    private RecyclerView rvCart;
    private CartAdapter adapter;
    private DatabaseHelper dbHelper;
    private EditText etNotes;
    private Button btnFinalize;
    private ImageButton btnBack;

    private int clientId;
    private int currentOrderId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = new DatabaseHelper(this);
        clientId = getIntent().getIntExtra("CLIENT_ID", -1);

        rvCart = findViewById(R.id.rvCart);
        etNotes = findViewById(R.id.etNotes);
        btnFinalize = findViewById(R.id.btnFinalize);
        btnBack = findViewById(R.id.btnBack);

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        btnBack.setOnClickListener(v -> finish());

        currentOrderId = getActiveOrderId();

        loadCartItems();

        btnFinalize.setOnClickListener(v -> finalizeOrder());
    }

    private int getActiveOrderId() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM Orders WHERE client_id = ? ORDER BY id DESC LIMIT 1",
                new String[]{String.valueOf(clientId)});

        int id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    private void loadCartItems() {
        List<Lift> cartList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT L.id, L.name, L.capacity, L.description FROM OrderItems OI " +
                "JOIN Lifts L ON OI.lift_id = L.id " +
                "WHERE OI.order_id = (SELECT id FROM Orders WHERE client_id = ? AND status_id = 1 ORDER BY id DESC LIMIT 1)";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(clientId)});

        if (cursor.moveToFirst()) {
            do {
                cartList.add(new Lift(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getString(3)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        int orderId = getActiveOrderId();
        adapter = new CartAdapter(this, cartList, orderId, this);
        rvCart.setAdapter(adapter);
    }

    private void finalizeOrder() {
        String notes = etNotes.getText().toString().trim();

        if (adapter == null || adapter.getItemCount() == 0) {
            Toast.makeText(this, "Корзина пуста", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelper.finalizeOrder(currentOrderId, notes);
        Toast.makeText(this, "Заказ №" + currentOrderId + " оформлен!", Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public void onQtyChanged() {
    }
}