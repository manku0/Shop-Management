package com.maya.jayantitraders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DailyRegisterAdapter extends RecyclerView.Adapter<DailyRegisterAdapter.ViewHolder> {

    private final List<DailyRegisterItem> dailyRegisterItems;

    public DailyRegisterAdapter(List<DailyRegisterItem> dailyRegisterItems) {
        this.dailyRegisterItems = dailyRegisterItems;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.daily_register_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyRegisterItem item = dailyRegisterItems.get(position);

        String formattedDate = item.getDate(); // Default to original date
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(item.getDate());
            if (date != null) {
                formattedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        holder.dateTextView.setText(formattedDate);

        holder.totalSalesTextView.setText(String.format(Locale.getDefault(), "Total Sales: %.2f", item.getTotalSales()));
        holder.totalPurchasesTextView.setText(String.format(Locale.getDefault(), "Total Purchases: %.2f", item.getTotalPurchases()));
        holder.profitTextView.setText(String.format(Locale.getDefault(), "Profit: %.2f", item.getProfit()));
        holder.remainingAmountTextView.setText(String.format(Locale.getDefault(), "Remaining Amount: %.2f", item.getRemainingAmount()));
    }

    @Override
    public int getItemCount() {
        return dailyRegisterItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateTextView, totalSalesTextView, totalPurchasesTextView, profitTextView, remainingAmountTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateTextView = itemView.findViewById(R.id.date_text_view);
            totalSalesTextView = itemView.findViewById(R.id.total_sales_text_view);
            totalPurchasesTextView = itemView.findViewById(R.id.total_purchases_text_view);
            profitTextView = itemView.findViewById(R.id.profit_text_view);
            remainingAmountTextView = itemView.findViewById(R.id.remaining_amount_text_view);
        }
    }
}
