package com.maya.jayantitraders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

import java.util.ArrayList;
import java.util.List;

public class StockFragment extends Fragment {

    private RecyclerView recyclerView;
    private StockAdapter adapter;
    private final List<StockItem> stockList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stock, container, false);

        recyclerView = view.findViewById(R.id.stock_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StockAdapter(stockList);
        recyclerView.setAdapter(adapter);

        loadStockData();

        return view;
    }

    private void loadStockData() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Purchases");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                stockList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String itemName = snapshot.child("item").getValue(String.class);
                    Double quantityObject = snapshot.child("quantity").getValue(Double.class);
                    double quantity = (quantityObject != null) ? quantityObject : 0.0;
                    String size = snapshot.child("size").getValue(String.class);
                    String company = snapshot.child("company").getValue(String.class);
                    Double priceObject = snapshot.child("price").getValue(Double.class);
                    double price = (priceObject != null) ? priceObject : 0.0;

                    if (itemName != null) {
                        stockList.add(new StockItem(itemName, quantity, size, company, price));
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors.
            }
        });
    }
}
