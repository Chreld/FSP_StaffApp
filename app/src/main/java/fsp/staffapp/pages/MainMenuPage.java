package fsp.staffapp.pages;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import fsp.staffapp.R;

public class MainMenuPage extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle instance) {
        super.onCreate(instance);
        setContentView(R.layout.activity_menu);

        Button usedSpotsBtn = findViewById(R.id.usedSpotsButton);
        Button reportIllegalBtn = findViewById(R.id.reportIllegalButton);
        Button logoutBtn = findViewById(R.id.logoutButton);

        // Open the occupied parking spots page
        usedSpotsBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainMenuPage.this, OccupiedParkingSpotsPage.class);
            startActivity(intent);
        });

        // Open the illegal parking report page
        reportIllegalBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainMenuPage.this, ReportIllegalParkingPage.class);
            startActivity(intent);
        });

        // Return to login and clear the previous activity history
        logoutBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainMenuPage.this, LoginPage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}