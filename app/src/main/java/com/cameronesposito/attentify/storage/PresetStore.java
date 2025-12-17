package com.cameronesposito.attentify.storage;
import android.content.Context;
import android.content.SharedPreferences;
import com.cameronesposito.attentify.models.Preset;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PresetStore {
    private static final String PREF = "attentify_presets";
    private static final String KEY  = "all";

    public static List<Preset> load(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY, "[]");
        List<Preset> out = new ArrayList<>();

        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);

                String name = o.getString("name");

                JSONArray pk = o.getJSONArray("packages");
                List<String> pkgs = new ArrayList<>();
                for (int j = 0; j < pk.length(); j++) {
                    pkgs.add(pk.getString(j));
                }
                int duration = o.optInt("durationMinutes", 15);

                out.add(new Preset(name, pkgs, duration));
            }
        } catch (JSONException ignored) {}

        return out;
    }

    public static void save(Context ctx, List<Preset> presets) {
        JSONArray arr = new JSONArray();

        try {
            for (Preset p : presets) {
                JSONObject o = new JSONObject();

                o.put("name", p.name);
                o.put("durationMinutes", p.durationMinutes);

                JSONArray pk = new JSONArray();
                for (String s : p.packages) {
                    pk.put(s);
                }
                o.put("packages", pk);

                arr.put(o);
            }
        } catch (JSONException ignored) {}

        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, arr.toString())
                .apply();
    }

    public static void upsert(Context ctx, Preset preset) {
        List<Preset> all = load(ctx);
        boolean replaced = false;

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).name.equalsIgnoreCase(preset.name)) {
                all.set(i, preset);
                replaced = true;
                break;
            }
        }

        if (!replaced) {
            all.add(preset);
        }

        save(ctx, all);
    }

    public static void delete(Context ctx, String presetName) {
        List<Preset> all = load(ctx);

        Iterator<Preset> it = all.iterator();
        while (it.hasNext()) {
            Preset p = it.next();
            if (p.name != null &&
                    p.name.equalsIgnoreCase(presetName)) {
                it.remove();
                break;
            }
        }

        save(ctx, all);
    }
}