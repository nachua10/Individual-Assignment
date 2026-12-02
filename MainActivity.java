package com.example.individualassignment_2024222592;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    TextView tvTotalCharges, tvRebateAmount, tvFinalCost;
    EditText etElecUsage;
    Spinner monthSpinner, rebateSpinner;
    Button btnCalculate, btnHistory;
    ImageButton btnAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvRebateAmount = findViewById(R.id.tvRebateAmount);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        monthSpinner = findViewById(R.id.month);
        rebateSpinner = findViewById(R.id.spinnerRebate);
        etElecUsage = findViewById(R.id.etElecUsage);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);
        // About button action
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class);

                startActivity(intent);
            }
        });

        // About button action
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class);

                startActivity(intent);
            }
        });

        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this, HistoryActivity.class);

                startActivity(intent);
            }
        });
    }

    public void calculateBill (View view){

        //select drop down (mont and rebate)
        String month = monthSpinner.getSelectedItem().toString();
        String rebate = rebateSpinner.getSelectedItem().toString();

        //check month
        if (monthSpinner.getSelectedItemPosition() == 0){
            Toast.makeText(getApplicationContext(), "Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }

        //check rebate
        if (rebateSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(getApplicationContext(), "Please select a rebate", Toast.LENGTH_SHORT).show();
            return;
        }

        //check usage text
        String usageText = etElecUsage.getText().toString().trim();

        if (usageText.isEmpty()) {
            etElecUsage.setError("Please enter electricity usage");
            etElecUsage.requestFocus();
            return;
        }

        double usage;
        double rebateRate;

        try {
            usage = Double.parseDouble(usageText);

            rebateRate = Double.parseDouble(rebate.replace("%", "")) / 100.00;
        } catch (NumberFormatException e) {
            etElecUsage.setError("Invalid electricity usage");
            etElecUsage.requestFocus();
            return;
        }

        //validate electricity usage
        if (usage <= 0 || usage > 1000) {
            etElecUsage.setError("Enter usage between 1 and 1000 kWh");
            etElecUsage.requestFocus();
            return;
        }

        //calc total charge
        double totalCharges = calculateCharges(usage);

        //calc rebate amount
        double rebateAmount = totalCharges * rebateRate;

        //calc final cost
        double finalCost = totalCharges - rebateAmount;

        //display calculation results
        tvTotalCharges.setText(String.format(Locale.getDefault(), "RM %.2f", totalCharges));
        tvRebateAmount.setText(String.format(Locale.getDefault(), "RM %.2f", rebateAmount));
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));

        // Save calculation into database
        DataHelper dbHelper = new DataHelper(this);

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("usage", usage);
        values.put("totalCharges", totalCharges);
        values.put("rebateAmount", rebateAmount);
        values.put("finalCost", finalCost);

        db.insert("billhistory", null, values);

        db.close();

        Toast.makeText(getApplicationContext(),
                "Calculation saved successfully",
                Toast.LENGTH_SHORT).show();
    }

    //calculate electricity charge

    // Calculate electricity charge
    private double calculateCharges(double usage) {
        double charges = 0;

        // First 200 kWh
        if (usage <= 200) {
            charges += usage * 0.218;
        } else {
            charges += 200 * 0.218;
        }

        // Next 100 kWh (201 - 300)
        if (usage > 200 && usage <= 300) {
            charges += (usage - 200) * 0.334;
        } else if (usage > 300) {
            charges += 100 * 0.334;
        }

        // Next 300 kWh (301 - 600)
        if (usage > 300 && usage <= 600) {
            charges += (usage - 300) * 0.516;
        } else if (usage > 600) {
            charges += 300 * 0.516;
        }

        // Next 400 kWh (601 - 1000)
        if (usage > 600) {
            charges += (usage - 600) * 0.546;
        }

        return charges;
    }

}