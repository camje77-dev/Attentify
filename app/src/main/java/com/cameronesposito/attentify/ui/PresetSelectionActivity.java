package com.cameronesposito.attentify.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.cameronesposito.attentify.R;
import com.cameronesposito.attentify.models.Preset;
import com.cameronesposito.attentify.storage.PresetStore;
import java.util.ArrayList;
import java.util.List;
public class PresetSelectionActivity extends AppCompatActivity {

    private List<Preset> all = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_preset_selection);

        ListView list = findViewById(R.id.listPresets);
        Button add = findViewById(R.id.btnAddPreset);


        add.setOnClickListener(v -> {
            startActivity(new Intent(this, PresetEditorActivity.class));
        });

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                new ArrayList<>()
        );
        list.setAdapter(adapter);


        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= all.size()) return;

            Preset p = all.get(position);

            String[] options = new String[] {
                    "Start focus session",
                    "Edit preset",
                    "Delete preset"
            };

            new AlertDialog.Builder(this)
                    .setTitle(p.name)
                    .setItems(options, (dialog, which) -> {
                        switch (which) {
                            case 0:

                                startSessionFromPreset(p);
                                break;
                            case 1:

                                editPreset(p);
                                break;
                            case 2:

                                deletePreset(p);
                                break;
                        }
                    })
                    .show();
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }


    private void refreshList() {
        all = PresetStore.load(this);
        List<String> display = new ArrayList<>();
        for (Preset p : all) {
            int count = (p.packages == null) ? 0 : p.packages.size();
            int duration = (p.durationMinutes > 0) ? p.durationMinutes : 15;
            display.add(p.name + " (" + count + " apps, " + duration + " min)");
        }

        adapter.clear();
        adapter.addAll(display);
        adapter.notifyDataSetChanged();
    }


    private void startSessionFromPreset(Preset p) {
        ArrayList<String> pkgs = new ArrayList<>(p.packages);
        int duration = (p.durationMinutes > 0) ? p.durationMinutes : 15;
        Intent i = new Intent(this, SessionActivity.class);
        i.putExtra(SessionActivity.EXTRA_PRESET_NAME, p.name);
        i.putStringArrayListExtra(SessionActivity.EXTRA_BLOCKED_PACKAGES, pkgs);
        i.putExtra(SessionActivity.EXTRA_DURATION_MINUTES, duration);

        startActivity(i);
    }


    private void editPreset(Preset p) {
        ArrayList<String> pkgs = new ArrayList<>(p.packages);
        int duration = (p.durationMinutes > 0) ? p.durationMinutes : 15;
        Intent i = new Intent(this, PresetEditorActivity.class);
        i.putExtra("preset_name", p.name);
        i.putStringArrayListExtra("preset_packages", pkgs);
        i.putExtra("preset_duration", duration);
        startActivity(i);
    }


    private void deletePreset(Preset p) {
        PresetStore.delete(this, p.name);
        refreshList();
    }
}