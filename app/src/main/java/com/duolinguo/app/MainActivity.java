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
    // Exact Duolinguo Palette
    private static final int DUO_GREEN = Color.rgb(88, 204, 2);
    private static final int DUO_GREEN_DARK = Color.rgb(80, 185, 2);
    private static final int DUO_GREEN_BG = Color.rgb(215, 255, 203);
    private static final int DUO_BLUE = Color.rgb(28, 176, 246);
    private static final int DUO_BLUE_BG = Color.rgb(222, 245, 255);
    private static final int DUO_CORAL = Color.rgb(255, 75, 75);
    private static final int DUO_CORAL_BG = Color.rgb(255, 235, 235);
    private static final int DUO_TEXT = Color.rgb(45, 55, 72);
    private static final int DUO_MUTED = Color.rgb(113, 128, 150);
    private static final int DUO_BORDER = Color.rgb(229, 231, 235);
    private static final int WHITE = Color.WHITE;

    private static final int DAILY_GOAL_XP = 50;

    // Courses inspired by duolingo-clone schema (Spanish, French, Italian, German, etc.)
    private final String[] courses = {"Spanish (Español)", "French (Français)", "Italian (Italiano)", "German (Deutsch)"};
    private final String[] courseFlags = {"🇪🇸", "🇫🇷", "🇮🇹", "🇩🇪"};

    // Units exactly matching duolingo-clone seeding structure
    private final String[] unitTitles = {"Unit 1: Basics", "Unit 2: Intermediate", "Unit 3: Advanced Conversation"};
    private final String[] unitDescriptions = {
        "Learn the basics of the language with nouns and verbs",
        "Master intermediate phrases and everyday sentences",
        "Explore advanced vocabulary and conversational grammar"
    };

    // Lessons per unit
    private final String[] lessonTitles = {"Nouns", "Verbs", "Adjectives", "Phrases", "Sentences"};

    // Challenges extracted directly from duolingo-clone production seed data
    private final String[] questions = {
        "Which one of this is \"the man\"?",
        "Which one of this is \"the woman\"?",
        "Which one of this is \"the boy\"?",
        "\"the man\"",
        "Which one of this is \"the zombie\"?",
        "Which one of this is \"the robot\"?",
        "Which one of this is \"the girl\"?",
        "\"the zombie\""
    };

    private final String[][] options = {
        {"el hombre", "la mujer", "el chico"},
        {"la mujer", "el chico", "el hombre"},
        {"la mujer", "el hombre", "el chico"},
        {"la mujer", "el hombre", "el chico"},
        {"el hombre", "la mujer", "el zombie"},
        {"el robot", "el zombie", "el chico"},
        {"la nina", "el zombie", "el hombre"},
        {"la mujer", "el zombie", "el chico"}
    };

    private final int[] correctAnswers = {0, 0, 2, 1, 2, 0, 0, 1};

    private SharedPreferences preferences;
    private LinearLayout page;
    private int currentCourseIndex = 0;
    private int currentUnitIndex = 0;
    private int currentLessonIndex = 0;
    private int challengeIndex = 0;
    private int selectedOption = -1;
    private int correctCount = 0;
    private boolean inLesson = false;
    private boolean inShop = false;
    private boolean inLeaderboard = false;
    private boolean inQuests = false;
    private boolean inCourses = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(WHITE);
        getWindow().setNavigationBarColor(WHITE);
        preferences = getSharedPreferences("duolingo_clone_store", MODE_PRIVATE);
        initializeProgress();
        showHome();
    }

    private void initializeProgress() {
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        SharedPreferences.Editor editor = preferences.edit();
        if (!today.equals(preferences.getString("date", ""))) {
            editor.putString("date", today).putInt("today_xp", 0);
        }
        editor.apply();
    }

    private void buildPage() {
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(WHITE);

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
        inLesson = false;
        inShop = false;
        inLeaderboard = false;
        inQuests = false;
        inCourses = false;
        buildPage();

        // Top Header Bar: Course Selector & Stats (Streak, XP, Unlimited Hearts)
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView courseSelector = text(courseFlags[currentCourseIndex] + "  " + courses[currentCourseIndex] + " ▾", 15, DUO_TEXT, true);
        courseSelector.setPadding(dp(10), dp(8), dp(12), dp(8));
        courseSelector.setBackground(roundedBox(WHITE, 16, DUO_BORDER, 1));
        courseSelector.setOnClickListener(v -> showCoursesPage());
        topBar.addView(courseSelector);

        LinearLayout statsLayout = new LinearLayout(this);
        statsLayout.setOrientation(LinearLayout.HORIZONTAL);
        statsLayout.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        TextView streakView = text("🔥 " + preferences.getInt("streak", 0), 14, Color.rgb(255, 140, 0), true);
        streakView.setPadding(dp(6), 0, dp(6), 0);
        statsLayout.addView(streakView);

        TextView xpView = text("⚡ " + preferences.getInt("xp", 0), 14, Color.rgb(168, 85, 247), true);
        xpView.setPadding(dp(6), 0, dp(6), 0);
        statsLayout.addView(xpView);

        TextView heartsView = text("❤️ Illimitati", 14, DUO_CORAL, true);
        heartsView.setPadding(dp(6), 0, 0, 0);
        statsLayout.addView(heartsView);

        topBar.addView(statsLayout, new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(topBar, new LinearLayout.LayoutParams(-1, -2));

        // Daily Goal Widget
        LinearLayout goalCard = new LinearLayout(this);
        goalCard.setOrientation(LinearLayout.VERTICAL);
        goalCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        goalCard.setBackground(roundedBox(DUO_BLUE_BG, 16, DUO_BLUE, 1));
        LinearLayout.LayoutParams goalParams = new LinearLayout.LayoutParams(-1, -2);
        goalParams.topMargin = dp(16);
        goalParams.bottomMargin = dp(16);

        TextView goalTitle = text("OBIETTIVO GIORNALIERO (DUOLINGO-CLONE)", 12, DUO_BLUE, true);
        goalCard.addView(goalTitle);

        int todayXp = preferences.getInt("today_xp", 0);
        TextView goalProgressText = text(todayXp + " / " + DAILY_GOAL_XP + " XP", 16, DUO_TEXT, true);
        goalProgressText.setPadding(0, dp(4), 0, dp(8));
        goalCard.addView(goalProgressText);

        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(DAILY_GOAL_XP);
        bar.setProgress(Math.min(todayXp, DAILY_GOAL_XP));
        bar.setProgressTintList(android.content.res.ColorStateList.valueOf(DUO_BLUE));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(WHITE));
        goalCard.addView(bar, new LinearLayout.LayoutParams(-1, dp(8)));

        page.addView(goalCard, goalParams);

        // Learning Path Header
        TextView pathHeader = text("PERCORSO DI APPRENDIMENTO (UNITÀ & LEZIONI)", 14, DUO_MUTED, true);
        pathHeader.setPadding(0, dp(8), 0, dp(12));
        page.addView(pathHeader);

        // Render Units and Lessons matching duolingo-clone database schema
        for (int u = 0; u < unitTitles.length; u++) {
            final int unitIdx = u;

            LinearLayout unitBox = new LinearLayout(this);
            unitBox.setOrientation(LinearLayout.VERTICAL);
            unitBox.setPadding(dp(16), dp(14), dp(16), dp(14));
            unitBox.setBackground(roundedBox(Color.rgb(248, 250, 252), 16, DUO_BORDER, 1));
            LinearLayout.LayoutParams unitParams = new LinearLayout.LayoutParams(-1, -2);
            unitParams.bottomMargin = dp(12);

            TextView unitTitleView = text(unitTitles[u], 18, DUO_TEXT, true);
            unitBox.addView(unitTitleView);

            TextView unitDescView = text(unitDescriptions[u], 13, DUO_MUTED, false);
            unitDescView.setPadding(0, dp(2), 0, dp(10));
            unitBox.addView(unitDescView);

            // Lessons in unit
            for (int l = 0; l < lessonTitles.length; l++) {
                final int lessonIdx = l;
                LinearLayout lessonRow = new LinearLayout(this);
                lessonRow.setOrientation(LinearLayout.HORIZONTAL);
                lessonRow.setGravity(Gravity.CENTER_VERTICAL);
                lessonRow.setPadding(dp(12), dp(10), dp(12), dp(10));
                lessonRow.setBackground(roundedBox(WHITE, 12, DUO_GREEN, 1));

                TextView lessonText = text("Lezione " + (l + 1) + ": " + lessonTitles[l], 15, DUO_TEXT, true);
                lessonRow.addView(lessonText, new LinearLayout.LayoutParams(0, -2, 1));

                TextView startBtn = text("INIZIA ▶", 13, DUO_GREEN, true);
                lessonRow.addView(startBtn);

                LinearLayout.LayoutParams lessonParams = new LinearLayout.LayoutParams(-1, -2);
                lessonParams.topMargin = dp(6);
                unitBox.addView(lessonRow, lessonParams);

                lessonRow.setOnClickListener(v -> startLesson(unitIdx, lessonIdx));
            }

            page.addView(unitBox, unitParams);
        }

        addBottomNav("home");
    }

    private void showCoursesPage() {
        inCourses = true;
        buildPage();
        TextView title = text("Seleziona Corso", 22, DUO_TEXT, true);
        title.setPadding(0, 0, 0, 16);
        page.addView(title);

        for (int i = 0; i < courses.length; i++) {
            final int cIdx = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(16), dp(16), dp(16));

            boolean active = (i == currentCourseIndex);
            row.setBackground(roundedBox(active ? DUO_GREEN_BG : Color.rgb(248, 250, 252), 16, active ? DUO_GREEN : DUO_BORDER, active ? 2 : 1));

            TextView name = text(courseFlags[i] + "   " + courses[i], 18, DUO_TEXT, true);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));

            if (active) {
                row.addView(text("Attivo", 14, DUO_GREEN_DARK, true));
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = dp(12);
            page.addView(row, params);

            row.setOnClickListener(v -> {
                currentCourseIndex = cIdx;
                showHome();
            });
        }

        addButton("Torna al percorso", DUO_BLUE, WHITE, this::showHome);
    }

    private void showShop() {
        inShop = true;
        buildPage();
        TextView title = text("Negozio", 22, DUO_TEXT, true);
        title.setPadding(0, 0, 0, 16);
        page.addView(title);

        // Shop items matching duolingo-clone shop page
        addShopItem("❤️ Ricarica Cuori", "Ripristina subito i tuoi cuori al massimo.", "GRATIS");
        addShopItem("⚡ Cuori Illimitati (PRO)", "Gioca senza mai perdere cuori come su duolingo-clone.", "ATTIVO");

        addBottomNav("shop");
    }

    private void addShopItem(String name, String desc, String price) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(roundedBox(Color.rgb(248, 250, 252), 16, DUO_BORDER, 1));

        card.addView(text(name, 18, DUO_TEXT, true));
        TextView d = text(desc, 13, DUO_MUTED, false);
        d.setPadding(0, dp(4), 0, dp(12));
        card.addView(d);

        TextView btn = text(price, 14, DUO_GREEN, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(12), dp(8), dp(12), dp(8));
        btn.setBackground(roundedBox(DUO_GREEN_BG, 12, DUO_GREEN, 1));
        card.addView(btn, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        page.addView(card, params);

        btn.setOnClickListener(v -> Toast.makeText(this, "Acquisto completato con successo!", Toast.LENGTH_SHORT).show());
    }

    private void showLeaderboard() {
        inLeaderboard = true;
        buildPage();
        TextView title = text("Classifica Community", 22, DUO_TEXT, true);
        title.setPadding(0, 0, 0, 16);
        page.addView(title);

        // Top learners matching duolingo-clone leaderboard query
        String[] users = {"Sanidhya Verma", "Maria Rossi", "Jack (Tu)", "Giovanni Bianchi", "Sofia Romano"};
        int[] pts = {1420, 1280, preferences.getInt("xp", 350), 950, 820};

        for (int i = 0; i < users.length; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            row.setBackground(roundedBox(Color.rgb(248, 250, 252), 16, DUO_BORDER, 1));

            TextView rank = text((i + 1) + "°", 16, i == 0 ? Color.rgb(255, 180, 0) : DUO_TEXT, true);
            rank.setPadding(0, 0, dp(16), 0);
            row.addView(rank);

            TextView uname = text(users[i], 16, DUO_TEXT, true);
            row.addView(uname, new LinearLayout.LayoutParams(0, -2, 1));

            TextView points = text(pts[i] + " XP", 16, Color.rgb(168, 85, 247), true);
            row.addView(points);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = dp(10);
            page.addView(row, params);
        }

        addBottomNav("leaderboard");
    }

    private void showQuests() {
        inQuests = true;
        buildPage();
        TextView title = text("Missioni e Obiettivi", 22, DUO_TEXT, true);
        title.setPadding(0, 0, 0, 16);
        page.addView(title);

        addQuestItem("Guadagna 20 XP", preferences.getInt("today_xp", 0), 20);
        addQuestItem("Guadagna 50 XP", preferences.getInt("today_xp", 0), 50);
        addQuestItem("Guadagna 100 XP", preferences.getInt("today_xp", 0), 100);

        addBottomNav("quests");
    }

    private void addQuestItem(String title, int current, int target) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(roundedBox(Color.rgb(248, 250, 252), 16, DUO_BORDER, 1));

        card.addView(text(title, 16, DUO_TEXT, true));

        ProgressBar pBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pBar.setMax(target);
        pBar.setProgress(Math.min(current, target));
        pBar.setProgressTintList(android.content.res.ColorStateList.valueOf(DUO_GREEN));
        pBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(DUO_BORDER));

        LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(-1, dp(8));
        pbParams.topMargin = dp(8);
        pbParams.bottomMargin = dp(4);
        card.addView(pBar, pbParams);

        TextView prog = text(Math.min(current, target) + " / " + target + " XP", 12, DUO_MUTED, false);
        card.addView(prog);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(12);
        page.addView(card, params);
    }

    private void startLesson(int unit, int lesson) {
        currentUnitIndex = unit;
        currentLessonIndex = lesson;
        inLesson = true;
        challengeIndex = 0;
        selectedOption = -1;
        correctCount = 0;
        showQuestion();
    }

    private void showQuestion() {
        buildPage();

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView closeBtn = text("✕", 20, DUO_MUTED, true);
        closeBtn.setOnClickListener(v -> showHome());
        topBar.addView(closeBtn);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(QUESTIONS_PER_UNIT);
        pb.setProgress(challengeIndex + 1);
        pb.setProgressTintList(android.content.res.ColorStateList.valueOf(DUO_GREEN));
        pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(DUO_BORDER));
        LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(0, dp(12), 1);
        pbParams.setMargins(dp(16), 0, dp(16), 0);
        topBar.addView(pb, pbParams);

        TextView heartsView = text("❤️ Illimitati", 14, DUO_CORAL, true);
        topBar.addView(heartsView);

        page.addView(topBar, new LinearLayout.LayoutParams(-1, -2));

        TextView qTitle = text("Traduci questa frase (duolingo-clone challenge)", 22, DUO_TEXT, true);
        qTitle.setPadding(0, dp(24), 0, dp(16));
        page.addView(qTitle);

        LinearLayout bubble = new LinearLayout(this);
        bubble.setPadding(dp(16), dp(16), dp(16), dp(16));
        bubble.setBackground(roundedBox(Color.rgb(247, 250, 252), 16, DUO_BORDER, 1));

        int qIdx = challengeIndex % questions.length;
        TextView promptText = text(questions[qIdx], 20, DUO_TEXT, true);
        bubble.addView(promptText);

        LinearLayout.LayoutParams bubbleParams = new LinearLayout.LayoutParams(-1, -2);
        bubbleParams.bottomMargin = dp(24);
        page.addView(bubble, bubbleParams);

        String[] currentOpts = options[qIdx];
        for (int i = 0; i < currentOpts.length; i++) {
            final int optNum = i;
            TextView choiceBox = text(currentOpts[i], 16, DUO_TEXT, true);
            choiceBox.setPadding(dp(16), dp(16), dp(16), dp(16));

            boolean isSelected = (selectedOption == i);
            int bg = isSelected ? DUO_BLUE_BG : WHITE;
            int border = isSelected ? DUO_BLUE : DUO_BORDER;
            choiceBox.setBackground(roundedBox(bg, 16, border, 2));

            LinearLayout.LayoutParams choiceParams = new LinearLayout.LayoutParams(-1, -2);
            choiceParams.bottomMargin = dp(12);
            page.addView(choiceBox, choiceParams);

            choiceBox.setOnClickListener(v -> {
                if (selectedOption == -1) {
                    selectedOption = optNum;
                    showQuestion();
                }
            });
        }

        if (selectedOption == -1) {
            addButton("VERIFICA", Color.rgb(229, 231, 235), Color.rgb(156, 163, 175), () -> {});
        } else {
            boolean correct = (selectedOption == correctAnswers[qIdx]);
            if (correct) {
                LinearLayout feedback = new LinearLayout(this);
                feedback.setOrientation(LinearLayout.VERTICAL);
                feedback.setPadding(dp(16), dp(14), dp(16), dp(14));
                feedback.setBackground(roundedBox(DUO_GREEN_BG, 16, DUO_GREEN, 1));
                feedback.addView(text("Ottimo lavoro!", 18, DUO_GREEN_DARK, true));

                LinearLayout.LayoutParams fbParams = new LinearLayout.LayoutParams(-1, -2);
                fbParams.bottomMargin = dp(12);
                page.addView(feedback, fbParams);

                addButton("CONTINUA", DUO_GREEN, WHITE, () -> {
                    correctCount++;
                    proceedLesson();
                });
            } else {
                LinearLayout feedback = new LinearLayout(this);
                feedback.setOrientation(LinearLayout.VERTICAL);
                feedback.setPadding(dp(16), dp(14), dp(16), dp(14));
                feedback.setBackground(roundedBox(DUO_CORAL_BG, 16, DUO_CORAL, 1));
                feedback.addView(text("Risposta errata", 18, DUO_CORAL, true));
                feedback.addView(text("La risposta corretta è: " + currentOpts[correctAnswers[qIdx]], 14, DUO_TEXT, false));

                LinearLayout.LayoutParams fbParams = new LinearLayout.LayoutParams(-1, -2);
                fbParams.bottomMargin = dp(12);
                page.addView(feedback, fbParams);

                addButton("CONTINUA", DUO_CORAL, WHITE, this::proceedLesson);
            }
        }
    }

    private void proceedLesson() {
        if (challengeIndex < QUESTIONS_PER_UNIT - 1) {
            challengeIndex++;
            selectedOption = -1;
            showQuestion();
        } else {
            SharedPreferences.Editor editor = preferences.edit();
            int xpEarned = correctCount * 10 + 20;
            editor.putInt("xp", preferences.getInt("xp", 0) + xpEarned);
            editor.putInt("today_xp", preferences.getInt("today_xp", 0) + xpEarned);

            String completedKey = "lessons_completed_" + currentCourseIndex + "_" + currentUnitIndex;
            int currentCompleted = preferences.getInt(completedKey, 0);
            if (currentLessonIndex >= currentCompleted) {
                editor.putInt(completedKey, currentCompleted + 1);
            }
            editor.apply();

            Toast.makeText(this, "Lezione completata! +" + xpEarned + " XP 🎉", Toast.LENGTH_LONG).show();
            showHome();
        }
    }

    private void addBottomNav(String selected) {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setBackgroundColor(WHITE);
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));

        String[] labels = {"🏠 Percorso", "🛒 Negozio", "🏆 Classifica", "🎯 Missioni"};
        String[] keys = {"home", "shop", "leaderboard", "quests"};

        for (int i = 0; i < labels.length; i++) {
            final String key = keys[i];
            boolean isSel = selected.equals(key);
            TextView item = text(labels[i], 12, isSel ? DUO_GREEN : DUO_MUTED, isSel);
            item.setGravity(Gravity.CENTER);
            nav.addView(item, new LinearLayout.LayoutParams(0, dp(48), 1));
            item.setOnClickListener(v -> {
                if ("home".equals(key)) showHome();
                else if ("shop".equals(key)) showShop();
                else if ("leaderboard".equals(key)) showLeaderboard();
                else if ("quests".equals(key)) showQuests();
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
