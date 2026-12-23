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
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    // Duolinguo Brand Colors
    private static final int COLOR_TEXT = Color.rgb(45, 55, 72);
    private static final int COLOR_MUTED = Color.rgb(113, 128, 150);
    private static final int COLOR_GREEN = Color.rgb(88, 204, 2);
    private static final int COLOR_GREEN_DARK = Color.rgb(80, 185, 2);
    private static final int COLOR_GREEN_BG = Color.rgb(215, 255, 203);
    private static final int COLOR_BLUE = Color.rgb(28, 176, 246);
    private static final int COLOR_BLUE_BG = Color.rgb(222, 245, 255);
    private static final int COLOR_CORAL = Color.rgb(255, 75, 75);
    private static final int COLOR_CORAL_BG = Color.rgb(255, 235, 235);
    private static final int COLOR_BORDER = Color.rgb(229, 231, 235);
    private static final int COLOR_WHITE = Color.WHITE;

    private static final int MAX_HEARTS = 5;
    private static final int QUESTIONS_PER_UNIT = 5;
    private static final int DAILY_GOAL_XP = 50;

    // Multiple languages supported natively like Duolinguo (Spanish, French, German, English, Portuguese, Japanese, etc.)
    private final String[] languageNames = {"Inglese", "Spagnolo", "Francese", "Tedesco", "Portoghese", "Giapponese", "Cinese", "Russo"};
    private final String[] languageFlags = {"🇬🇧", "🇪🇸", "🇫🇷", "🇩🇪", "🇵🇹", "🇯🇵", "🇨🇳", "🇷🇺"};

    // Units per language course
    private final String[] unitTitles = {
        "Fondamenti 1", "Saluti", "Cibo", "Fondamenti 2", "animali", "Famiglia", "Shopping", "Colori", "Tempo libero"
    };

    // Comprehensive phrase database for exercises
    private final String[] prompts = {
        "Good morning", "Hello, how are you?", "Thank you very much", "Water, please", "Nice to meet you",
        "Hola, ¿cómo estás?", "Buenos días", "Por favor", "Gracias", "Mucho gusto",
        "Bonjour", "Comment ça va ?", "S'il vous plaît", "Merci", "Enchanté",
        "Guten Tag", "Wie geht es dir?", "Bitte", "Danke", "Auf Wiedersehen"
    };

    private final String[][] choices = {
        {"Buongiorno", "Arrivederci", "Buonanotte", "Ciao"},
        {"Ciao, come stai?", "Chi sei?", "Dove vai?", "Buongiorno"},
        {"Grazie mille", "Prego", "Mi dispiace", "Arrivederci"},
        {"Acqua, per favore", "Un caffe", "Il conto", "Il menu"},
        {"Piacere di conoscerti", "A dopo", "Buona giornata", "Ciao"},
        {"Hola, ¿cómo estás?", "Adiós", "Buenas noches", "Por favor"},
        {"Buenos días", "Buenas tardes", "Hola", "Gracias"},
        {"Por favor", "Gracias", "Mucho gusto", "Adiós"},
        {"Gracias", "Lo siento", "Por favor", "Hola"},
        {"Mucho gusto", "Hasta luego", "Buenos días", "Por favor"},
        {"Bonjour", "Salut", "Au revoir", "Bonne nuit"},
        {"Comment ça va ?", "Ça va bien", "Salut", "Merci"},
        {"S'il vous plaît", "Merci", "Pardon", "Bonjour"},
        {"Merci", "S'il vous plaît", "Au revoir", "Salut"},
        {"Enchanté", "Bonjour", "Salut", "Merci"},
        {"Guten Tag", "Auf Wiedersehen", "Danke", "Bitte"},
        {"Wie geht es dir?", "Guten Morgen", "Tschüss", "Danke"},
        {"Bitte", "Danke", "Guten Tag", "Auf Wiedersehen"},
        {"Danke", "Bitte", "Tschüss", "Hallo"},
        {"Auf Wiedersehen", "Guten Tag", "Danke", "Bitte"}
    };

    private final int[] answers = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};

    private SharedPreferences preferences;
    private LinearLayout page;
    private int currentLanguageIndex = 0;
    private int questionIndex = 0;
    private int selectedAnswer = -1;
    private int lessonUnit = 0;
    private int correctAnswers = 0;
    private boolean reviewMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(COLOR_WHITE);
        getWindow().setNavigationBarColor(COLOR_WHITE);
        preferences = getSharedPreferences("duolinguo_store", MODE_PRIVATE);
        initializeProgress();
        showHome();
    }

    private void initializeProgress() {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        SharedPreferences.Editor editor = preferences.edit();
        if (!today.equals(preferences.getString("date", ""))) {
            editor.putString("date", today).putInt("today_xp", 0);
        }
        if (preferences.getInt("hearts", -1) == -1) {
            editor.putInt("hearts", MAX_HEARTS);
        }
        editor.apply();
    }

    private void buildPage() {
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(COLOR_WHITE);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(16), dp(16), dp(16));

        scroll.addView(page);
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(shell);
    }

    private void showHome() {
        buildPage();

        // Top Header: Language Selector & Stats Bar (Streak, XP, Hearts)
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView langSelector = text(languageFlags[currentLanguageIndex] + "  " + languageNames[currentLanguageIndex] + " ▾", 16, COLOR_TEXT, true);
        langSelector.setPadding(dp(8), dp(6), dp(12), dp(6));
        langSelector.setBackground(roundedBox(COLOR_WHITE, 16, COLOR_BORDER, 1));
        langSelector.setOnClickListener(v -> showLanguageSelector());
        topBar.addView(langSelector);

        LinearLayout statsLayout = new LinearLayout(this);
        statsLayout.setOrientation(LinearLayout.HORIZONTAL);
        statsLayout.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        TextView streakView = text("🔥 " + preferences.getInt("streak", 0), 14, Color.rgb(255, 140, 0), true);
        streakView.setPadding(dp(6), 0, dp(6), 0);
        statsLayout.addView(streakView);

        TextView xpView = text("⚡ " + preferences.getInt("xp", 0), 14, Color.rgb(168, 85, 247), true);
        xpView.setPadding(dp(6), 0, dp(6), 0);
        statsLayout.addView(xpView);

        TextView heartsView = text("❤️ " + preferences.getInt("hearts", MAX_HEARTS), 14, COLOR_CORAL, true);
        heartsView.setPadding(dp(6), 0, 0, 0);
        statsLayout.addView(heartsView);

        topBar.addView(statsLayout, new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(topBar, new LinearLayout.LayoutParams(-1, -2));

        // Daily Goal Card
        LinearLayout goalCard = new LinearLayout(this);
        goalCard.setOrientation(LinearLayout.VERTICAL);
        goalCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        goalCard.setBackground(roundedBox(COLOR_BLUE_BG, 16, COLOR_BLUE, 1));
        LinearLayout.LayoutParams goalParams = new LinearLayout.LayoutParams(-1, -2);
        goalParams.topMargin = dp(16);
        goalParams.bottomMargin = dp(16);

        TextView goalTitle = text("OBIETTIVO GIORNALIERO", 12, COLOR_BLUE, true);
        goalCard.addView(goalTitle);

        int todayXp = preferences.getInt("today_xp", 0);
        TextView goalProgressText = documentText(todayXp + " / " + DAILY_GOAL_XP + " XP", 16, COLOR_TEXT, true);
        goalProgressText.setPadding(0, dp(4), 0, dp(8));
        goalCard.addView(goalProgressText);

        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(DAILY_GOAL_XP);
        bar.setProgress(Math.min(todayXp, DAILY_GOAL_XP));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(COLOR_BLUE));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(COLOR_WHITE));
        goalCard.addView(bar, new LinearLayout.LayoutParams(-1, dp(8)));

        page.addView(goalCard, goalParams);

        // Learning Path Header
        TextView pathHeader = text("PERCORSO DI APPRENDIMENTO", 14, COLOR_MUTED, true);
        pathHeader.setPadding(0, dp(8), 0, dp(12));
        page.addView(pathHeader);

        // Duolinguo Path Nodes
        int completed = preferences.getInt("lessons_completed_" + currentLanguageIndex, 0);
        for (int i = 0; i < unitTitles.length; i++) {
            final int unitId = i;
            boolean isCompleted = i < completed;
            boolean isCurrent = i == completed;
            boolean isLocked = i > completed;

            LinearLayout nodeWrapper = new LinearLayout(this);
            nodeWrapper.setOrientation(LinearLayout.VERTICAL);
            nodeWrapper.setGravity(Gravity.CENTER_HORIZONTAL);
            nodeWrapper.setPadding(0, dp(6), 0, dp(6));

            // Unit title card
            LinearLayout titleBox = new LinearLayout(this);
            titleBox.setOrientation(LinearLayout.VERTICAL);
            titleBox.setPadding(dp(16), dp(12), dp(16), dp(12));
            int boxBg = isCurrent ? COLOR_GREEN : (isCompleted ? Color.rgb(240, 243, 246) : Color.rgb(248, 250, 252));
            titleBox.setBackground(roundedBox(boxBg, 16, isCurrent ? COLOR_GREEN_DARK : COLOR_BORDER, 1));

            TextView unitNum = text("UNITÀ " + (i + 1), 11, isCurrent ? COLOR_WHITE : COLOR_MUTED, true);
            titleBox.addView(unitNum);

            TextView unitName = text(unitTitles[i], 16, isCurrent ? COLOR_WHITE : COLOR_TEXT, true);
            unitName.setPadding(0, dp(2), 0, 0);
            titleBox.addView(unitName);

            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
            titleParams.bottomMargin = dp(8);
            nodeWrapper.addView(titleBox, titleParams);

            // Node Circle Button
            TextView nodeBtn = text(isCompleted ? "★" : (isCurrent ? "▶" : "🔒"), 20, COLOR_WHITE, true);
            nodeBtn.setGravity(Gravity.CENTER);
            int circleBg = isLocked ? Color.rgb(203, 213, 225) : (isCurrent ? COLOR_GREEN : COLOR_BLUE);
            nodeBtn.setBackground(roundedBox(circleBg, 32, circleBg, 0));

            LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(dp(56), dp(56));
            circleParams.gravity = Gravity.CENTER_HORIZONTAL;
            nodeWrapper.addView(nodeBtn, circleParams);

            if (!isLocked) {
                nodeBtn.setOnClickListener(v -> startLesson(unitId));
                titleBox.setOnClickListener(v -> startLesson(unitId));
            }

            page.addView(nodeWrapper);
        }

        addBottomNav("home");
    }

    private void showLanguageSelector() {
        buildPage();
        TextView title = text("I tuoi corsi di lingua", 22, COLOR_TEXT, true);
        title.setPadding(0, 0, 0, 16);
        page.addView(title);

        for (int i = 0; i < languageNames.length; i++) {
            final int langIdx = i;
            LinearLayout langRow = new LinearLayout(this);
            langRow.setOrientation(LinearLayout.HORIZONTAL);
            langRow.setGravity(Gravity.CENTER_VERTICAL);
            langRow.setPadding(dp(16), dp(16), dp(16), dp(16));

            boolean active = (i == currentLanguageIndex);
            langRow.setBackground(roundedBox(active ? COLOR_GREEN_BG : Color.rgb(248, 250, 252), 16, active ? COLOR_GREEN : COLOR_BORDER, active ? 2 : 1));

            TextView flagName = text(languageFlags[i] + "   " + languageNames[i], 18, COLOR_TEXT, true);
            langRow.addView(flagName, new LinearLayout.LayoutParams(0, -2, 1));

            if (active) {
                TextView activeBadge = text("In corso", 14, COLOR_GREEN_DARK, true);
                langRow.addView(activeBadge);
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = dp(12);
            page.addView(langRow, params);

            langRow.setOnClickListener(v -> {
                currentLanguageIndex = langIdx;
                showHome();
            });
        }

        addButton("Torna al percorso", COLOR_BLUE, COLOR_WHITE, this::showHome);
    }

    private void startLesson(int unit) {
        if (preferences.getInt("hearts", MAX_HEARTS) <= 0) {
            Toast.makeText(this, "Non hai cuori disponibili! Fai un ripasso per recuperarli.", Toast.LENGTH_LONG).show();
            return;
        }
        lessonUnit = unit;
        reviewMode = false;
        questionIndex = 0;
        selectedAnswer = -1;
        correctAnswers = 0;
        showQuestion();
    }

    private void startReview() {
        reviewMode = true;
        questionIndex = 0;
        selectedAnswer = -1;
        correctAnswers = 0;
        showQuestion();
    }

    private void showQuestion() {
        buildPage();

        // Top Lesson Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView closeBtn = text("✕", 20, COLOR_MUTED, true);
        closeBtn.setOnClickListener(v -> showHome());
        topBar.addView(closeBtn);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(QUESTIONS_PER_UNIT);
        pb.setProgress(questionIndex + 1);
        pb.setProgressTintList(android.content.res.ColorStateList.valueOf(COLOR_GREEN));
        pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(COLOR_BORDER));
        LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(0, dp(12), 1);
        pbParams.setMargins(dp(16), 0, dp(16), 0);
        topBar.addView(pb, pbParams);

        TextView heartsView = text("❤️ " + preferences.getInt("hearts", MAX_HEARTS), 14, COLOR_CORAL, true);
        topBar.addView(heartsView);

        page.addView(topBar, new LinearLayout.LayoutParams(-1, -2));

        // Question Prompt
        TextView qTitle = text("Traduci questa frase", 22, COLOR_TEXT, true);
        qTitle.setPadding(0, dp(24), 0, dp(16));
        page.addView(qTitle);

        LinearLayout bubble = new LinearLayout(this);
        bubble.setPadding(dp(16), dp(16), dp(16), dp(16));
        bubble.setBackground(roundedBox(Color.rgb(247, 250, 252), 16, COLOR_BORDER, 1));

        int promptIdx = (lessonUnit * QUESTIONS_PER_UNIT + questionIndex) % prompts.length;
        TextView promptText = text(prompts[promptIdx], 20, COLOR_TEXT, true);
        bubble.addView(promptText);

        LinearLayout.LayoutParams bubbleParams = new LinearLayout.LayoutParams(-1, -2);
        bubbleParams.bottomMargin = dp(24);
        page.addView(bubble, bubbleParams);

        // Choices
        int[] currentChoicesIdx = {promptIdx, (promptIdx + 1) % choices.length, (promptIdx + 2) % choices.length};
        for (int i = 0; i < 3; i++) {
            final int choiceNum = i;
            String choiceStr = choices[currentChoicesIdx[0]][i];

            TextView choiceBox = text(choiceStr, 16, COLOR_TEXT, true);
            choiceBox.setPadding(dp(16), dp(16), dp(16), dp(16));

            boolean isSelected = (selectedAnswer == i);
            int bg = isSelected ? COLOR_BLUE_BG : COLOR_WHITE;
            int border = isSelected ? COLOR_BLUE : COLOR_BORDER;
            choiceBox.setBackground(roundedBox(bg, 16, border, 2));

            LinearLayout.LayoutParams choiceParams = new LinearLayout.LayoutParams(-1, -2);
            choiceParams.bottomMargin = dp(12);
            page.addView(choiceBox, choiceParams);

            choiceBox.setOnClickListener(v -> {
                if (selectedAnswer == -1) {
                    selectedAnswer = choiceNum;
                    showQuestion();
                }
            });
        }

        // Bottom Action Button / Feedback
        if (selectedAnswer == -1) {
            addButton("VERIFICA", Color.rgb(229, 231, 235), Color.rgb(156, 163, 175), () -> {});
        } else {
            boolean correct = (selectedAnswer == answers[promptIdx]);
            if (correct) {
                LinearLayout feedback = new LinearLayout(this);
                feedback.setOrientation(LinearLayout.VERTICAL);
                feedback.setPadding(dp(16), dp(14), dp(16), dp(14));
                feedback.setBackground(roundedBox(COLOR_GREEN_BG, 16, COLOR_GREEN, 1));
                feedback.addView(text("Ottimo lavoro!", 18, COLOR_GREEN_DARK, true));

                LinearLayout.LayoutParams fbParams = new LinearLayout.LayoutParams(-1, -2);
                fbParams.bottomMargin = dp(12);
                page.addView(feedback, fbParams);

                addButton("CONTINUA", COLOR_GREEN, COLOR_WHITE, () -> {
                    correctAnswers++;
                    proceedLesson(true);
                });
            } else {
                LinearLayout feedback = new LinearLayout(this);
                feedback.setOrientation(LinearLayout.VERTICAL);
                feedback.setPadding(dp(16), dp(14), dp(16), dp(14));
                feedback.setBackground(roundedBox(COLOR_CORAL_BG, 16, COLOR_CORAL, 1));
                feedback.addView(text("Risposta errata", 18, COLOR_CORAL, true));
                feedback.addView(text("La risposta corretta è: " + choices[currentChoicesIdx[0]][answers[promptIdx]], 14, COLOR_TEXT, false));

                LinearLayout.LayoutParams fbParams = new LinearLayout.LayoutParams(-1, -2);
                fbParams.bottomMargin = dp(12);
                page.addView(feedback, fbParams);

                addButton("CONTINUA", COLOR_CORAL, COLOR_WHITE, () -> {
                    if (!reviewMode) {
                        int hearts = Math.max(0, preferences.getInt("hearts", MAX_HEARTS) - 1);
                        preferences.edit().putInt("hearts", hearts).apply();
                    }
                    proceedLesson(false);
                });
            }
        }
    }

    private void proceedLesson(boolean correct) {
        if (questionIndex < QUESTIONS_PER_UNIT - 1) {
            questionIndex++;
            selectedAnswer = -1;
            showQuestion();
        } else {
            // Lesson completed successfully
            SharedPreferences.Editor editor = preferences.edit();
            int xpEarned = correctAnswers * 5 + 10;
            editor.putInt("xp", preferences.getInt("xp", 0) + xpEarned);
            editor.putInt("today_xp", preferences.getInt("today_xp", 0) + xpEarned);

            if (reviewMode) {
                int hearts = Math.min(MAX_HEARTS, preferences.getInt("hearts", MAX_HEARTS) + 1);
                editor.putInt("hearts", hearts);
                Toast.getIntent("Ripasso completato! Hai recuperato un cuore ❤️");
            } else {
                int completedKey = "lessons_completed_" + currentLanguageIndex;
                int currentCompleted = preferences.getInt(completedKey, 0);
                if (lessonUnit >= currentCompleted) {
                    editor.putInt(completedKey, currentCompleted + 1);
                }
                updateStreak(editor);
            }
            editor.apply();
            showHome();
        }
    }

    private void updateStreak(SharedPreferences.Editor editor) {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String lastDay = preferences.getString("last_day", "");
        if (!today.equals(lastDay)) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -1);
            String yesterday = new SimpleDateFormat("yyyyMMdd", Locale.US).format(cal.getTime());
            int streak = yesterday.equals(lastDay) ? preferences.getInt("streak", 0) + 1 : 1;
            editor.putString("last_day", today).putInt("streak", streak);
        }
    }

    private void showReview() {
        buildPage();
        TextView title = text("Ripasso per cuori", 22, COLOR_TEXT, true);
        title.setPadding(0, 0, 0, 12);
        page.addView(title);

        LinearLayout desc = new LinearLayout(this);
        desc.setPadding(dp(16), dp(16), dp(16), dp(16));
        desc.setBackground(roundedBox(COLOR_BLUE_BG, 16, COLOR_BLUE, 1));
        desc.addView(text("Esercitati sugli argomenti passati per rigenerare i cuori persi e mantenere la tua serie attiva.", 16, COLOR_TEXT, false));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(24);
        page.addView(desc, params);

        addButton("INIZIA RIPASSO", COLOR_BLUE, COLOR_WHITE, this::startReview);
        addBottomNav("review");
    }

    private void showProfile() {
        buildPage();
        TextView title = text("Profilo utente", 22, COLOR_TEXT, true);
        title.setPadding(0, 0, 0, 16);
        page.addView(title);

        addStatCard("PUNTI XP TOTALI", String.valueOf(preferences.getInt("xp", 0)), COLOR_GREEN);
        addStatCard("GIORNI DI SERIE (STREAK)", preferences.getInt("streak", 0) + " giorni", Color.rgb(255, 140, 0));
        addStatCard("CUORI DISPONIBILI", preferences.getInt("hearts", MAX_HEARTS) + " / " + MAX_HEARTS, COLOR_CORAL);

        addBottomNav("profile");
    }

    private void addStatCard(String label, String value, int accentColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(roundedBox(Color.rgb(248, 250, 252), 16, COLOR_BORDER, 1));

        TextView lbl = text(label, 12, COLOR_MUTED, true);
        card.addView(lbl);

        TextView val = text(value, 24, accentColor, true);
        val.setPadding(0, dp(4), 0, 0);
        card.addView(val);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        page.addView(card, params);
    }

    private void addBottomNav(String selected) {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(COLOR_WHITE);
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));

        String[] labels = {"🏠 Percorso", "💡 Ripasso", "👤 Profilo"};
        String[] keys = {"home", "review", "profile"};

        for (int i = 0; i < labels.length; i++) {
            final String key = keys[i];
            TextView item = text(labels[i], 14, selected.equals(key) ? COLOR_GREEN : COLOR_MUTED, selected.equals(key));
            item.setGravity(Gravity.CENTER);
            nav.addView(item, new LinearLayout.LayoutParams(0, dp(48), 1));
            item.setOnClickListener(v -> {
                if ("home".equals(key)) showHome();
                else if ("review".equals(key)) showReview();
                else showProfile();
            });
        }
        ((LinearLayout) ((View) page.getParent()).getParent()).addView(nav, new LinearLayout.LayoutParams(-1, -2));
    }

    private void addButton(String label, int bgColor, int fgColor, Runnable action) {
        TextView btn = text(label, 16, fgColor, true);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(roundedBox(bgColor, 16, bgColor, 0));
        btn.setMinHeight(dp(52));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(52));
        params.topMargin = dp(12);
        page.addView(btn, params);
        btn.setOnClickListener(v -> action.run());
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(size);
        tv.setTextColor(color);
        tv.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return tv;
    }

    private TextView documentText(String value, int size, int color, boolean bold) {
        return text(value, size, color, bold);
    }

    private GradientDrawable roundedBox(int fillColor, int radiusDp, int strokeColor, int strokeWidthDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeWidthDp > 0) {
            drawable.setStroke(dp(strokeWidthDp), strokeColor);
        }
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
