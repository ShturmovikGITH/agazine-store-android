package com.example.magazine2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LiftAdminAdapter extends RecyclerView.Adapter<LiftAdminAdapter.LiftVH> {

    private Context context;
    private List<Lift> list;
    private OnLiftActionListener listener;

    public interface OnLiftActionListener {
        void onEdit(Lift lift);
        void onDelete(Lift lift);
    }

    public LiftAdminAdapter(Context context, List<Lift> list, OnLiftActionListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LiftVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.lift_admin_item, parent, false);
        return new LiftVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull LiftVH holder, int position) {
        Lift lift = list.get(position);
        holder.tvName.setText(lift.getName());
        holder.tvInfo.setText("Грузоподъемность: " + lift.getCapacity() + " т");
        holder.tvDesc.setText(lift.getDescription());

        holder.itemView.setOnClickListener(v -> listener.onEdit(lift));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onDelete(lift);
            return true;
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class LiftVH extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo, tvDesc;
        public LiftVH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvLiftAdminName);
            tvInfo = itemView.findViewById(R.id.tvLiftAdminInfo);
            tvDesc = itemView.findViewById(R.id.tvLiftAdminDesc);
        }
    }
}