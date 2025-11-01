package com.example.matchan.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.matchan.R;
import com.example.matchan.models.User;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private List<User> userList;
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onEditClick(User user);
        void onToggleActiveClick(User user);
        void onDeleteClick(User user);
    }

    public UserAdapter(List<User> userList, OnUserClickListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.bind(user);
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {
        private TextView tvUserName;
        private TextView tvUserEmail;
        private TextView tvUserRole;
        private TextView tvStatus;
        private View btnEdit;
        private View btnToggleActive;
        private View btnDelete;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tv_user_name);
            tvUserEmail = itemView.findViewById(R.id.tv_user_email);
            tvUserRole = itemView.findViewById(R.id.tv_user_role);
            tvStatus = itemView.findViewById(R.id.tv_status);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnToggleActive = itemView.findViewById(R.id.btn_toggle_active);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        public void bind(User user) {
            tvUserName.setText(user.getFullName() != null ? user.getFullName() : "Nama tidak tersedia");
            tvUserEmail.setText(user.getEmail());
            tvUserRole.setText(user.getRole().getDisplayName());
            tvStatus.setText(user.isActive() ? "Aktif" : "Tidak Aktif");
            tvStatus.setTextColor(itemView.getContext().getColor(
                    user.isActive() ? R.color.matcha_primary : R.color.error_color));

            // Update toggle button text
            TextView btnToggleText = btnToggleActive.findViewById(R.id.tv_toggle_text);
            if (btnToggleText != null) {
                btnToggleText.setText(user.isActive() ? "Nonaktifkan" : "Aktifkan");
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(user);
                }
            });

            btnToggleActive.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleActiveClick(user);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(user);
                }
            });
        }
    }
}
