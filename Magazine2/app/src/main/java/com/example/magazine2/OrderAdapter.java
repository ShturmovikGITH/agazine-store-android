package com.example.magazine2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orders;

    public OrderAdapter(List<Order> orders) {
        this.orders = orders;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvNum.setText("Заказ №" + order.getId());
        holder.tvDate.setText(order.getDate());
        holder.tvStatus.setText(order.getStatusName());
        holder.tvDetails.setText(order.getDetails());

        if (order.getStatusName().equalsIgnoreCase("Завершен")) {
            holder.tvStatus.setBackgroundColor(0xFFC8E6C9);
            holder.tvStatus.setTextColor(0xFF388E3C);
        }
    }

    @Override
    public int getItemCount() { return orders.size(); }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvNum, tvDate, tvStatus, tvDetails;
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNum = itemView.findViewById(R.id.tvOrderNumber);
            tvDate = itemView.findViewById(R.id.tvOrderDate);
            tvStatus = itemView.findViewById(R.id.tvStatusLabel);
            tvDetails = itemView.findViewById(R.id.tvOrderDetails);
        }
    }
}