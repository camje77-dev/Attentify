package com.cameronesposito.attentify.ui;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.cameronesposito.attentify.R;
import com.cameronesposito.attentify.models.Preset;
import com.cameronesposito.attentify.storage.PresetStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PresetEditorActivity extends AppCompatActivity {


    private static class AppItem {
        String appName;
        String packageName;
        Drawable icon;
        boolean selected;
    }

    private EditText edtPresetName;
    private EditText edtDurationMinutes;
    private ListView listApps;

    private final List<AppItem> appItems = new ArrayList<>();
    private final Set<String> initiallySelectedPackages = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preset_editor);

        edtPresetName = findViewById(R.id.edtPresetName);
        edtDurationMinutes = findViewById(R.id.edtDurationMinutes);
        listApps = findViewById(R.id.listApps);
        Button btnSave = findViewById(R.id.btnSavePreset);


        Intent intent = getIntent();
        String existingName = intent.getStringExtra("preset_name");
        ArrayList<String> existingPkgs =
                intent.getStringArrayListExtra("preset_packages");
        int existingDuration = intent.getIntExtra("preset_duration", 15);

        if (existingName != null) {
            edtPresetName.setText(existingName);
        }
        if (existingPkgs != null) {
            initiallySelectedPackages.addAll(existingPkgs);
        }

        if (existingDuration > 0) {
            edtDurationMinutes.setText(String.valueOf(existingDuration));
        }

        loadInstalledApps();
        setupListAdapter();

        btnSave.setOnClickListener(v -> savePreset());
    }


    private void loadInstalledApps() {
        PackageManager pm = getPackageManager();

        appItems.clear();


        List<android.content.pm.ApplicationInfo> installed =
                pm.getInstalledApplications(0);

        for (android.content.pm.ApplicationInfo ai : installed) {
            String pkg = ai.packageName;


            if (pkg.equals(getPackageName())) {
                continue;
            }


            if (pm.getLaunchIntentForPackage(pkg) == null) {

                continue;
            }

            CharSequence labelCs = pm.getApplicationLabel(ai);
            String label = (labelCs != null) ? labelCs.toString() : pkg;
            Drawable icon = pm.getApplicationIcon(ai);

            AppItem item = new AppItem();
            item.appName = label;
            item.packageName = pkg;
            item.icon = icon;
            item.selected = initiallySelectedPackages.contains(pkg);

            appItems.add(item);
        }

        Collections.sort(appItems, (a, b) ->
                a.appName.compareToIgnoreCase(b.appName));
    }

    private void setupListAdapter() {
        ArrayAdapter<AppItem> adapter = new ArrayAdapter<AppItem>(
                this,
                0,
                appItems
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = convertView;
                if (row == null) {
                    row = getLayoutInflater()
                            .inflate(R.layout.row_app_item, parent, false);
                }

                AppItem item = getItem(position);

                ImageView imgIcon = row.findViewById(R.id.imgIcon);
                TextView txtName = row.findViewById(R.id.txtAppName);
                CheckBox chk = row.findViewById(R.id.chkSelected);

                if (item != null) {
                    imgIcon.setImageDrawable(item.icon);
                    txtName.setText(item.appName);
                    chk.setChecked(item.selected);


                    chk.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        item.selected = isChecked;
                    });


                    row.setOnClickListener(v -> {
                        boolean newVal = !item.selected;
                        item.selected = newVal;
                        chk.setChecked(newVal);
                    });
                }

                return row;
            }
        };

        listApps.setAdapter(adapter);
    }

    private void savePreset() {
        String name = edtPresetName.getText().toString().trim();
        String durationText = edtDurationMinutes.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a preset name", Toast.LENGTH_SHORT).show();
            return;
        }


        List<String> selectedPackages = new ArrayList<>();
        for (AppItem item : appItems) {
            if (item.selected) {
                selectedPackages.add(item.packageName);
            }
        }

        if (selectedPackages.isEmpty()) {
            Toast.makeText(this, "Select at least one app", Toast.LENGTH_SHORT).show();
            return;
        }


        if (durationText.isEmpty()) {
            Toast.makeText(this,
                    "Please enter a duration in minutes",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(durationText);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Duration must be a number of minutes",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (minutes <= 0) {
            Toast.makeText(this,
                    "Duration must be greater than 0 minutes",
                    Toast.LENGTH_SHORT).show();
            return;
        }


        Preset preset = new Preset(name, selectedPackages, minutes);
        PresetStore.upsert(this, preset);

        Toast.makeText(this, "Preset saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}