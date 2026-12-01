
package com.example.smartquiz;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    static final String[] SUBJECTS = {
            "All Subjects",
            "Data Structures and Algorithms",
            "Database Management Systems",
            "Operating Systems",
            "Computer Networks",
            "Theory of Computation",
            "Compiler Design"
    };

    static final String[] DIFFICULTIES = {
            "All Difficulties", "Easy", "Medium", "Hard"
    };

    EditText name;
    Spinner subject, difficulty;
    TextView best, history;
    Switch dark;

    QuizDbHelper db;

    int bg, fg, card, muted;
    final int purple = 0xff7557e8;
    final int purpleLight = 0xffa18af5;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        db = new QuizDbHelper(this);
        db.seedIfEmpty(this);

        boolean isDark = getSharedPreferences(
                "settings", MODE_PRIVATE
        ).getBoolean("dark", false);

        setColors(isDark);
        build();
    }

    void setColors(boolean isDark) {

        bg = isDark ? 0xff11111f : 0xfff4f3fc;
        fg = isDark ? 0xfff6f4ff : 0xff24213d;
        card = isDark ? 0xff22223a : Color.WHITE;
        muted = isDark ? 0xffb6b2d0 : 0xff77738e;

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        getWindow().getDecorView().setSystemUiVisibility(
                isDark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        );
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    TextView text(String value, int size, int color, boolean bold) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) t.setTypeface(null, Typeface.BOLD);

        return t;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    void build() {

        ScrollView scroll = new ScrollView(this);

        LinearLayout root = column();
        root.setPadding(dp(22), dp(22), dp(22), dp(30));
        root.setBackgroundColor(bg);

        scroll.addView(root);
        setContentView(scroll);

        // Top branding
        LinearLayout top = row();

        TextView logo = text("✦  SMARTQUIZ", 18, purple, true);
        logo.setLetterSpacing(0.08f);

        top.addView(logo);

        View topSpace = new View(this);
        top.addView(topSpace,
                new LinearLayout.LayoutParams(0, 1, 1));

        TextView tag = text("LEARN • PRACTICE • IMPROVE", 9, muted, true);
        top.addView(tag);

        root.addView(top);

        // Welcome section
        TextView welcome = text(
                "Ready to challenge\nyourself today?",
                29, fg, true
        );

        LinearLayout.LayoutParams welcomeParams =
                new LinearLayout.LayoutParams(-1, -2);
        welcomeParams.topMargin = dp(30);
        root.addView(welcome, welcomeParams);

        TextView subtitle = text(
                "Choose your subject and test your knowledge.",
                14, muted, false
        );

        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(9);
        root.addView(subtitle, subtitleParams);

        // Welcome banner
        LinearLayout banner = column();
        banner.setPadding(dp(20), dp(20), dp(20), dp(20));
        banner.setBackground(shape(0xff5140b8, 24));

        LinearLayout.LayoutParams bannerParams =
                new LinearLayout.LayoutParams(-1, -2);
        bannerParams.topMargin = dp(24);
        root.addView(banner, bannerParams);

        banner.addView(text(
                "YOUR NEXT LEVEL STARTS HERE",
                11, 0xffded7ff, true
        ));

        banner.addView(text(
                "Think smarter.\nScore higher.",
                25, Color.WHITE, true
        ));

        TextView bannerSub = text(
                "Practice with 180 questions across 6 subjects.",
                13, 0xffe2ddff, false
        );

        LinearLayout.LayoutParams bs =
                new LinearLayout.LayoutParams(-1, -2);
        bs.topMargin = dp(10);
        banner.addView(bannerSub, bs);

        // Student name
        addSectionTitle(root, "01", "Your details");

        LinearLayout nameCard = column();
        nameCard.setPadding(dp(16), dp(13), dp(16), dp(13));
        nameCard.setBackground(shape(card, 18));

        root.addView(nameCard);

        nameCard.addView(text(
                "STUDENT NAME", 10, muted, true
        ));

        name = new EditText(this);
        name.setSingleLine(true);
        name.setTextSize(16);
        name.setTextColor(fg);
        name.setHintTextColor(muted);
        name.setHint("Enter your name");
        name.setPadding(0, dp(8), 0, 0);
        name.setBackgroundColor(Color.TRANSPARENT);

        nameCard.addView(name);

        // Subject selection
        addSectionTitle(root, "02", "Choose your subject");

        subject = new Spinner(this);
        setupSpinner(subject, SUBJECTS);

        LinearLayout subjectCard = column();
        subjectCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        subjectCard.setBackground(shape(card, 17));
        subjectCard.addView(subject);

        root.addView(subjectCard);

        // Difficulty
        addSectionTitle(root, "03", "Select difficulty");

        difficulty = new Spinner(this);
        setupSpinner(difficulty, DIFFICULTIES);

        LinearLayout difficultyCard = column();
        difficultyCard.setPadding(dp(12), dp(4), dp(12), dp(4));
        difficultyCard.setBackground(shape(card, 17));
        difficultyCard.addView(difficulty);

        root.addView(difficultyCard);

        // Start quiz
        Button start = makeButton("START QUIZ   →", purple);

        LinearLayout.LayoutParams startParams =
                new LinearLayout.LayoutParams(-1, dp(56));
        startParams.topMargin = dp(24);
        root.addView(start, startParams);

        start.setOnClickListener(v -> startQuiz());

        // Statistics
        addSectionTitle(root, "04", "Your progress");

        LinearLayout stats = row();

        LinearLayout bestCard = column();
        bestCard.setPadding(dp(16), dp(16), dp(10), dp(16));
        bestCard.setBackground(shape(card, 18));

        stats.addView(bestCard,
                new LinearLayout.LayoutParams(0, -2, 1));

        bestCard.addView(text("🏆  BEST SCORE", 10, muted, true));

        best = text(
                String.valueOf(db.bestScore()),
                27, purple, true
        );

        LinearLayout.LayoutParams bestParams =
                new LinearLayout.LayoutParams(-1, -2);
        bestParams.topMargin = dp(7);
        bestCard.addView(best, bestParams);

        LinearLayout totalCard = column();
        totalCard.setPadding(dp(16), dp(16), dp(10), dp(16));
        totalCard.setBackground(shape(card, 18));

        LinearLayout.LayoutParams totalParams =
                new LinearLayout.LayoutParams(0, -2, 1);
        totalParams.leftMargin = dp(10);
        stats.addView(totalCard, totalParams);

        totalCard.addView(text("🧠  QUESTION BANK", 10, muted, true));

        TextView total = text("180", 27, purpleLight, true);

        LinearLayout.LayoutParams totalTextParams =
                new LinearLayout.LayoutParams(-1, -2);
        totalTextParams.topMargin = dp(7);
        totalCard.addView(total, totalTextParams);

        root.addView(stats);

        // Recent history
        TextView historyTitle = text(
                "Recent activity", 18, fg, true
        );

        LinearLayout.LayoutParams ht =
                new LinearLayout.LayoutParams(-1, -2);
        ht.topMargin = dp(24);
        root.addView(historyTitle, ht);

        history = text(db.scoreHistory(), 13, muted, false);
        history.setPadding(dp(15), dp(15), dp(15), dp(15));
        history.setBackground(shape(card, 18));

        LinearLayout.LayoutParams hp =
                new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(12);
        root.addView(history, hp);

        // Import questions
        Button importBtn = makeButton(
                "＋  IMPORT QUESTIONS (JSON)", card
        );
        importBtn.setTextColor(fg);

        LinearLayout.LayoutParams importParams =
                new LinearLayout.LayoutParams(-1, dp(50));
        importParams.topMargin = dp(18);
        root.addView(importBtn, importParams);

        importBtn.setOnClickListener(v -> importQuestions());

        // Dark mode
        LinearLayout themeCard = row();
        themeCard.setPadding(dp(15), dp(8), dp(15), dp(8));
        themeCard.setBackground(shape(card, 17));

        LinearLayout.LayoutParams themeParams =
                new LinearLayout.LayoutParams(-1, -2);
        themeParams.topMargin = dp(14);
        root.addView(themeCard, themeParams);

        TextView themeLabel = text(
                "Appearance  ·  Dark mode",
                14, fg, true
        );

        themeCard.addView(themeLabel);

        View spacer = new View(this);
        themeCard.addView(spacer,
                new LinearLayout.LayoutParams(0, 1, 1));

        dark = new Switch(this);
        dark.setChecked(bg == 0xff11111f);

        themeCard.addView(dark);

        dark.setOnCheckedChangeListener((button, checked) -> {

            getSharedPreferences("settings", MODE_PRIVATE)
                    .edit()
                    .putBoolean("dark", checked)
                    .apply();

            setColors(checked);
            build();
        });

        // Footer
        TextView footer = text(
                "Made for curious minds  ✦",
                12, muted, false
        );
        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams fp =
                new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = dp(25);
        root.addView(footer, fp);
    }

    void addSectionTitle(LinearLayout root,
                         String number, String title) {

        LinearLayout heading = row();

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(24);
        p.bottomMargin = dp(10);

        root.addView(heading, p);

        TextView n = text(number, 12, purple, true);
        heading.addView(n);

        TextView t = text("   " + title, 17, fg, true);
        heading.addView(t);
    }

    void setupSpinner(Spinner spinner, String[] items) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_item,
                        items
                ) {

                    @Override
                    public View getView(int position,
                                        View convertView,
                                        ViewGroup parent) {

                        TextView t = new TextView(MainActivity.this);
                        t.setText(getItem(position));
                        t.setTextSize(15);
                        t.setTextColor(fg);
                        t.setPadding(dp(8), dp(13), dp(8), dp(13));
                        return t;
                    }

                    @Override
                    public View getDropDownView(int position,
                                                View convertView,
                                                ViewGroup parent) {

                        TextView t = new TextView(MainActivity.this);
                        t.setText(getItem(position));
                        t.setTextSize(15);
                        t.setTextColor(fg);
                        t.setPadding(dp(15), dp(14), dp(15), dp(14));
                        t.setBackgroundColor(card);
                        return t;
                    }
                };

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    Button makeButton(String label, int color) {

        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackground(shape(color, 17));
        b.setPadding(dp(12), dp(8), dp(12), dp(8));

        return b;
    }

    void startQuiz() {

        String n = name.getText().toString().trim();

        if (n.isEmpty()) {
            name.setError("Please enter your name");
            Toast.makeText(
                    this,
                    "Please enter your name before starting",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent i = new Intent(this, QuizActivity.class);

        i.putExtra("name", n);
        i.putExtra("subject", subject.getSelectedItem().toString());
        i.putExtra("difficulty", difficulty.getSelectedItem().toString());

        startActivity(i);
    }

    void importQuestions() {

        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("application/json");
        i.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(i, 88);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && best != null && history != null) {
            best.setText(String.valueOf(db.bestScore()));
            history.setText(db.scoreHistory());
        }
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 88
                && resultCode == RESULT_OK
                && data != null) {

            try {

                Uri uri = data.getData();

                InputStream is =
                        getContentResolver().openInputStream(uri);

                ByteArrayOutputStream out =
                        new ByteArrayOutputStream();

                byte[] buf = new byte[4096];
                int n;

                while ((n = is.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }

                is.close();

                JSONArray array = new JSONArray(
                        new String(
                                out.toByteArray(),
                                StandardCharsets.UTF_8
                        )
                );

                db.importQuestions(array);

                Toast.makeText(
                        this,
                        "Questions imported successfully",
                        Toast.LENGTH_LONG
                ).show();

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Import failed. Check JSON format.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}
