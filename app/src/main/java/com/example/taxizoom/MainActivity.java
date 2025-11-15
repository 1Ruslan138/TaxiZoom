package com.example.taxizoom;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText editTextStart, editTextEnd;
    private Button buttonSearch;
    private LinearLayout resultsLayout;
    private ExecutorService executor;
    private TaxiRepository taxiRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextStart = findViewById(R.id.editTextStart);
        editTextEnd = findViewById(R.id.editTextEnd);
        buttonSearch = findViewById(R.id.buttonSearch);
        resultsLayout = findViewById(R.id.resultsLayout);

        executor = Executors.newFixedThreadPool(2);
        taxiRepository = new TaxiRepository();

        buttonSearch.setOnClickListener(v -> searchTaxiPrices());
    }

    private void searchTaxiPrices() {
        final String start = editTextStart.getText().toString().trim();
        final String end = editTextEnd.getText().toString().trim();

        if (start.isEmpty() || end.isEmpty()) {
            Toast.makeText(this, "Введите адреса", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Geocoder.isIrkutskAddress(start) || !Geocoder.isIrkutskAddress(end)) {
            Toast.makeText(this, "Введите адреса Иркутска", Toast.LENGTH_LONG).show();
            return;
        }

        buttonSearch.setEnabled(false);
        buttonSearch.setText("Сравниваем цены...");
        resultsLayout.removeAllViews();

        executor.execute(() -> {
            try {
                final List<TaxiService> allServices = taxiRepository.getAllTaxiPrices(start, end);
                final boolean usedRealData = allServices.stream()
                        .anyMatch(service -> service.getName().equals("Яндекс Такси")
                                && service.getPrice() > 100);

                runOnUiThread(() -> {
                    displayResults(allServices, start, end);
                    buttonSearch.setEnabled(true);
                    buttonSearch.setText("Сравнить цены");

                    if (usedRealData) {
                        Toast.makeText(this, "Реальные цены Яндекс + расчет других служб",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Примерные цены (режим оффлайн)",
                                Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Ошибка получения цен", Toast.LENGTH_SHORT).show();
                    buttonSearch.setEnabled(true);
                    buttonSearch.setText("Сравнить цены");
                });
            }
        });
    }

    private void displayResults(List<TaxiService> services, String start, String end) {
        resultsLayout.removeAllViews();

        TextView routeInfo = new TextView(this);
        routeInfo.setText("📍 " + start + " → " + end + "\n🚕 Сравнение цен такси");
        routeInfo.setTextSize(16);
        routeInfo.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        routeInfo.setTypeface(null, android.graphics.Typeface.BOLD);
        routeInfo.setPadding(0, 0, 0, 24);
        resultsLayout.addView(routeInfo);

        for (TaxiService service : services) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(ContextCompat.getDrawable(this, R.drawable.card_background));
            card.setPadding(32, 32, 32, 32);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 16);
            card.setLayoutParams(params);

            TextView tvName = new TextView(this);
            tvName.setText(service.getName() + " • " + service.getTariff());
            tvName.setTextSize(16);
            tvName.setTextColor(ContextCompat.getColor(this, android.R.color.black));
            tvName.setTypeface(null, android.graphics.Typeface.BOLD);
            card.addView(tvName);

            TextView tvPrice = new TextView(this);
            tvPrice.setText("💰 " + service.getPrice() + " ₽");
            tvPrice.setTextSize(20);
            tvPrice.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            tvPrice.setTypeface(null, android.graphics.Typeface.BOLD);
            card.addView(tvPrice);

            TextView tvTime = new TextView(this);
            tvTime.setText("⏱ Подача: ~" + service.getTime() + " мин");
            tvTime.setTextSize(14);
            tvTime.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            card.addView(tvTime);

            resultsLayout.addView(card);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdown();
        }
    }
}