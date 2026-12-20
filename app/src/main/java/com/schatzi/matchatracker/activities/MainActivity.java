package com.schatzi.matchatracker.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;

import com.google.gson.Gson;
import com.schatzi.matchatracker.R;
import com.schatzi.matchatracker.adapters.MatchaAdapter;
import com.schatzi.matchatracker.models.Matcha;
import com.schatzi.matchatracker.repository.MatchaRepository;
import com.schatzi.matchatracker.utils.StartupMessages;
import com.schatzi.matchatracker.utils.ThemeHelper;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private MatchaAdapter adapter;
    private TextView textGreeting;
    private TextView textTotalEntries, textAvgRating, textTotalSpend;
    private EditText searchEditText;
    private Spinner filterSpinner;
    private Button btnExport;
    private Button btnThemeToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        MatchaRepository.load(this);

        Button addButton = findViewById(R.id.addButton);
        textGreeting = findViewById(R.id.textGreeting);
        textTotalEntries = findViewById(R.id.textTotalEntries);
        textAvgRating = findViewById(R.id.textAvgRating);
        textTotalSpend = findViewById(R.id.textTotalSpend);
        searchEditText = findViewById(R.id.searchEditText);
        filterSpinner = findViewById(R.id.filterSpinner);
        btnExport = findViewById(R.id.btnExport);
        btnThemeToggle = findViewById(R.id.btnThemeToggle);

        textGreeting.setText(StartupMessages.getRandomMessage());

        updateThemeToggleIcon();

        btnThemeToggle.setOnClickListener(v -> {
            boolean isDark = ThemeHelper.isDarkMode(this);
            ThemeHelper.setDarkMode(this, !isDark);
            recreate();
        });

        addButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddMatchaActivity.class);
            startActivity(intent);
        });

        btnExport.setOnClickListener(v -> exportData());

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{
                "📋 All Matchas",
                "❤️ Favorites Only",
                "⭐ Sort by Rating (High to Low)",
                "💶 Sort by Price (Low to High)",
                "🕒 Sort by Date (Newest First)"
        });
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(spinnerAdapter);

        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterMatchas(searchEditText.getText().toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterMatchas(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        refreshInfo();
    }

    private void updateThemeToggleIcon() {
        if (ThemeHelper.isDarkMode(this)) {
            btnThemeToggle.setText("☀️");
        } else {
            btnThemeToggle.setText("🌙");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        textGreeting.setText(StartupMessages.getRandomMessage());
        MatchaRepository.load(this);
        filterMatchas(searchEditText.getText().toString());
    }

    private void refreshInfo() {
        filterMatchas(searchEditText.getText().toString());
    }

    private void filterMatchas(String query) {
        List<Matcha> allMatchas = MatchaRepository.getMatchas();
        List<Matcha> filtered = new ArrayList<>();

        int filterSelection = filterSpinner != null ? filterSpinner.getSelectedItemPosition() : 0;

        for (Matcha m : allMatchas) {
            boolean matchesQuery = m.getName().toLowerCase().contains(query.toLowerCase()) ||
                    m.getCafe().toLowerCase().contains(query.toLowerCase()) ||
                    (m.getLocation() != null && m.getLocation().toLowerCase().contains(query.toLowerCase())) ||
                    (m.getTags() != null && m.getTags().toLowerCase().contains(query.toLowerCase()));

            if (matchesQuery) {
                if (filterSelection == 1) { // Favorites Only
                    if (m.isFavorite()) {
                        filtered.add(m);
                    }
                } else {
                    filtered.add(m);
                }
            }
        }

        // Sorting
        if (filterSelection == 2) { // Sort by Rating (High to Low)
            filtered.sort((a, b) -> Float.compare(b.getRating(), a.getRating()));
        } else if (filterSelection == 3) { // Sort by Price (Low to High)
            filtered.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        } else if (filterSelection == 4) { // Sort by Date (Newest First)
            filtered.sort((a, b) -> Long.compare(b.getDate(), a.getDate()));
        }

        updateStats(allMatchas);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MatchaAdapter(
                filtered,
                position -> {
                    Matcha matcha = filtered.get(position);
                    int originalIndex = allMatchas.indexOf(matcha);
                    Intent intent = new Intent(MainActivity.this, AddMatchaActivity.class);
                    intent.putExtra("position", originalIndex);
                    startActivity(intent);
                });

        recyclerView.setAdapter(adapter);

        if (recyclerView.getOnFlingListener() == null) {
            new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
                @Override
                public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                    return false;
                }

                @Override
                public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                    int adapterPos = viewHolder.getAdapterPosition();
                    Matcha matcha = filtered.get(adapterPos);
                    int originalIndex = allMatchas.indexOf(matcha);
                    MatchaRepository.remove(MainActivity.this, originalIndex);
                    filterMatchas(searchEditText.getText().toString());
                }
            }).attachToRecyclerView(recyclerView);
        }
    }

    private void updateStats(List<Matcha> matchas) {
        int total = matchas.size();
        float sumRating = 0;
        double totalSpend = 0;

        for (Matcha m : matchas) {
            sumRating += m.getRating();
            totalSpend += m.getPrice();
        }

        float avgRating = total > 0 ? sumRating / total : 0;

        textTotalEntries.setText(String.valueOf(total));
        textAvgRating.setText(String.format(Locale.getDefault(), "%.1f", avgRating));
        textTotalSpend.setText(String.format(Locale.getDefault(), "€%.2f", totalSpend));
    }

    private void exportData() {
        try {
            Gson gson = new Gson();
            String json = gson.toJson(MatchaRepository.getMatchas());
            File exportFile = new File(getFilesDir(), "matcha_backup.json");
            FileWriter writer = new FileWriter(exportFile);
            writer.write(json);
            writer.close();

            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", exportFile);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/json");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Export Matcha Journal"));
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
