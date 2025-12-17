package com.cameronesposito.attentify.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.cameronesposito.attentify.R;
import com.cameronesposito.attentify.models.AppInfo;
import java.util.List;

public class AppListAdapter extends ArrayAdapter<AppInfo> {

    public AppListAdapter(@NonNull Context context, @NonNull List<AppInfo> apps) {
        super(context, 0, apps);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.row_app_item, parent, false);
        }

        AppInfo app = getItem(position);

        ImageView icon = convertView.findViewById(R.id.imgIcon);
        TextView name = convertView.findViewById(R.id.txtAppName);
        CheckBox check = convertView.findViewById(R.id.chkSelected);

        if (app != null) {
            icon.setImageDrawable(app.icon);
            name.setText(app.label);
            check.setChecked(app.selected);


            check.setOnCheckedChangeListener((buttonView, isChecked) -> app.selected = isChecked);


            convertView.setOnClickListener(v -> {
                boolean newState = !app.selected;
                app.selected = newState;
                check.setChecked(newState);
            });
        }

        return convertView;
    }
}
