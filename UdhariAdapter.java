package com.maya.jayantitraders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UdhariAdapter extends RecyclerView.Adapter<UdhariAdapter.UdhariViewHolder> {

    private final List<Udhari> udhariList;
    private final OnSendButtonClickListener onSendButtonClickListener;
    private final OnPayButtonClickListener onPayButtonClickListener;

    public interface OnSendButtonClickListener {
        void onSendButtonClick(int position);
    }

    public interface OnPayButtonClickListener {
        void onPayButtonClick(int position);
    }

    public UdhariAdapter(List<Udhari> udhariList, OnSendButtonClickListener onSendButtonClickListener, OnPayButtonClickListener onPayButtonClickListener) {
        this.udhariList = udhariList;
        this.onSendButtonClickListener = onSendButtonClickListener;
        this.onPayButtonClickListener = onPayButtonClickListener;
    }

    @NonNull
    @Override
    public UdhariViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_udhari, parent, false);
        return new UdhariViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UdhariViewHolder holder, int position) {
        Udhari currentItem = udhariList.get(position);
        holder.customerName.setText(currentItem.getCustomerName());
        holder.remainingAmount.setText(String.valueOf(currentItem.getRemainingAmount()));
    }

    @Override
    public int getItemCount() {
        return udhariList.size();
    }

    class UdhariViewHolder extends RecyclerView.ViewHolder {
        TextView customerName;
        TextView remainingAmount;
        ImageButton sendButton;
        ImageButton payButton;

        UdhariViewHolder(@NonNull View itemView) {
            super(itemView);
            customerName = itemView.findViewById(R.id.udhari_customer_name);
            remainingAmount = itemView.findViewById(R.id.udhari_remaining_amount);
            sendButton = itemView.findViewById(R.id.button_send_udhari);
            payButton = itemView.findViewById(R.id.button_pay_udhari);

            sendButton.setOnClickListener(v -> {
                if (onSendButtonClickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        onSendButtonClickListener.onSendButtonClick(position);
                    }
                }
            });

            payButton.setOnClickListener(v -> {
                if (onPayButtonClickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        onPayButtonClickListener.onPayButtonClick(position);
                    }
                }
            });
        }
    }
}
