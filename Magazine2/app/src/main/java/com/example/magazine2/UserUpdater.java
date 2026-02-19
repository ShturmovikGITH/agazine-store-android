package com.example.magazine2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserUpdater extends RecyclerView.Adapter<UserUpdater.UserVH> {
    private Context context;
    private List<User> list;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onEdit(User user);
        void onDelete(User user);
    }

    public UserUpdater(Context context, List<User> list, OnUserActionListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.user, parent, false);
        return new UserVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull UserVH holder, int position) {
        User user = list.get(position);
        holder.tvName.setText(user.getName());
        holder.tvInfo.setText(user.getRole() + " | " + user.getLogin() + " | " + user.getPhone());

        holder.itemView.setOnClickListener(v -> listener.onEdit(user));

        holder.itemView.setOnLongClickListener(v -> {
            listener.onDelete(user);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class UserVH extends RecyclerView.ViewHolder {
        TextView tvName, tvInfo;

        public UserVH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvInfo = itemView.findViewById(R.id.tvUserInfo);
        }
    }
}