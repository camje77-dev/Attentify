package com.cameronesposito.attentify.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.cameronesposito.attentify.R;

public class BlockedAppActivity extends AppCompatActivity {

    public static final String EXTRA_BLOCKED_PACKAGE = "blocked_package";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blocked_app);

        TextView txtMessage = findViewById(R.id.txtMessage);
        Button btnBack = findViewById(R.id.btnBackToFocus);

        String pkg = getIntent().getStringExtra(EXTRA_BLOCKED_PACKAGE);
        if (pkg == null || pkg.isEmpty()) {
            pkg = getString(R.string.this_app_fallback);
        }


        String msg = getString(R.string.blocked_message, pkg);
        txtMessage.setText(msg);

        btnBack.setOnClickListener(v -> {

            finish();
        });


        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }
}