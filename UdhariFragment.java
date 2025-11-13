package com.maya.jayantitraders;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import java.util.List;
import java.util.Locale;

public class UdhariFragment extends Fragment implements UdhariAdapter.OnSendButtonClickListener, UdhariAdapter.OnPayButtonClickListener {

    private RecyclerView recyclerView;
    private UdhariAdapter adapter;
    private final List<Udhari> udhariList = new ArrayList<>();
    private final List<Udhari> filteredList = new ArrayList<>();
    private SearchView searchView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_udhari, container, false);

        recyclerView = view.findViewById(R.id.udhari_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UdhariAdapter(filteredList, this, this);
        recyclerView.setAdapter(adapter);

        searchView = view.findViewById(R.id.search_view_udhari);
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

        loadUdhariData();

        return view;
    }

    private void loadUdhariData() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Sales");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                udhariList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String saleId = snapshot.getKey();
                    String customerName = snapshot.child("customerName").getValue(String.class);
                    String customerMobile = snapshot.child("customerMobile").getValue(String.class);
                    Double total = snapshot.child("total").getValue(Double.class);
                    Double payment = snapshot.child("payment").getValue(Double.class);

                    if (customerName != null && customerMobile != null && total != null && payment != null) {
                        double remainingAmount = total - payment;
                        if (remainingAmount > 0.01) { // Use a small epsilon for double comparison
                            udhariList.add(new Udhari(saleId, customerName, remainingAmount, customerMobile));
                        }
                    }
                }
                // After loading, apply the current filter
                if (searchView != null) {
                    filter(searchView.getQuery().toString());
                } else {
                    filter("");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                if(getContext() != null) {
                    Toast.makeText(getContext(), "Failed to load Udhari data.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void filter(String text) {
        filteredList.clear();
        if (text.isEmpty()) {
            filteredList.addAll(udhariList);
        } else {
            String lowerCaseQuery = text.toLowerCase(Locale.getDefault());
            for (Udhari udhari : udhariList) {
                if (udhari.getCustomerName().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    filteredList.add(udhari);
                }
            }
        }
        if(adapter != null){
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onSendButtonClick(int position) {
        if (position >= 0 && position < filteredList.size()) {
            Udhari selectedUdhari = filteredList.get(position);
            String message = "Greetings from Jayanti Traders\n\n" + "Dear " + selectedUdhari.getCustomerName() + ", your remaining balance is " + String.format(Locale.US, "%.2f", selectedUdhari.getRemainingAmount());
            String phone = selectedUdhari.getCustomerMobile();

            if (phone == null || phone.trim().isEmpty()) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Customer mobile number is missing.", Toast.LENGTH_SHORT).show();
                }
                return;
            }

            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone));
            intent.putExtra("sms_body", message);

            if (getActivity() != null && intent.resolveActivity(getActivity().getPackageManager()) != null) {
                startActivity(intent);
            } else {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "No SMS app found.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    @Override
    public void onPayButtonClick(int position) {
        if (position >= 0 && position < filteredList.size()) {
            Udhari selectedUdhari = filteredList.get(position);

            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Pay Remaining Balance");
            builder.setMessage("Remaining Balance: " + String.format(Locale.US, "%.2f", selectedUdhari.getRemainingAmount()));

            final EditText input = new EditText(requireContext());
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            input.setHint("Enter amount");
            builder.setView(input);

            builder.setPositiveButton("Pay", (dialog, which) -> {
                String amountStr = input.getText().toString();
                if (!amountStr.isEmpty()) {
                    try {
                        double paidAmount = Double.parseDouble(amountStr);
                        if (paidAmount <= 0) {
                            Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updatePayment(selectedUdhari, paidAmount);
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Amount cannot be empty", Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

            AlertDialog dialog = builder.create();
            dialog.show();

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.GREEN);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.RED);
        }
    }

    private void updatePayment(Udhari udhari, double paidAmount) {
        DatabaseReference saleRef = FirebaseDatabase.getInstance().getReference("Sales").child(udhari.getSaleId());
        saleRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                DataSnapshot snapshot = task.getResult();
                Double currentPayment = snapshot.child("payment").getValue(Double.class);
                Double total = snapshot.child("total").getValue(Double.class);

                if (currentPayment == null || total == null) {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Failed to read payment details.", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }

                double newPaymentValue = currentPayment + paidAmount;

                if (newPaymentValue > total) {
                    newPaymentValue = total;
                }
                final double finalNewPayment = newPaymentValue;

                saleRef.child("payment").setValue(finalNewPayment).addOnCompleteListener(updateTask -> {
                    if (updateTask.isSuccessful()) {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Payment Successful!", Toast.LENGTH_SHORT).show();
                        }
                        double newRemaining = total - finalNewPayment;
                        if (newRemaining <= 0.01) {
                            showGreetingDialog(udhari);
                        } else {
                            new AlertDialog.Builder(requireContext())
                                    .setTitle("Payment Updated")
                                    .setMessage("Paid: " + String.format(Locale.US, "%.2f", paidAmount) + "\nNew Remaining Balance: " + String.format(Locale.US, "%.2f", newRemaining))
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    } else {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Payment update failed.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } else {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Failed to fetch sale details.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showGreetingDialog(Udhari udhari) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Payment Complete")
                .setMessage("Congratulations! You have paid all your remaining balance.")
                .setPositiveButton("Send Greeting", (dialog, which) -> {
                    String message = "Greetings from Jayanti Traders\n\nDear " + udhari.getCustomerName() + ", thank you for paying all your remaining balance.";
                    String phone = udhari.getCustomerMobile();

                    if (phone == null || phone.trim().isEmpty()) {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Customer mobile not available.", Toast.LENGTH_SHORT).show();
                        }
                        return;
                    }

                    Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone));
                    intent.putExtra("sms_body", message);

                    if (getActivity() != null && intent.resolveActivity(getActivity().getPackageManager()) != null) {
                        startActivity(intent);
                    } else {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "No SMS app found.", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Close", null);

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.GREEN);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.RED);
    }
}
