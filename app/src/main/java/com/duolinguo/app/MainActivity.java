package com.duolinguo.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(32, 48, 42);
    private static final int MUTED = Color.rgb(103, 119, 110);
    private static final int GREEN = Color.rgb(35, 122, 91);
    private static final int PALE_GREEN = Color.rgb(229, 241, 232);
    private static final int CREAM = Color.rgb(245, 247, 241);
    private static final int CORAL = Color.rgb(232, 111, 87);
    private static final int LINE = Color.rgb(224, 231, 222);

    private final String[] prompts = {
            "Good morning", "Please", "Where is the station?",
            "I would like some water", "Thank you very much", "See you tomorrow"
    };
    private final String[][] choices = {
            {"Buongiorno", "Arrivederci", "Buonanotte"},
            {"Scusa", "Per favore", "Prego"},
            {"Dov'e la stazione?", "Quanto costa?", "Come ti chiami?"},
            {"Vorrei dell'acqua", "Ho una bicicletta", "Sono in ritardo"},
            {"Buona fortuna", "Grazie mille", "Molto piacere"},
            {"A domani", "A sinistra", "Di niente"}
    };
    private final int[] answers = {0, 1, 0, 0, 1, 0};

    private SharedPreferences preferences;
    private LinearLayout page;
    private int questionIndex;
    private int selectedAnswer = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(CREAM);
        getWindow().setNavigationBarColor(Color.WHITE);
        preferences = getSharedPreferences("duolinguo-progress", MODE_PRIVATE);
        showHome();
    }

    private void showHome() {
        buildPage("home");
        addText(page, "DUOLINGUO", 13, GREEN, true, 0, 0, 0, 5);
        addText(page, "Piccole lezioni.\nGrandi progressi.", 29, INK, true, 0, 0, 0, 18);

        LinearLayout stats = row(page, 10, 0, 0, 0, 20);
        addStat(stats, "SERIE", preferences.getInt("streak", 0) + " giorni", CORAL);
        addStat(stats, "PUNTI XP", String.valueOf(preferences.getInt("xp", 0)), GREEN);

        LinearLayout course = panel(page, Color.WHITE, 20, 0, 0, 0, 16);
        addText(course, "IL TUO PERCORSO", 12, MUTED, true, 0, 0, 0, 7);
        addText(course, "Italiano  ·  Unita 1", 20, INK, true, 0, 0, 0, 4);
        addText(course, "Saluti e frasi di tutti i giorni", 14, MUTED, false, 0, 0, 0, 14);
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(6);
        progress.setProgress(Math.min(preferences.getInt("lessons", 0), 6));
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(LINE));
        course.addView(progress, new LinearLayout.LayoutParams(-1, dp(7)));
        addText(course, preferences.getInt("lessons", 0) + " di 6 lezioni completate", 13, MUTED, false, 0, 0, 0, 0);

        LinearLayout lesson = panel(page, PALE_GREEN, 20, 0, 14, 0, 14);
        addText(lesson, "LEZIONE DEL GIORNO", 12, GREEN, true, 0, 0, 0, 7);
        addText(lesson, "Parla con sicurezza", 21, INK, true, 0, 0, 0, 5);
        addText(lesson, "6 domande  ·  circa 3 minuti", 14, MUTED, false, 0, 0, 0, 14);
        addButton(lesson, "Inizia la lezione", GREEN, Color.WHITE, this::startLesson);

        LinearLayout word = panel(page, Color.WHITE, 20, 0, 14, 0, 16);
        addText(word, "PAROLA DA RICORDARE", 12, CORAL, true, 0, 0, 0, 8);
        addText(word, "per favore", 22, INK, true, 0, 0, 0, 3);
        addText(word, "please  ·  Una frase gentile apre ogni conversazione.", 14, MUTED, false, 0, 0, 0, 0);

        addBottomNav("home");
    }

    private void startLesson() {
        questionIndex = 0;
        selectedAnswer = -1;
        showQuestion();
    }

    private void showQuestion() {
        buildPage("lesson");
        LinearLayout top = row(page, 12, 0, 0, 0, 26);
        TextView close = text("Chiudi", 15, MUTED, false);
        close.setPadding(0, dp(10), dp(10), dp(10));
        close.setOnClickListener(view -> showHome());
        top.addView(close, new LinearLayout.LayoutParams(-2, -2));
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(prompts.length);
        progress.setProgress(questionIndex);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(LINE));
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(0, dp(7), 1);
        progressParams.gravity = Gravity.CENTER_VERTICAL;
        progressParams.setMargins(dp(10), 0, 0, 0);
        top.addView(progress, progressParams);

        addText(page, "INGLESE  →  ITALIANO", 12, GREEN, true, 0, 0, 0, 10);
        addText(page, "Come si dice?", 27, INK, true, 0, 0, 0, 7);
        addText(page, prompts[questionIndex], 20, MUTED, false, 0, 0, 0, 22);

        for (int i = 0; i < choices[questionIndex].length; i++) {
            final int choiceIndex = i;
            int bg = selectedAnswer == i ? PALE_GREEN : Color.WHITE;
            int stroke = selectedAnswer == i ? GREEN : LINE;
            TextView choice = text(choices[questionIndex][i], 17, INK, true);
            choice.setGravity(Gravity.CENTER_VERTICAL);
            choice.setPadding(dp(16), 0, dp(16), 0);
            choice.setBackground(background(bg, 14, stroke, 1));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(58));
            params.bottomMargin = dp(10);
            page.addView(choice, params);
            choice.setOnClickListener(view -> {
                if (selectedAnswer == -1) {
                    selectedAnswer = choiceIndex;
                    showQuestion();
                }
            });
        }

        if (selectedAnswer >= 0) {
            boolean correct = selectedAnswer == answers[questionIndex];
            LinearLayout feedback = panel(page, correct ? PALE_GREEN : Color.rgb(252, 235, 229), 14, 0, 8, 0, 14);
            addText(feedback, correct ? "Ben fatto!" : "Ci sei quasi", 17, correct ? GREEN : CORAL, true, 0, 0, 0, 4);
            addText(feedback, correct ? "Risposta corretta." : "La risposta giusta e: " + choices[questionIndex][answers[questionIndex]], 14, INK, false, 0, 0, 0, 0);
            addButton(page, questionIndex == prompts.length - 1 ? "Completa lezione" : "Continua", GREEN, Color.WHITE, this::continueLesson);
        }
    }

    private void continueLesson() {
        if (questionIndex < prompts.length - 1) {
            questionIndex++;
            selectedAnswer = -1;
            showQuestion();
            return;
        }
        recordLesson();
        showHome();
    }

    private void recordLesson() {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String lastDay = preferences.getString("last-lesson-day", "");
        int streak = preferences.getInt("streak", 0);
        if (!today.equals(lastDay)) {
            Calendar yesterday = Calendar.getInstance();
            yesterday.add(Calendar.DAY_OF_YEAR, -1);
            String yesterdayKey = new SimpleDateFormat("yyyyMMdd", Locale.US).format(yesterday.getTime());
            streak = yesterdayKey.equals(lastDay) ? streak + 1 : 1;
        }
        preferences.edit()
                .putString("last-lesson-day", today)
                .putInt("streak", streak)
                .putInt("xp", preferences.getInt("xp", 0) + 20)
                .putInt("lessons", preferences.getInt("lessons", 0) + 1)
                .apply();
    }

    private void buildPage(String screen) {
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(CREAM);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(28), dp(22), dp(22));
        scroll.addView(page);
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(shell);
    }

    private void addBottomNav(String selected) {
        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(Color.WHITE);
        nav.setPadding(dp(10), dp(10), dp(10), dp(10));
        String[] labels = {"Percorso", "Ripasso", "Profilo"};
        String[] keys = {"home", "review", "profile"};
        for (int i = 0; i < labels.length; i++) {
            final String key = keys[i];
            TextView item = text(labels[i], 13, selected.equals(key) ? GREEN : MUTED, selected.equals(key));
            item.setGravity(Gravity.CENTER);
            nav.addView(item, new LinearLayout.LayoutParams(0, dp(42), 1));
            item.setOnClickListener(view -> {
                if ("home".equals(key)) {
                    showHome();
                } else if ("review".equals(key)) {
                    showReview();
                } else {
                    showProfile();
                }
            });
        }
        ((LinearLayout) ((View) page.getParent()).getParent()).addView(nav, new LinearLayout.LayoutParams(-1, -2));
    }

    private void showReview() {
        buildPage("review");
        addText(page, "RIPASSO", 12, GREEN, true, 0, 0, 0, 8);
        addText(page, "Le parole restano\ncon te.", 28, INK, true, 0, 0, 0, 18);
        LinearLayout panel = panel(page, Color.WHITE, 20, 0, 0, 0, 16);
        addText(panel, "per favore", 23, INK, true, 0, 0, 0, 3);
        addText(panel, "please  ·  frase gentile", 14, MUTED, false, 0, 0, 0, 0);
        LinearLayout panel2 = panel(page, Color.WHITE, 20, 0, 12, 0, 16);
        addText(panel2, "grazie mille", 23, INK, true, 0, 0, 0, 3);
        addText(panel2, "thank you very much", 14, MUTED, false, 0, 0, 0, 0);
        addBottomNav("review");
    }

    private void showProfile() {
        buildPage("profile");
        addText(page, "IL TUO PROFILO", 12, GREEN, true, 0, 0, 0, 8);
        addText(page, "Ogni giorno\nun passo avanti.", 28, INK, true, 0, 0, 0, 18);
        LinearLayout panel = panel(page, Color.WHITE, 20, 0, 0, 0, 16);
        addText(panel, "PUNTI XP", 12, MUTED, true, 0, 0, 0, 5);
        addText(panel, String.valueOf(preferences.getInt("xp", 0)), 30, GREEN, true, 0, 0, 14, 15);
        addText(panel, "LEZIONI COMPLETATE", 12, MUTED, true, 0, 0, 0, 5);
        addText(panel, String.valueOf(preferences.getInt("lessons", 0)), 30, GREEN, true, 0, 0, 14, 15);
        addText(panel, "SERIE MIGLIORE", 12, MUTED, true, 0, 0, 0, 5);
        addText(panel, preferences.getInt("streak", 0) + " giorni", 22, GREEN, true, 0, 0, 0, 0);
        addBottomNav("profile");
    }

    private void addStat(LinearLayout parent, String title, String value, int accent) {
        LinearLayout box = panel(parent, Color.WHITE, 16, 0, 0, 0, 12);
        addText(box, title, 11, MUTED, true, 0, 0, 0, 4);
        addText(box, value, 19, accent, true, 0, 0, 0, 0);
        box.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
    }

    private LinearLayout panel(LinearLayout parent, int color, int radius, int left, int top, int right, int bottom) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackground(background(color, radius, color, 0));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        parent.addView(panel, params);
        return panel;
    }

    private LinearLayout row(LinearLayout parent, int gap, int left, int top, int right, int bottom) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        parent.addView(row, params);
        return row;
    }

    private void addButton(LinearLayout parent, String label, int bg, int fg, Runnable action) {
        TextView button = text(label, 16, fg, true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(background(bg, 14, bg, 0));
        button.setMinHeight(dp(52));
        parent.addView(button, new LinearLayout.LayoutParams(-1, dp(52)));
        button.setOnClickListener(view -> action.run());
    }

    private void addText(LinearLayout parent, String value, int size, int color, boolean bold,
                         int left, int top, int right, int bottom) {
        TextView label = text(value, size, color, bold);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        parent.addView(label, params);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setTypeface(Typeface.create("sans-serif-rounded", bold ? Typeface.BOLD : Typeface.NORMAL));
        return label;
    }

    private GradientDrawable background(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (strokeWidth > 0) {
            drawable.setStroke(dp(strokeWidth), strokeColor);
        }
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}