package com.example.magazine2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.magazine2.DatabaseHelper;
import com.example.magazine2.Lift;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<Lift> cartList;
    private int orderId;
    private DatabaseHelper dbHelper;
    private OnCartChangedListener listener;

    public interface OnCartChangedListener {
        void onQtyChanged();
    }

    public CartAdapter(Context context, List<Lift> cartList, int orderId, OnCartChangedListener listener) {
        this.context = context;
        this.cartList = cartList;
        this.orderId = orderId;
        this.listener = listener;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Lift item = cartList.get(position);

        holder.tvName.setText("Подъемник " + item.getName() + " (" + item.getCapacity() + "т)");
        holder.tvStatus.setText("Статус: К оформлению");

        int currentQty = getItemQuantity(item.getId());
        holder.tvQuantity.setText(String.valueOf(currentQty));

        holder.btnPlus.setOnClickListener(v -> {
            dbHelper.updateItemQuantity(orderId, item.getId(), 1);
            notifyItemChanged(position);
            if (listener != null) listener.onQtyChanged();
        });

        holder.btnMinus.setOnClickListener(v -> {
            dbHelper.updateItemQuantity(orderId, item.getId(), -1);

            if (getItemQuantity(item.getId()) <= 0) {
                cartList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, cartList.size());
            } else {
                notifyItemChanged(position);
            }

            if (listener != null) listener.onQtyChanged();
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    private int getItemQuantity(int liftId) {
        android.database.sqlite.SQLiteDatabase db = dbHelper.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery(
                "SELECT quantity FROM " + DatabaseHelper.TABLE_ORDER_ITEMS +
                        " WHERE order_id = ? AND lift_id = ?",
                new String[]{String.valueOf(orderId), String.valueOf(liftId)});

        int qty = 0;
        if (cursor.moveToFirst()) {
            qty = cursor.getInt(0);
        }
        cursor.close();
        return qty;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvStatus, tvQuantity;
        Button btnPlus, btnMinus;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCartName);
            tvStatus = itemView.findViewById(R.id.tvCartStatus);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}