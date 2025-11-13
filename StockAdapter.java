package com.maya.jayantitraders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.StockViewHolder> {

    private final List<StockItem> stockList;

    public StockAdapter(List<StockItem> stockList) {
        this.stockList = stockList;
    }

    @NonNull
    @Override
    public StockViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stock, parent, false);
        return new StockViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StockViewHolder holder, int position) {
        StockItem currentItem = stockList.get(position);
        holder.itemName.setText(currentItem.getName());
        holder.itemQuantity.setText(String.valueOf(currentItem.getQuantity()));
        holder.itemPrice.setText(String.valueOf(currentItem.getPrice()));

        if (currentItem.getSize() != null && !currentItem.getSize().isEmpty()) {
            holder.itemSize.setText("Size: " + currentItem.getSize());
            holder.itemSize.setVisibility(View.VISIBLE);
        } else {
            holder.itemSize.setVisibility(View.GONE);
        }

        if (currentItem.getCompany() != null && !currentItem.getCompany().isEmpty()) {
            holder.itemCompany.setText("Company: " + currentItem.getCompany());
            holder.itemCompany.setVisibility(View.VISIBLE);
        } else {
            holder.itemCompany.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return stockList.size();
    }

    static class StockViewHolder extends RecyclerView.ViewHolder {
        TextView itemName;
        TextView itemQuantity;
        TextView itemSize;
        TextView itemCompany;
        TextView itemPrice;


        StockViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.item_name);
            itemQuantity = itemView.findViewById(R.id.item_quantity);
            itemSize = itemView.findViewById(R.id.item_size);
            itemCompany = itemView.findViewById(R.id.item_company);
            itemPrice = itemView.findViewById(R.id.item_price);

        }
    }
}
