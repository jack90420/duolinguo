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
        private static final int MAX_HEARTS = 5;
        private static final int QUESTIONS_PER_UNIT = 6;
        private static final int DAILY_GOAL_XP = 20;

        private final String[] unitTitles = {"Saluti e presentazioni", "Al bar", "In viaggio"};
        private final String[] prompts = {
            "Good morning", "Nice to meet you", "How are you?",
            "A coffee, please", "The menu, please", "The bill, please",
            "Where is the station?", "I need a ticket", "Turn left",
            "I would like some water", "Thank you very much", "See you tomorrow",
            "What time is it?", "I don't understand", "Can you help me?",
            "A table for two, please", "Where is the bathroom?", "Have a nice day!"
        };
        private final String[][] choices = {
            {"Buongiorno", "Arrivederci", "Buonanotte"},
            {"Mi dispiace", "A dopo", "Piacere di conoscerti"},
            {"Come stai?", "Dove vai?", "Chi sei?"},
            {"Un caffe, per favore", "Un biglietto, per favore", "Un tavolo, per favore"},
            {"Il conto, per favore", "Il menu, per favore", "La stazione, per favore"},
            {"Il conto, per favore", "Il menu, per favore", "Il caffe, per favore"},
            {"Dov'e la stazione?", "Quanto costa?", "Come ti chiami?"},
            {"Ho fame", "Sono in ritardo", "Mi serve un biglietto"},
            {"Gira a sinistra", "Gira a destra", "Vai dritto"},
            {"Vorrei dell'acqua", "Ho una bicicletta", "Sono in ritardo"},
            {"Buona fortuna", "Grazie mille", "Molto piacere"},
            {"A domani", "A sinistra", "Di niente"},
            {"Che ore sono?", "Che giorno e?", "Dove siamo?"},
            {"Non capisco", "Non ricordo", "Non lo so"},
            {"Puoi aiutarmi?", "Puoi aspettare?", "Puoi ripetere?"},
            {"Un tavolo per due, per favore", "Un caffe per due, per favore", "Due biglietti, per favore"},
            {"Dov'e il bagno?", "Dov'e il binario?", "Dov'e il museo?"},
            {"Buona giornata!", "Buona notte!", "Buon viaggio!"}
        };
        private final int[] answers = {0, 2, 0, 0, 1, 0, 0, 2, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0};

    private SharedPreferences preferences;
    private LinearLayout page;
    private int questionIndex;
    private int selectedAnswer = -1;
    private int lessonUnit;
    private int correctAnswers;
    private boolean reviewMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(CREAM);
        getWindow().setNavigationBarColor(Color.WHITE);
        preferences = getSharedPreferences("duolinguo-progress", MODE_PRIVATE);
        initializeDailyProgress();
        showHome();
    }

    private void showHome() {
        buildPage("home");
        addText(page, "DUOLINGUO", 13, GREEN, true, 0, 0, 0, 5);
        addText(page, "Piccole lezioni.\nGrandi progressi.", 29, INK, true, 0, 0, 0, 18);

        LinearLayout stats = row(page, 10, 0, 0, 0, 20);
        addStat(stats, "CUORI", preferences.getInt("hearts", MAX_HEARTS) + " / " + MAX_HEARTS, CORAL);
        addStat(stats, "SERIE", preferences.getInt("streak", 0) + " giorni", CORAL);
        addStat(stats, "PUNTI XP", String.valueOf(preferences.getInt("xp", 0)), GREEN);

        LinearLayout goal = panel(page, Color.WHITE, 16, 0, 0, 0, 18);
        addText(goal, "OBIETTIVO DI OGGI", 12, MUTED, true, 0, 0, 0, 5);
        addText(goal, preferences.getInt("today-xp", 0) + " / " + DAILY_GOAL_XP + " XP", 18, GREEN, true, 0, 0, 0, 9);
        ProgressBar goalProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        goalProgress.setMax(DAILY_GOAL_XP);
        goalProgress.setProgress(Math.min(preferences.getInt("today-xp", 0), DAILY_GOAL_XP));
        goalProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
        goalProgress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(LINE));
        goal.addView(goalProgress, new LinearLayout.LayoutParams(-1, dp(7)));

        addText(page, "IL TUO PERCORSO", 12, MUTED, true, 0, 0, 0, 4);
        addText(page, "Italiano · Unita " + Math.min(preferences.getInt("lessons", 0) + 1, unitTitles.length), 22, INK, true, 0, 0, 0, 12);
        int completedUnits = Math.min(preferences.getInt("lessons", 0), unitTitles.length);
        for (int unit = 0; unit < unitTitles.length; unit++) {
            addCourseUnit(page, unit, completedUnits);
        }

        addBottomNav("home");
    }

    private void startLesson(int unit) {
        beginLesson(unit, false);
    }

    private void startReview() {
        beginLesson(0, true);
    }

    private void beginLesson(int unit, boolean review) {
        if (!review && preferences.getInt("hearts", MAX_HEARTS) == 0) {
            android.widget.Toast.makeText(this, "Hai finito i cuori. Torna domani o fai un ripasso.", android.widget.Toast.LENGTH_LONG).show();
            return;
        }
        lessonUnit = unit;
        reviewMode = review;
        questionIndex = 0;
        selectedAnswer = -1;
        correctAnswers = 0;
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
        progress.setMax(QUESTIONS_PER_UNIT);
        progress.setProgress(questionIndex);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));
        progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(LINE));
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(0, dp(7), 1);
        progressParams.gravity = Gravity.CENTER_VERTICAL;
        progressParams.setMargins(dp(10), 0, 0, 0);
        top.addView(progress, progressParams);

        addText(page, reviewMode ? "RIPASSO  ·  INGLESE → ITALIANO" : "INGLESE → ITALIANO", 12, GREEN, true, 0, 0, 0, 10);
        addText(page, "Come si dice?", 27, INK, true, 0, 0, 0, 7);
        int bankIndex = reviewMode ? questionIndex : lessonUnit * QUESTIONS_PER_UNIT + questionIndex;
        addText(page, prompts[bankIndex], 20, MUTED, false, 0, 0, 0, 22);

        for (int choiceNumber = 0; choiceNumber < choices[bankIndex].length; choiceNumber++) {
            final int choiceIndex = choiceNumber;
            int bg = selectedAnswer == choiceNumber ? PALE_GREEN : Color.WHITE;
            int stroke = selectedAnswer == choiceNumber ? GREEN : LINE;
            TextView choice = text(choices[bankIndex][choiceNumber], 17, INK, true);
            choice.setGravity(Gravity.CENTER_VERTICAL);
            choice.setPadding(dp(16), 0, dp(16), 0);
            choice.setBackground(background(bg, 14, stroke, 1));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(58));
            params.bottomMargin = dp(10);
            page.addView(choice, params);
            choice.setOnClickListener(view -> {
                if (selectedAnswer == -1) {
                    selectedAnswer = choiceIndex;
                    if (selectedAnswer == answers[bankIndex]) {
                        correctAnswers++;
                    } else if (!reviewMode) {
                        int hearts = Math.max(0, preferences.getInt("hearts", MAX_HEARTS) - 1);
                        preferences.edit().putInt("hearts", hearts).apply();
                    }
                    showQuestion();
                }
            });
        }

        if (selectedAnswer >= 0) {
            boolean correct = selectedAnswer == answers[bankIndex];
            LinearLayout feedback = panel(page, correct ? PALE_GREEN : Color.rgb(252, 235, 229), 14, 0, 8, 0, 14);
            addText(feedback, correct ? "Ben fatto!" : "Ci sei quasi", 17, correct ? GREEN : CORAL, true, 0, 0, 0, 4);
            addText(feedback, correct ? "Risposta corretta." : "La risposta giusta e: " + choices[bankIndex][answers[bankIndex]], 14, INK, false, 0, 0, 0, 0);
            boolean outOfHearts = !reviewMode && !correct && preferences.getInt("hearts", MAX_HEARTS) == 0;
            String nextLabel = outOfHearts ? "Torna al percorso" : questionIndex == QUESTIONS_PER_UNIT - 1 ? "Completa" : "Continua";
            addButton(page, nextLabel, GREEN, Color.WHITE, outOfHearts ? this::showHome : this::continueLesson);
        }
    }

    private void continueLesson() {
        if (questionIndex < QUESTIONS_PER_UNIT - 1) {
            questionIndex++;
            selectedAnswer = -1;
            showQuestion();
            return;
        }
        if (reviewMode) {
            recordReview();
        } else {
            recordLesson();
        }
        showHome();
    }

    private void recordLesson() {
        int earnedXp = correctAnswers * 5 + 10;
        preferences.edit()
                .putInt("xp", preferences.getInt("xp", 0) + earnedXp)
                .putInt("today-xp", preferences.getInt("today-xp", 0) + earnedXp)
                .putInt("lessons", preferences.getInt("lessons", 0) + 1)
                .apply();
        updateStreak();
    }

    private void recordReview() {
        int earnedXp = correctAnswers * 3;
        int hearts = Math.min(MAX_HEARTS, preferences.getInt("hearts", MAX_HEARTS) + 1);
        preferences.edit()
                .putInt("hearts", hearts)
                .putInt("xp", preferences.getInt("xp", 0) + earnedXp)
                .putInt("today-xp", preferences.getInt("today-xp", 0) + earnedXp)
                .apply();
        updateStreak();
        android.widget.Toast.makeText(this, "Ripasso completato: hai recuperato un cuore.", android.widget.Toast.LENGTH_LONG).show();
    }

    private void initializeDailyProgress() {
        String today = dayKey(new Date());
        SharedPreferences.Editor editor = preferences.edit();
        if (!today.equals(preferences.getString("daily-date", ""))) {
            editor.putString("daily-date", today).putInt("today-xp", 0);
        }
        if (!today.equals(preferences.getString("heart-date", ""))) {
            editor.putString("heart-date", today).putInt("hearts", MAX_HEARTS);
        }
        editor.apply();
    }

    private void updateStreak() {
        String today = dayKey(new Date());
        String lastDay = preferences.getString("last-lesson-day", "");
        if (today.equals(lastDay)) {
            return;
        }
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        int streak = dayKey(yesterday.getTime()).equals(lastDay) ? preferences.getInt("streak", 0) + 1 : 1;
        preferences.edit().putString("last-lesson-day", today).putInt("streak", streak).apply();
    }

    private String dayKey(Date date) {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(date);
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
        addText(page, "Completa il ripasso per recuperare un cuore. Gli errori non consumano cuori in questa modalita.", 14, MUTED, false, 0, 0, 0, 14);
        addButton(page, "Inizia il ripasso", GREEN, Color.WHITE, this::startReview);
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
        addText(panel, "CUORI DISPONIBILI", 12, MUTED, true, 0, 0, 0, 5);
        addText(panel, preferences.getInt("hearts", MAX_HEARTS) + " / " + MAX_HEARTS, 22, CORAL, true, 0, 0, 14, 15);
        addText(panel, "SERIE MIGLIORE", 12, MUTED, true, 0, 0, 0, 5);
        addText(panel, preferences.getInt("streak", 0) + " giorni", 22, GREEN, true, 0, 0, 0, 0);
        addBottomNav("profile");
    }

    private void addCourseUnit(LinearLayout parent, int unit, int completedUnits) {
        boolean locked = unit > completedUnits;
        boolean complete = unit < completedUnits;
        int accent = locked ? MUTED : complete ? GREEN : CORAL;
        LinearLayout item = panel(parent, locked ? Color.rgb(239, 242, 237) : Color.WHITE, 16, 0, 0, 0, 10);
        LinearLayout contents = new LinearLayout(this);
        contents.setOrientation(LinearLayout.HORIZONTAL);
        contents.setGravity(Gravity.CENTER_VERTICAL);
        item.addView(contents, new LinearLayout.LayoutParams(-1, -2));

        TextView marker = text(complete ? "OK" : String.format(Locale.US, "%02d", unit + 1), 14, Color.WHITE, true);
        marker.setGravity(Gravity.CENTER);
        marker.setBackground(background(accent, 24, accent, 0));
        contents.addView(marker, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(0, -2, 1);
        detailsParams.setMargins(dp(12), 0, 0, 0);
        contents.addView(details, detailsParams);
        addText(details, unitTitles[unit], 16, INK, true, 0, 0, 0, 3);
        addText(details, complete ? "COMPLETATA" : locked ? "BLOCCATA" : "6 esercizi · 5 XP per risposta corretta", 12, accent, true, 0, 0, 0, 0);

        if (!locked) {
            item.setOnClickListener(view -> startLesson(unit));
            item.setContentDescription((complete ? "Ripeti unita " : "Inizia unita ") + unitTitles[unit]);
        }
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