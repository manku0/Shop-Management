package com.maya.jayantitraders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {

    private final List<Customer> customerList;
    private final OnCustomerClickListener onCustomerClickListener;

    public interface OnCustomerClickListener {
        void onCustomerClick(int position);
    }

    public CustomerAdapter(List<Customer> customerList, OnCustomerClickListener onCustomerClickListener) {
        this.customerList = customerList;
        this.onCustomerClickListener = onCustomerClickListener;
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_customer, parent, false);
        return new CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        Customer currentItem = customerList.get(position);
        holder.customerName.setText(currentItem.getName());
        holder.customerMobile.setText(currentItem.getMobile());
        holder.customerAddress.setText(currentItem.getAddress());
        holder.customerDate.setText(currentItem.getDate());
        holder.customerPurchaseAmount.setText(String.valueOf(currentItem.getPurchaseAmount()));
    }

    @Override
    public int getItemCount() {
        return customerList.size();
    }

    class CustomerViewHolder extends RecyclerView.ViewHolder {
        TextView customerName;
        TextView customerMobile;
        TextView customerAddress;
        TextView customerDate;
        TextView customerPurchaseAmount;

        CustomerViewHolder(@NonNull View itemView) {
            super(itemView);
            customerName = itemView.findViewById(R.id.customer_name);
            customerMobile = itemView.findViewById(R.id.customer_mobile);
            customerAddress = itemView.findViewById(R.id.customer_address);
            customerDate = itemView.findViewById(R.id.customer_date);
            customerPurchaseAmount = itemView.findViewById(R.id.customer_purchase_amount);

            itemView.setOnClickListener(v -> {
                if (onCustomerClickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        onCustomerClickListener.onCustomerClick(position);
                    }
                }
            });
        }
    }
}
