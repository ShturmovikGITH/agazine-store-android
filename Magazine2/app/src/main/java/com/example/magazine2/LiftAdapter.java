package com.example.magazine2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.magazine2.Lift;

import java.util.List;

public class LiftAdapter extends RecyclerView.Adapter<LiftAdapter.LiftViewHolder> {

    private Context context;
    private List<Lift> liftList;
    private DatabaseHelper dbHelper;
    private int clientId;

    public LiftAdapter(Context context, List<Lift> liftList, int clientId) {
        this.context = context;
        this.liftList = liftList;
        this.clientId = clientId;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public LiftViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.lift, parent, false);
        return new LiftViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LiftViewHolder holder, int position) {
        Lift lift = liftList.get(position);
        holder.tvName.setText(lift.getName());
        holder.tvCap.setText("Грузоподъемность: " + lift.getCapacity() + " т");

        holder.btnCart.setOnClickListener(v -> {
            addToCartDatabase(lift.getId());
            Toast.makeText(context, lift.getName() + " добавлен в корзину!", Toast.LENGTH_SHORT).show();
        });
    }

    private void addToCartDatabase(int liftId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        long orderId;
        Cursor cursor = db.rawQuery("SELECT id FROM Orders WHERE client_id = ? AND status_id = 1 LIMIT 1",
                new String[]{String.valueOf(clientId)});

        if (cursor.moveToFirst()) {
            orderId = cursor.getLong(0);
        } else {

            ContentValues orderValues = new ContentValues();
            orderValues.put("client_id", clientId);
            orderValues.put("status_id", 1);
            orderId = db.insert("Orders", null, orderValues);
        }
        cursor.close();

        ContentValues itemValues = new ContentValues();
        itemValues.put("order_id", orderId);
        itemValues.put("lift_id", liftId);
        itemValues.put("quantity", 1);

        db.insertWithOnConflict("OrderItems", null, itemValues, SQLiteDatabase.CONFLICT_IGNORE);
    }

    @Override
    public int getItemCount() { return liftList.size(); }

    public static class LiftViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCap;
        Button btnCart;
        public LiftViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvLiftName);
            tvCap = itemView.findViewById(R.id.tvLiftCapacity);
            btnCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}