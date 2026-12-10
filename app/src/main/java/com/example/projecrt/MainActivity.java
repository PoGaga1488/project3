package com.example.projecrt;


import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

public class MainActivity extends AppCompatActivity {

    private ImageView bgZdjc;
    private LinearLayout panelKarta;
    private TextView tvNapis;
    private TextView tvPrzezTekst;
    private TextView tvPrzezTlo;
    private Button btnZmienTekst;
    private Button btnZmienKolor;
    private Button btnZmienTlo;
    private SwitchCompat switchNoc;
    private SeekBar seekPrzezTekst;
    private SeekBar seekPrzezTlo;

    private String[] napisy;
    private int[] style = {
            Typeface.NORMAL,
            Typeface.BOLD,
            Typeface.ITALIC,
            Typeface.BOLD_ITALIC
    };
    private int[] kolory = {
            R.color.text_color,
            R.color.text_opt2,
            R.color.text_opt3
    };
    private int[] tla = {
            R.drawable.tlo1,
            R.drawable.tlo2,
            R.drawable.tlo3
    };

    private int idxTekstu = 0;
    private int idxStylu = 0;
    private int idxKoloru = 0;
    private int idxTla = 0;
    private int procPrzezTekstu = 100;

    private SharedPreferences ustawienia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bgZdjc = findViewById(R.id.bgImage);
        panelKarta = findViewById(R.id.panel);
        tvNapis = findViewById(R.id.tvText);
        tvPrzezTekst = findViewById(R.id.tvAlphaLabel);
        tvPrzezTlo = findViewById(R.id.tvAlphaLayout);
        btnZmienTekst = findViewById(R.id.btnChangeText);
        btnZmienKolor = findViewById(R.id.btnChangeColor);
        btnZmienTlo = findViewById(R.id.btnChangeBg);
        switchNoc = findViewById(R.id.switchNight);
        seekPrzezTekst = findViewById(R.id.seekAlpha);
        seekPrzezTlo = findViewById(R.id.seekAlphaL);

        napisy = getResources().getStringArray(R.array.texts);
        tvNapis.setText(napisy[idxTekstu]);

        ustawienia = getSharedPreferences("ustawienia", MODE_PRIVATE);
        idxKoloru = ustawienia.getInt("idxKoloru", 0);
        applyTextColor();

        int aktualnyTryb = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switchNoc.setChecked(aktualnyTryb == Configuration.UI_MODE_NIGHT_YES);

        btnZmienTekst.setOnClickListener(v -> {
            idxTekstu = (idxTekstu + 1) % napisy.length;
            idxStylu = (idxStylu + 1) % style.length;
            tvNapis.setText(napisy[idxTekstu]);
            tvNapis.setTypeface(null, style[idxStylu]);
        });

        btnZmienKolor.setOnClickListener(v -> {
            idxKoloru = (idxKoloru + 1) % kolory.length;
            ustawienia.edit().putInt("idxKoloru", idxKoloru).apply();
            applyTextColor();
        });

        btnZmienTlo.setOnClickListener(v -> {
            idxTla = (idxTla + 1) % tla.length;
            bgZdjc.setImageResource(tla[idxTla]);
        });

        switchNoc.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        seekPrzezTekst.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                procPrzezTekstu = progress;
                tvPrzezTekst.setText("Przezroczystość tekstu: " + progress + "%");
                applyTextColor();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekPrzezTlo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int kolorBazowy = ContextCompat.getColor(MainActivity.this, R.color.card_bg);
                int alfa = Color.alpha(kolorBazowy) * progress / 100;
                int nowyKolor = ColorUtils.setAlphaComponent(kolorBazowy, alfa);
                panelKarta.setBackgroundColor(nowyKolor);
                tvPrzezTlo.setText("Przezroczystość tła panelu: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void applyTextColor() {
        int kolorBazowy = ContextCompat.getColor(this, kolory[idxKoloru]);
        int alfa = procPrzezTekstu * 255 / 100;
        int kolorZAlfa = ColorUtils.setAlphaComponent(kolorBazowy, alfa);
        tvNapis.setTextColor(kolorZAlfa);
    }
}