
package com.example.individualassignment_2024222592;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    protected Cursor cursor;

    DataHelper dbHelper;

    TextView tvDetailMonth, tvDetailUsage;
    TextView tvDetailTotal, tvDetailRebateRate;
    TextView tvDetailRebateAmount, tvDetailFinalCost;

    Button btnUpdate, btnDelete, btnBack;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        dbHelper = new DataHelper(this);

        // Connect XML components
        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUsage = findViewById(R.id.tvDetailUsage);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebateRate = findViewById(R.id.tvDetailRebateRate);
        tvDetailRebateAmount = findViewById(R.id.tvDetailRebateAmount);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        // Get selected bill ID
        billId = getIntent().getIntExtra("id", -1);

        // Back button action
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Delete button action
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                new AlertDialog.Builder(ViewBillActivity.this)
                        .setTitle("Delete Bill")
                        .setMessage("Are you sure you want to delete this bill?")
                        .setPositiveButton("Yes", (dialog, which) -> {

                            SQLiteDatabase db = dbHelper.getWritableDatabase();

                            db.delete("billhistory",
                                    "id = ?",
                                    new String[]{String.valueOf(billId)});

                            db.close();

                            Toast.makeText(getApplicationContext(),
                                    "Bill deleted successfully",
                                    Toast.LENGTH_SHORT).show();

                            finish();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });

        // Update button action
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        ViewBillActivity.this,
                        UpdateBillActivity.class);

                intent.putExtra("id", billId);

                startActivity(intent);
            }
        });
    }

    // Refresh bill details whenever activity resumes
    @Override
    protected void onResume() {
        super.onResume();
        loadBillDetails();
    }

    // Retrieve selected bill from database
    private void loadBillDetails() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT * FROM billhistory WHERE id = ?",
                new String[]{String.valueOf(billId)});

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);
            double usage = cursor.getDouble(2);
            double totalCharges = cursor.getDouble(3);
            double rebateAmount = cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            // Calculate rebate percentage
            double rebateRate = 0;

            if (totalCharges > 0) {
                rebateRate = (rebateAmount / totalCharges) * 100;
            }

            // Display bill details
            tvDetailMonth.setText(month);

            tvDetailUsage.setText(String.format(
                    Locale.getDefault(), "%.0f kWh", usage));

            tvDetailTotal.setText(String.format(
                    Locale.getDefault(), "RM %.2f", totalCharges));

            tvDetailRebateRate.setText(String.format(
                    Locale.getDefault(), "%.0f%%", rebateRate));

            tvDetailRebateAmount.setText(String.format(
                    Locale.getDefault(), "RM %.2f", rebateAmount));

            tvDetailFinalCost.setText(String.format(
                    Locale.getDefault(), "RM %.2f", finalCost));

        } else {

            Toast.makeText(getApplicationContext(),
                    "Bill record not found",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
        db.close();
    }
}
