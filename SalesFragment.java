package com.maya.jayantitraders;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SalesFragment extends Fragment implements SalesAdapter.OnItemRemoveListener {

    private RecyclerView recyclerView;
    private SalesAdapter adapter;
    private final List<SalesItem> salesList = new ArrayList<>();
    private final List<Purchase> stockItems = new ArrayList<>();
    private TextView totalTextView, remainingTextView;
    private EditText customerNameEditText, customerMobileEditText, customerAddressEditText;
    private EditText labourCostEditText, transportationChargeEditText, paymentEditText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sales, container, false);

        recyclerView = view.findViewById(R.id.sales_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SalesAdapter(salesList, this);
        recyclerView.setAdapter(adapter);

        Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        LayoutAnimationController controller = new LayoutAnimationController(animation);
        recyclerView.setLayoutAnimation(controller);

        totalTextView = view.findViewById(R.id.text_view_total);
        remainingTextView = view.findViewById(R.id.text_view_remaining);
        customerNameEditText = view.findViewById(R.id.edit_text_customer_name);
        customerMobileEditText = view.findViewById(R.id.edit_text_customer_mobile);
        customerAddressEditText = view.findViewById(R.id.edit_text_customer_address);
        labourCostEditText = view.findViewById(R.id.edit_text_labour_cost);
        transportationChargeEditText = view.findViewById(R.id.edit_text_transportation_charge);
        paymentEditText = view.findViewById(R.id.edit_text_payment);

        Button addItemButton = view.findViewById(R.id.button_add_item);
        addItemButton.setOnClickListener(v -> showAddItemDialog());

        Button generateBillButton = view.findViewById(R.id.button_generate_bill);
        generateBillButton.setOnClickListener(v -> generateBill());

        CardView customerCardView = view.findViewById(R.id.customer_card_view);

        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in);
        customerCardView.startAnimation(fadeIn);
        generateBillButton.startAnimation(fadeIn);

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateTotal();
            }
        };

        labourCostEditText.addTextChangedListener(textWatcher);
        transportationChargeEditText.addTextChangedListener(textWatcher);
        paymentEditText.addTextChangedListener(textWatcher);

        loadStockItems();

        return view;
    }

    private void loadStockItems() {
        DatabaseReference stockRef = FirebaseDatabase.getInstance().getReference("Purchases");
        stockRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                stockItems.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Purchase purchase = snapshot.getValue(Purchase.class);
                    if (purchase != null) {
                        purchase.setPurchaseId(snapshot.getKey());
                        stockItems.add(purchase);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(getContext(), "Failed to load stock items.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddItemDialog() {
        if (stockItems.isEmpty()) {
            Toast.makeText(getContext(), "No stock items available. Please add a purchase first.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_sale_item, null);
        builder.setView(dialogView);

        Spinner itemSpinner = dialogView.findViewById(R.id.spinner_sale_item);
        EditText quantityEditText = dialogView.findViewById(R.id.edit_text_sale_quantity);
        EditText priceEditText = dialogView.findViewById(R.id.edit_text_sale_price);

        LinearLayout gatePipeRoadLayout = dialogView.findViewById(R.id.gate_pipe_road_layout);
        Spinner sizeSpinner = dialogView.findViewById(R.id.spinner_size);
        Spinner companySpinner = dialogView.findViewById(R.id.spinner_company);

        LinearLayout baluGittyLayout = dialogView.findViewById(R.id.balu_gitty_layout);
        CheckBox cftCheckBox = dialogView.findViewById(R.id.checkbox_cft);
        CheckBox trollyCheckBox = dialogView.findViewById(R.id.checkbox_trolly);

        List<String> itemNames = new ArrayList<>();
        for (Purchase purchase : stockItems) {
            if (!itemNames.contains(purchase.getItem())) {
                itemNames.add(purchase.getItem());
            }
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, itemNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        itemSpinner.setAdapter(spinnerAdapter);

        itemSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = itemNames.get(position);
                if (selectedItem.equalsIgnoreCase("Road") || selectedItem.equalsIgnoreCase("Gate") || selectedItem.equalsIgnoreCase("Pipe") || selectedItem.equalsIgnoreCase("Cement")) {
                    gatePipeRoadLayout.setVisibility(View.VISIBLE);
                    baluGittyLayout.setVisibility(View.GONE);
                    if (selectedItem.equalsIgnoreCase("Cement")) {
                        sizeSpinner.setVisibility(View.GONE);
                    } else {
                        sizeSpinner.setVisibility(View.VISIBLE);
                        populateSizeSpinner(selectedItem, sizeSpinner);
                    }
                    populateCompanySpinner(selectedItem, companySpinner);
                } else if (selectedItem.equalsIgnoreCase("Balu") || selectedItem.equalsIgnoreCase("Gitty")) {
                    gatePipeRoadLayout.setVisibility(View.GONE);
                    baluGittyLayout.setVisibility(View.VISIBLE);
                } else {
                    gatePipeRoadLayout.setVisibility(View.GONE);
                    baluGittyLayout.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        cftCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                trollyCheckBox.setChecked(false);
            }
        });

        trollyCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cftCheckBox.setChecked(false);
            }
        });

        builder.setPositiveButton("Add", (dialog, which) -> {
            String itemName = itemSpinner.getSelectedItem().toString();
            String quantityStr = quantityEditText.getText().toString();
            String priceStr = priceEditText.getText().toString();

            if (!quantityStr.isEmpty() && !priceStr.isEmpty()) {
                double quantity = Double.parseDouble(quantityStr);
                double price = Double.parseDouble(priceStr);
                Purchase selectedPurchase = null;

                if (itemName.equalsIgnoreCase("Road") || itemName.equalsIgnoreCase("Gate") || itemName.equalsIgnoreCase("Pipe") || itemName.equalsIgnoreCase("Cement")) {
                    if (companySpinner.getSelectedItem() == null) {
                        Toast.makeText(getContext(), "Please select a company.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String company = companySpinner.getSelectedItem().toString();
                    if (itemName.equalsIgnoreCase("Cement")) {
                        for (Purchase purchase : stockItems) {
                            if (purchase.getItem().equalsIgnoreCase(itemName) && purchase.getCompany().equals(company)) {
                                selectedPurchase = purchase;
                                break;
                            }
                        }
                        salesList.add(new SalesItem(itemName, quantity, price, null, company, selectedPurchase));
                    } else {
                        if (sizeSpinner.getSelectedItem() == null) {
                            Toast.makeText(getContext(), "Please select a size.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        String size = sizeSpinner.getSelectedItem().toString();
                        for (Purchase purchase : stockItems) {
                            if (purchase.getItem().equalsIgnoreCase(itemName) && purchase.getCompany().equals(company) && purchase.getSize().equals(size)) {
                                selectedPurchase = purchase;
                                break;
                            }
                        }
                        salesList.add(new SalesItem(itemName, quantity, price, size, company, selectedPurchase));
                    }
                } else if (itemName.equalsIgnoreCase("Balu") || itemName.equalsIgnoreCase("Gitty")) {
                    String measurementType = cftCheckBox.isChecked() ? "CFT" : "Trolly";
                    for (Purchase purchase : stockItems) {
                        if (purchase.getItem().equalsIgnoreCase(itemName)) {
                            selectedPurchase = purchase;
                            break;
                        }
                    }
                    salesList.add(new SalesItem(itemName, quantity, price, measurementType, selectedPurchase));
                } else {
                     for (Purchase purchase : stockItems) {
                        if (purchase.getItem().equalsIgnoreCase(itemName)) {
                            selectedPurchase = purchase;
                            break;
                        }
                    }
                    salesList.add(new SalesItem(itemName, quantity, price, selectedPurchase));
                }

                adapter.notifyDataSetChanged();
                updateTotal();
                recyclerView.scheduleLayoutAnimation();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.GREEN);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.RED);
    }

    private void populateSizeSpinner(String selectedItem, Spinner sizeSpinner) {
        List<String> sizes = new ArrayList<>();
        for (Purchase purchase : stockItems) {
            if (purchase.getItem().equalsIgnoreCase(selectedItem) && purchase.getSize() != null && !sizes.contains(purchase.getSize())) {
                sizes.add(purchase.getSize());
            }
        }
        ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, sizes);
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sizeSpinner.setAdapter(sizeAdapter);
    }

    private void populateCompanySpinner(String selectedItem, Spinner companySpinner) {
        List<String> companies = new ArrayList<>();
        for (Purchase purchase : stockItems) {
            if (purchase.getItem().equalsIgnoreCase(selectedItem) && purchase.getCompany() != null && !companies.contains(purchase.getCompany())) {
                companies.add(purchase.getCompany());
            }
        }
        ArrayAdapter<String> companyAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, companies);
        companyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        companySpinner.setAdapter(companyAdapter);
    }

    @Override
    public void onItemRemove(int position) {
        salesList.remove(position);
        adapter.notifyItemRemoved(position);
        adapter.notifyItemRangeChanged(position, salesList.size());
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (SalesItem item : salesList) {
            total += item.getQuantity() * item.getPrice();
        }

        double labourCost = 0;
        try {
            labourCost = Double.parseDouble(labourCostEditText.getText().toString());
        } catch (NumberFormatException e) {
            // Ignore
        }

        double transportationCharge = 0;
        try {
            transportationCharge = Double.parseDouble(transportationChargeEditText.getText().toString());
        } catch (NumberFormatException e) {
            // Ignore
        }

        double payment = 0;
        try {
            payment = Double.parseDouble(paymentEditText.getText().toString());
        } catch (NumberFormatException e) {
            // Ignore
        }

        double finalTotal = total + labourCost + transportationCharge;
        double remaining = finalTotal - payment;

        totalTextView.setText(String.format(Locale.getDefault(), "Total: ₹%.2f", finalTotal));
        remainingTextView.setText(String.format(Locale.getDefault(), "Remaining: ₹%.2f", remaining));
    }

    private void generateBill() {
        String customerName = customerNameEditText.getText().toString().trim();
        String customerMobile = customerMobileEditText.getText().toString().trim();
        String customerAddress = customerAddressEditText.getText().toString().trim();

        if (customerName.isEmpty() || salesList.isEmpty()) {
            Toast.makeText(getContext(), "Please add items and customer name.", Toast.LENGTH_SHORT).show();
            return;
        }

        double labourCost = 0;
        try {
            labourCost = Double.parseDouble(labourCostEditText.getText().toString());
        } catch (NumberFormatException e) {
            // Ignore
        }

        double transportationCharge = 0;
        try {
            transportationCharge = Double.parseDouble(transportationChargeEditText.getText().toString());
        } catch (NumberFormatException e) {
            // Ignore
        }

        double payment = 0;
        try {
            payment = Double.parseDouble(paymentEditText.getText().toString());
        } catch (NumberFormatException e) {
            // Ignore
        }

        double total = 0;
        for (SalesItem item : salesList) {
            total += item.getQuantity() * item.getPrice();
        }
        double finalTotal = total + labourCost + transportationCharge;
        double remaining = finalTotal - payment;

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        DatabaseReference salesRef = FirebaseDatabase.getInstance().getReference("Sales");
        String saleId = salesRef.push().getKey();

        Bill bill = new Bill(customerName, customerMobile, customerAddress, date, salesList, labourCost, transportationCharge, finalTotal, payment);

        if (saleId != null) {
            salesRef.child(saleId).setValue(bill).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    if (remaining > 0) {
                        DatabaseReference udhariRef = FirebaseDatabase.getInstance().getReference("Udhari");
                        String udhariId = udhariRef.push().getKey();
                        if (udhariId != null) {
                            Udhari udhari = new Udhari(saleId, customerName, remaining, customerMobile);
                            udhariRef.child(udhariId).setValue(udhari);
                        }
                    }

                    updateStock();

                    Toast.makeText(getContext(), "Bill generated successfully.", Toast.LENGTH_SHORT).show();
                    clearForm();
                } else {
                    Toast.makeText(getContext(), "Failed to generate bill.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateStock() {
        DatabaseReference stockRef = FirebaseDatabase.getInstance().getReference("Purchases");
        for (SalesItem item : salesList) {
            Purchase purchase = item.getPurchase();
            if (purchase != null && purchase.getPurchaseId() != null) {
                double newQuantity = purchase.getQuantity() - item.getQuantity();
                stockRef.child(purchase.getPurchaseId()).child("quantity").setValue(newQuantity);
            }
        }
    }

    private void clearForm() {
        customerNameEditText.setText("");
        customerMobileEditText.setText("");
        customerAddressEditText.setText("");
        labourCostEditText.setText("");
        transportationChargeEditText.setText("");
        paymentEditText.setText("");
        salesList.clear();
        adapter.notifyDataSetChanged();
        updateTotal();
    }
}