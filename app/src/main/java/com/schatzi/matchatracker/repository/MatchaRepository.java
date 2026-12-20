package com.schatzi.matchatracker.repository;

import android.content.Context;

import com.schatzi.matchatracker.models.Matcha;
import com.schatzi.matchatracker.database.MatchaStorage;

import java.util.ArrayList;
import java.util.List;

public class MatchaRepository {

    private static List<Matcha> matchas = new ArrayList<>();

    public static void load(Context context) {
        matchas = MatchaStorage.load(context);
    }

    public static void save(Context context) {
        MatchaStorage.save(context, matchas);
    }

    public static void add(Context context, Matcha matcha) {
        matchas.add(matcha);
        save(context);
    }

    public static List<Matcha> getMatchas() {
        return matchas;
    }

    public static Matcha get(int position) {
        return matchas.get(position);
    }

    public static void update(Context context) {
        save(context);
    }

    public static void remove(Context context, int position) {

        matchas.remove(position);

        save(context);
    }
}