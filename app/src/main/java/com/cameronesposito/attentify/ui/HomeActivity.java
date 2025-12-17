package com.cameronesposito.attentify.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.cameronesposito.attentify.R;
import com.cameronesposito.attentify.services.UsagePermissionHelper;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_home);

        TextView status = findViewById(R.id.txtUsageStatus);
        Button btnAuth = findViewById(R.id.btnAuthorize);
        Button btnPresets = findViewById(R.id.btnPresets);

        refreshStatus(status);

        btnAuth.setOnClickListener(v -> {
            UsagePermissionHelper.openUsageAccessSettings(this);
            Toast.makeText(this, "Find Attentify and grant Usage Access.", Toast.LENGTH_LONG).show();
        });

        btnPresets.setOnClickListener(v ->
                startActivity(new Intent(this, PresetSelectionActivity.class))
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        TextView status = findViewById(R.id.txtUsageStatus);
        refreshStatus(status);
    }

    private void refreshStatus(TextView status) {
        boolean hasAccess = UsagePermissionHelper.hasUsageAccess(this);
        status.setText(hasAccess ? "Usage Access: Granted" : "Usage Access: Denied");
    }
}