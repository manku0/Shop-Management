package com.maya.jayantitraders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PurchaseFragment extends Fragment {

    private Spinner itemSpinner;
    private EditText itemCompanyEditText, itemQuantityEditText, itemSizeEditText, itemPriceEditText;
    private Button addPurchaseButton, addNewItemButton;
    private DatabaseReference databaseReference;
    private ArrayAdapter<String> spinnerAdapter;
    private final List<String> items = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_purchase, container, false);

        itemSpinner = view.findViewById(R.id.spinner_item_name);
        itemCompanyEditText = view.findViewById(R.id.edit_text_item_company);
        itemQuantityEditText = view.findViewById(R.id.edit_text_item_quantity);
        itemSizeEditText = view.findViewById(R.id.edit_text_item_size);
        itemPriceEditText = view.findViewById(R.id.edit_text_item_price);
        addPurchaseButton = view.findViewById(R.id.button_add_purchase);
        addNewItemButton = view.findViewById(R.id.button_add_new_item);

        databaseReference = FirebaseDatabase.getInstance().getReference("Purchases");

        items.add("Cement");
        items.add("Gitty");
        items.add("Balu");
        items.add("Gate");
        items.add("Pipe");
        items.add("Road");

        spinnerAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, items);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        itemSpinner.setAdapter(spinnerAdapter);

        itemSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedItem = items.get(position);
                if (selectedItem.equals("Balu") || selectedItem.equals("Gitty")) {
                    itemCompanyEditText.setVisibility(View.GONE);
                    itemSizeEditText.setVisibility(View.GONE);
                } else {
                    itemCompanyEditText.setVisibility(View.VISIBLE);
                    itemSizeEditText.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        addNewItemButton.setOnClickListener(v -> showAddNewItemDialog());

        addPurchaseButton.setOnClickListener(v -> addPurchase());

        return view;
    }

    private void showAddNewItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Add New Item");

        final EditText input = new EditText(getContext());
        input.setHint("Enter new item name");
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String newItem = input.getText().toString().trim();
            if (!newItem.isEmpty()) {
                items.add(newItem);
                spinnerAdapter.notifyDataSetChanged();
                itemSpinner.setSelection(items.size() - 1);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void addPurchase() {
        String itemName = itemSpinner.getSelectedItem().toString();
        String itemCompany = itemCompanyEditText.getText().toString().trim();
        String itemQuantityStr = itemQuantityEditText.getText().toString().trim();
        String itemSize = itemSizeEditText.getText().toString().trim();
        String itemPriceStr = itemPriceEditText.getText().toString().trim();

        if (itemQuantityStr.isEmpty() || itemPriceStr.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double itemQuantity = Double.parseDouble(itemQuantityStr);
        double itemPrice = Double.parseDouble(itemPriceStr);

        String purchaseId = databaseReference.push().getKey();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Purchase purchase = new Purchase();
        purchase.setItem(itemName);
        purchase.setQuantity(itemQuantity);
        purchase.setPrice(itemPrice);
        purchase.setDate(date);

        if (!itemCompany.isEmpty()) {
            purchase.setCompany(itemCompany);
        }

        if (!itemSize.isEmpty()) {
            purchase.setSize(itemSize);
        }

        if (purchaseId != null) {
            databaseReference.child(purchaseId).setValue(purchase).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(getContext(), "Purchase added successfully", Toast.LENGTH_SHORT).show();
                    clearForm();
                } else {
                    Toast.makeText(getContext(), "Failed to add purchase", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void clearForm() {
        itemCompanyEditText.setText("");
        itemQuantityEditText.setText("");
        itemSizeEditText.setText("");
        itemPriceEditText.setText("");
        itemSpinner.setSelection(0);
    }
}
