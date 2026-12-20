package com.schatzi.matchatracker.database;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.schatzi.matchatracker.models.Matcha;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MatchaStorage {

    private static final String FILE_NAME = "matchas.json";

    public static void save(Context context, List<Matcha> matchas) {

        try {

            Gson gson = new Gson();

            String json = gson.toJson(matchas);

            FileOutputStream fos =
                    context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE);

            fos.write(json.getBytes(StandardCharsets.UTF_8));
            fos.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Matcha> load(Context context) {

        try {

            FileInputStream fis =
                    context.openFileInput(FILE_NAME);

            byte[] bytes = new byte[fis.available()];

            fis.read(bytes);

            fis.close();

            String json =
                    new String(bytes, StandardCharsets.UTF_8);

            Type type = new TypeToken<List<Matcha>>() {}.getType();

            return new Gson().fromJson(json, type);

        } catch (Exception e) {

            return new ArrayList<>();
        }
    }
}