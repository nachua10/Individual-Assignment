package com.example.individualassignment_2024222592;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class UpdateBillActivity extends AppCompatActivity {

    DataHelper dbHelper;

    Spinner updateMonth, updateRebate;
    EditText updateUsage;

    Button btnSaveUpdate, btnCancelUpdate;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        dbHelper = new DataHelper(this);

        // Connect XML components
        updateMonth = findViewById(R.id.updateMonth);
        updateUsage = findViewById(R.id.updateUsage);
        updateRebate = findViewById(R.id.updateRebate);

        btnSaveUpdate = findViewById(R.id.btnSaveUpdate);
        btnCancelUpdate = findViewById(R.id.btnCancelUpdate);

        // Get selected bill ID
        billId = getIntent().getIntExtra("id", -1);

        // Retrieve existing bill details
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM billhistory WHERE id = ?",
                new String[]{String.valueOf(billId)});

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);
            double usage = cursor.getDouble(2);
            double totalCharges = cursor.getDouble(3);
            double rebateAmount = cursor.getDouble(4);

            // Calculate rebate percentage
            double rebateRate = 0;

            if (totalCharges > 0) {
                rebateRate = (rebateAmount / totalCharges) * 100;
            }

            // Display existing information
            updateMonth.setSelection(getMonthPosition(month));

            updateUsage.setText(String.valueOf(usage));

            updateRebate.setSelection(getRebatePosition(rebateRate));
        }

        cursor.close();
        db.close();

        // Update button action
        btnSaveUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Get updated information
                String month = updateMonth.getSelectedItem().toString();
                String usageText = updateUsage.getText().toString().trim();
                String rebateText = updateRebate.getSelectedItem().toString();

                // Validate month
                if (month.equals("Select Month")) {
                    Toast.makeText(getApplicationContext(),
                            "Please select a month",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Validate electricity usage
                if (usageText.isEmpty()) {
                    updateUsage.setError("Please enter electricity usage");
                    return;
                }

                // Validate rebate
                if (rebateText.equals("Select Rebate")) {
                    Toast.makeText(getApplicationContext(),
                            "Please select a rebate",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                double usage = Double.parseDouble(usageText);

                if (usage <= 0 || usage > 1000) {
                    updateUsage.setError(
                            "Usage must be between 1 and 1000 kWh");
                    return;
                }

                // Get rebate percentage
                double rebateRate = Double.parseDouble(
                        rebateText.replace("%", ""));

                // Calculate electricity charges
                double totalCharges = calculateCharges(usage);

                // Calculate rebate amount
                double rebateAmount = totalCharges * rebateRate / 100;

                // Calculate final cost
                double finalCost = totalCharges - rebateAmount;

                // Update database
                SQLiteDatabase db = dbHelper.getWritableDatabase();

                ContentValues values = new ContentValues();

                values.put("month", month);
                values.put("usage", usage);
                values.put("totalCharges", totalCharges);
                values.put("rebateAmount", rebateAmount);
                values.put("finalCost", finalCost);

                int result = db.update("billhistory", values, "id = ?",
                        new String[]{String.valueOf(billId)});

                db.close();

                if (result > 0) {

                    Toast.makeText(getApplicationContext(),
                            "Bill updated successfully",
                            Toast.LENGTH_SHORT).show();

                    finish();

                } else {

                    Toast.makeText(getApplicationContext(),
                            "Unable to update bill",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Cancel button action
        btnCancelUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Find selected month position
    private int getMonthPosition(String month) {

        String[] months = getResources().getStringArray(R.array.month_list);

        for (int i = 0; i < months.length; i++) {

            if (months[i].equals(month)) {
                return i;
            }
        }

        return 0;
    }

    // Find selected rebate position
    private int getRebatePosition(double rebateRate) {

        String[] rebates = getResources().getStringArray(R.array.rebate_list);

        for (int i = 1; i < rebates.length; i++) {

            String rebate = rebates[i].replace("%", "");

            if (Double.parseDouble(rebate) == Math.round(rebateRate)) {
                return i;
            }
        }

        return 0;
    }

    // Calculate electricity charges
    private double calculateCharges(double usage) {

        double charges = 0;

        if (usage <= 200) {
            charges = usage * 0.218;
        } else {
            charges = 200 * 0.218;

            if (usage <= 300) {
                charges += (usage - 200) * 0.334;
            } else {
                charges += 100 * 0.334;

                if (usage <= 600) {
                    charges += (usage - 300) * 0.516;
                } else {
                    charges += 300 * 0.516;
                    charges += (usage - 600) * 0.546;
                }
            }
        }

        return charges;
    }
}
