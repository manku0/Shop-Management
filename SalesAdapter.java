package com.maya.jayantitraders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SalesAdapter extends RecyclerView.Adapter<SalesAdapter.SalesViewHolder> {

    private final List<SalesItem> salesList;
    private final OnItemRemoveListener listener;

    public interface OnItemRemoveListener {
        void onItemRemove(int position);
    }

    public SalesAdapter(List<SalesItem> salesList, OnItemRemoveListener listener) {
        this.salesList = salesList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SalesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sale, parent, false);
        return new SalesViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SalesViewHolder holder, int position) {
        SalesItem currentItem = salesList.get(position);
        holder.itemNumber.setText(String.valueOf(position + 1) + ".");
        holder.itemName.setText(currentItem.getName());
        holder.itemQuantity.setText(String.valueOf(currentItem.getQuantity()));
        holder.itemPrice.setText(String.valueOf(currentItem.getPrice()));

        String details = "";
        if (currentItem.getName().equals("Balu") || currentItem.getName().equals("Gitty")) {
            details = currentItem.getMeasurementType();
        } else if (currentItem.getSize() != null && !currentItem.getSize().isEmpty() && currentItem.getCompany() != null && !currentItem.getCompany().isEmpty()) {
            details = "Size: " + currentItem.getSize() + ", Company: " + currentItem.getCompany();
        } else if (currentItem.getCompany() != null && !currentItem.getCompany().isEmpty()) {
            details = "Company: " + currentItem.getCompany();
        }

        if (!details.isEmpty()) {
            holder.itemDetails.setText(details);
            holder.itemDetails.setVisibility(View.VISIBLE);
        } else {
            holder.itemDetails.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return salesList.size();
    }

    class SalesViewHolder extends RecyclerView.ViewHolder {
        TextView itemNumber;
        TextView itemName;
        TextView itemQuantity;
        TextView itemPrice;
        TextView itemDetails;
        ImageButton removeItemButton;

        SalesViewHolder(@NonNull View itemView) {
            super(itemView);
            itemNumber = itemView.findViewById(R.id.sale_item_number);
            itemName = itemView.findViewById(R.id.sale_item_name);
            itemQuantity = itemView.findViewById(R.id.sale_item_quantity);
            itemPrice = itemView.findViewById(R.id.sale_item_price);
            itemDetails = itemView.findViewById(R.id.sale_item_details);
            removeItemButton = itemView.findViewById(R.id.button_remove_item);

            removeItemButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onItemRemove(position);
                }
            });
        }
    }
}
