package com.example.individualassignment_2024222592;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewHistory;
    Button btnBack;

    DataHelper dbHelper;

    ArrayList<String> historyList;
    ArrayList<Integer> historyIds;

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        dbHelper = new DataHelper(this);

        listViewHistory = findViewById(R.id.listViewHistory);
        btnBack = findViewById(R.id.btnBack);

        historyList = new ArrayList<>();
        historyIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyList);

        listViewHistory.setAdapter(adapter);

        // Click history record
        listViewHistory.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                        int selectedId = historyIds.get(position);

                        Intent intent = new Intent(HistoryActivity.this, ViewBillActivity.class);

                        intent.putExtra("id", selectedId);
                        startActivity(intent);
                    }
                });

        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    // Refresh history whenever activity resumes
    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }

    // Retrieve latest data
    private void RefreshList() {

        historyList.clear();
        historyIds.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM billhistory", null);

        if (cursor.moveToFirst()) {

            do {
                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalcost = cursor.getDouble(5);

                historyIds.add(id);

                String record = month + " - RM " + String.format("%.2f", finalcost);

                historyList.add(record);

            } while (cursor.moveToNext());

        } else {

            Toast.makeText(getApplicationContext(), "No calculation history found", Toast.LENGTH_SHORT).show();
        }

        cursor.close();
        db.close();

        adapter.notifyDataSetChanged();
    }
}
