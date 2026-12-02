
package com.example.individualassignment_2024222592;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    TextView tvStudentName, tvStudentID, tvCourse, tvWebsite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        tvStudentName = findViewById(R.id.tvStudentName);
        tvStudentID = findViewById(R.id.tvStudentID);
        tvCourse = findViewById(R.id.tvCourse);
        tvWebsite = findViewById(R.id.tvWebsite);

        tvStudentName.setText("NAME: NURUL NASUHA NAJIDAH BINTI KASIM");
        tvStudentID.setText("STUDENT ID: 2024222592");
        tvCourse.setText("CLASS: CDCS2405C");

        // Open link
        tvWebsite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/nachua10"));

                startActivity(intent);
            }
        });
    }
}
