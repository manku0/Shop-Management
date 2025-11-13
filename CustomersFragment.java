package com.maya.jayantitraders;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomersFragment extends Fragment implements CustomerAdapter.OnCustomerClickListener {

    private RecyclerView recyclerView;
    private CustomerAdapter adapter;
    private final List<Customer> customerList = new ArrayList<>();
    private final List<Customer> filteredList = new ArrayList<>();
    private SearchView searchView;

    private final Map<String, Customer> customerMap = new LinkedHashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_customers, container, false);

        recyclerView = view.findViewById(R.id.customers_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CustomerAdapter(filteredList, this);
        recyclerView.setAdapter(adapter);

        searchView = view.findViewById(R.id.search_view_customers);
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

        loadCustomerData();

        return view;
    }

    private void loadCustomerData() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Sales");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                customerMap.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String customerName = snapshot.child("customerName").getValue(String.class);
                    String customerMobile = snapshot.child("customerMobile").getValue(String.class);
                    String customerAddress = snapshot.child("customerAddress").getValue(String.class);
                    String date = snapshot.child("date").getValue(String.class);
                    Double purchaseAmount = snapshot.child("total").getValue(Double.class);

                    if (purchaseAmount == null) {
                        purchaseAmount = 0.0;
                    }

                    if (customerName != null && !customerName.isEmpty()) {
                        customerMap.put(customerName, new Customer(customerName, customerMobile, customerAddress, date, purchaseAmount));
                    }
                }
                customerList.clear();
                customerList.addAll(customerMap.values());
                Collections.reverse(customerList);
                filter("");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Failed to load customer data: " + databaseError.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(customerList);
        } else {
            text = text.toLowerCase();
            for (Customer customer : customerList) {
                if (customer.getName().toLowerCase().contains(text) || customer.getMobile().toLowerCase().contains(text)) {
                    filteredList.add(customer);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onCustomerClick(int position) {
        if (position >= 0 && position < filteredList.size()) {
            Customer selectedCustomer = filteredList.get(position);
            showPurchaseHistoryDialog(selectedCustomer);
        }
    }

    private void showPurchaseHistoryDialog(Customer customer) {
        DatabaseReference salesRef = FirebaseDatabase.getInstance().getReference("Sales");
        salesRef.orderByChild("customerName").equalTo(customer.getName()).get().addOnCompleteListener(task -> {
            if (getContext() == null) {
                return; // Fragment not attached
            }
            if (task.isSuccessful()) {
                List<Bill> bills = new ArrayList<>();
                DataSnapshot dataSnapshot = task.getResult();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        try {
                            Log.d("PurchaseHistory", "Raw bill data: " + snapshot.getValue());
                            Bill bill = snapshot.getValue(Bill.class);
                            if (bill != null) {
                                bills.add(bill);
                            } else {
                                Log.w("PurchaseHistory", "Bill object is null after deserialization.");
                            }
                        } catch (Exception e) {
                            Log.e("PurchaseHistory", "Error deserializing bill", e);
                        }
                    }
                }

                if (bills.isEmpty()) {
                    Toast.makeText(getContext(), "No purchase history found for " + customer.getName(), Toast.LENGTH_SHORT).show();
                    return;
                }

                StringBuilder historyText = new StringBuilder();
                historyText.append("Address: ").append(customer.getAddress()).append(" \n");
                for (Bill bill : bills) {
                    historyText.append("Date: ").append(bill.getDate()).append(" \n");

                    if (bill.getItems() != null && !bill.getItems().isEmpty()) {
                        historyText.append("Items: ");
                        for (SalesItem item : bill.getItems()) {
                            historyText.append("- ").append(item.getName())
                                    .append(" (Qty: ").append(item.getQuantity())
                                    .append(", Price: ".concat(String.valueOf(item.getPrice()))).append("\n\n");
                        }
                        historyText.append(" \n");
                    }

                    double total = bill.getTotal();
                    double payment = bill.getPayment();
                    double remaining = total - payment;

                    historyText.append("Total Amount: ".concat(String.valueOf(total))).append(" \n");
                    historyText.append("Paid Amount: ".concat(String.valueOf(payment))).append(" \n");
                    historyText.append("Remaining Amount: ".concat(String.valueOf(remaining))).append(" \n");
                    historyText.append("--------------------------------- ");
                }


                AlertDialog dialog = new AlertDialog.Builder(requireContext())
                        .setTitle(customer.getName() + "'s Purchase History")
                        .setMessage(historyText.toString())
                        .setPositiveButton("Send", (d, which) -> sendSms(customer, historyText.toString()))
                        .setNegativeButton("Close", (d, which) -> d.dismiss())
                        .create();

                dialog.setOnShowListener(d -> {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.GREEN);
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.RED);
                });

                dialog.show();

            } else {
                String errorMessage = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                Toast.makeText(getContext(), "Failed to load purchase history: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendSms(Customer customer, String purchaseHistory) {
        if (customer == null) {
            Toast.makeText(getContext(), "No customer to send.", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder smsBody = new StringBuilder();
        smsBody.append("Hello ").append(customer.getName()).append(", ");
        smsBody.append("Here is your purchase history: ");
        smsBody.append(purchaseHistory);
        smsBody.append("Thank You , JAYANTI TRADERS ");

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse("smsto:" + customer.getMobile()));
        intent.putExtra("sms_body", smsBody.toString());

        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(getContext(), "No SMS app found.", Toast.LENGTH_SHORT).show();
        }
    }
}
