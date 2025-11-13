package com.maya.jayantitraders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.appcompat.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DailyRegisterFragment extends Fragment {

    private RecyclerView recyclerView;
    private DailyRegisterAdapter adapter;
    private final List<DailyRegisterItem> dailyRegisterItems = new ArrayList<>();
    private final List<DailyRegisterItem> fullDailyRegisterItems = new ArrayList<>();
    private final Map<String, DailyRegisterItem> dailyRegisterMap = new HashMap<>();
    private SearchView searchView;

    public DailyRegisterFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_daily_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.daily_register_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DailyRegisterAdapter(dailyRegisterItems);
        recyclerView.setAdapter(adapter);

        searchView = view.findViewById(R.id.date_search_view);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        Button monthlySalesButton = view.findViewById(R.id.monthly_sales_button);
        monthlySalesButton.setOnClickListener(v -> showMonthlySales());

        fetchData();
    }

    private void filter(String text) {
        dailyRegisterItems.clear();
        if (text.isEmpty()) {
            dailyRegisterItems.addAll(fullDailyRegisterItems);
        } else {
            List<DailyRegisterItem> filteredList = new ArrayList<>();
            for (DailyRegisterItem item : fullDailyRegisterItems) {
                try {
                    Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(item.getDate());
                    String formattedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date);
                    if (formattedDate.contains(text)) {
                        filteredList.add(item);
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            dailyRegisterItems.addAll(filteredList);
        }
        adapter.notifyDataSetChanged();
    }

    private void showMonthlySales() {
        Calendar calendar = Calendar.getInstance();
        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(calendar.getTime());
        double monthlySales = 0;
        for (DailyRegisterItem item : fullDailyRegisterItems) {
            if (item.getDate().startsWith(currentMonth)) {
                monthlySales += item.getTotalSales();
            }
        }
        Toast.makeText(getContext(), String.format(Locale.getDefault(), "Total sales for %s: %.2f", currentMonth, monthlySales), Toast.LENGTH_LONG).show();
    }

    private void fetchData() {
        DatabaseReference salesRef = FirebaseDatabase.getInstance().getReference("Sales");
        salesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                dailyRegisterMap.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Sale sale = snapshot.getValue(Sale.class);
                    if (sale != null && sale.getDate() != null) {
                        String date = sale.getDate().substring(0, 10); // Extract yyyy-MM-dd
                        DailyRegisterItem item = dailyRegisterMap.get(date);
                        if (item == null) {
                            item = new DailyRegisterItem(date, 0, 0, 0, 0);
                            dailyRegisterMap.put(date, item);
                        }
                        double currentSales = item.getTotalSales() + sale.getTotal();
                        double currentRemaining = item.getRemainingAmount() + (sale.getTotal() - sale.getPayment());
                        dailyRegisterMap.put(date, new DailyRegisterItem(date, currentSales, item.getTotalPurchases(), item.getProfit(), currentRemaining));
                    }
                }
                fetchPurchasesData();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors.
            }
        });
    }

    private void fetchPurchasesData() {
        DatabaseReference purchasesRef = FirebaseDatabase.getInstance().getReference("Purchases");
        purchasesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Purchase purchase = snapshot.getValue(Purchase.class);
                    if (purchase != null && purchase.getDate() != null) {
                        String date = purchase.getDate().substring(0, 10); // Extract yyyy-MM-dd
                        DailyRegisterItem item = dailyRegisterMap.get(date);
                        if (item == null) {
                            item = new DailyRegisterItem(date, 0, 0, 0, 0);
                            dailyRegisterMap.put(date, item);
                        }
                        double currentPurchases = item.getTotalPurchases() + (purchase.getPrice() * purchase.getQuantity());
                        dailyRegisterMap.put(date, new DailyRegisterItem(date, item.getTotalSales(), currentPurchases, item.getProfit(), item.getRemainingAmount()));
                    }
                }
                updateUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors.
            }
        });
    }

    private void updateUI() {
        fullDailyRegisterItems.clear();
        for (DailyRegisterItem item : dailyRegisterMap.values()) {
            double profit = item.getTotalSales() - item.getTotalPurchases();
            fullDailyRegisterItems.add(new DailyRegisterItem(item.getDate(), item.getTotalSales(), item.getTotalPurchases(), profit, item.getRemainingAmount()));
        }
        Collections.sort(fullDailyRegisterItems, (o1, o2) -> o2.getDate().compareTo(o1.getDate())); // Sort by date descending

        dailyRegisterItems.clear();
        dailyRegisterItems.addAll(fullDailyRegisterItems);

        adapter.notifyDataSetChanged();
    }
}
