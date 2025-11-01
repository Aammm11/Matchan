package com.example.matchan.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.matchan.R;
import com.example.matchan.models.Order;
import com.example.matchan.utils.Utils;

import java.util.List;
import java.util.ArrayList;
import com.example.matchan.models.OrderItem;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    private List<Order> orderList;

    public OrderAdapter(List<Order> orderList) {
        this.orderList = orderList;
    }

    public void setItems(List<Order> newItems) {
        this.orderList = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvOrderNumber;
        private TextView tvCustomerName;
        private TextView tvSubtotal;
        private TextView tvCash;
        private TextView tvChange;
        private TextView tvDate;
        private TextView tvItems;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderNumber = itemView.findViewById(R.id.tv_order_number);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvSubtotal = itemView.findViewById(R.id.tv_subtotal);
            tvCash = itemView.findViewById(R.id.tv_cash);
            tvChange = itemView.findViewById(R.id.tv_change);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvItems = itemView.findViewById(R.id.tv_items);
        }

        public void bind(Order order) {
            tvOrderNumber.setText(order.getOrderNumber());
            tvCustomerName.setText(order.getCustomerName() != null ? order.getCustomerName() : "Customer");
            tvSubtotal.setText("Subtotal: " + Utils.formatCurrency(order.getSubtotal()));
            tvCash.setText("Bayar: " + Utils.formatCurrency(order.getCash()));
            tvChange.setText("Kembalian: " + Utils.formatCurrency(order.getChange()));
            
            if (order.getCreatedAt() != null) {
                tvDate.setText(Utils.formatDate(order.getCreatedAt()));
            }

            List<OrderItem> items = order.getOrderItems();
            if (items != null && !items.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < items.size(); i++) {
                    OrderItem it = items.get(i);
                    String name = (it.getProduct() != null && it.getProduct().getName() != null)
                            ? it.getProduct().getName() : "Produk";
                    sb.append(name).append(" x").append(it.getQuantity());
                    if (i < items.size() - 1) sb.append(", ");
                }
                tvItems.setText(sb.toString());
            } else {
                tvItems.setText("-");
            }
        }
    }
}
