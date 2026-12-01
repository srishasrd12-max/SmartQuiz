
package com.example.smartquiz;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;

public class ReviewActivity extends Activity {

    int bg, fg, card, muted;
    int green = 0xff22a879;
    int red = 0xffe05c70;
    int purple = 0xff7557e8;

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    TextView txt(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, 6, 0, 6);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        String raw = getIntent().getStringExtra("review");

        boolean dark = getSharedPreferences(
                "settings", MODE_PRIVATE
        ).getBoolean("dark", false);

        bg = dark ? 0xff11111f : 0xfff4f3fc;
        fg = dark ? 0xfff6f4ff : 0xff24213d;
        card = dark ? 0xff22223a : Color.WHITE;
        muted = dark ? 0xffb6b2d0 : 0xff77738e;

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        getWindow().getDecorView().setSystemUiVisibility(
                dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        );

        ScrollView scroll = new ScrollView(this);

        LinearLayout root = column();
        root.setPadding(22, 26, 22, 28);
        root.setBackgroundColor(bg);

        scroll.addView(root);
        setContentView(scroll);

        root.addView(txt("SMARTQUIZ", 14, purple, true));

        TextView title = txt(
                "Answer Review", 28, fg, true
        );

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(-1, -2);

        titleParams.topMargin = 18;
        root.addView(title, titleParams);

        root.addView(txt(
                "Check your answers and learn from mistakes.",
                14, muted, false
        ));

        // Legend
        LinearLayout legend = new LinearLayout(this);
        legend.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams legendParams =
                new LinearLayout.LayoutParams(-1, -2);

        legendParams.topMargin = 18;
        root.addView(legend, legendParams);

        addLegend(legend, green, "Correct");
        addLegend(legend, red, "Your incorrect choice");

        // Questions
        try {
            JSONArray arr = new JSONArray(raw);

            for (int i = 0; i < arr.length(); i++) {

                Question q = Question.fromJson(
                        arr.getJSONObject(i)
                );

                LinearLayout questionCard = column();
                questionCard.setPadding(18, 18, 18, 18);
                questionCard.setBackground(shape(card, 22));

                LinearLayout.LayoutParams cp =
                        new LinearLayout.LayoutParams(-1, -2);

                cp.topMargin = 16;
                root.addView(questionCard, cp);

                TextView number = txt(
                        "QUESTION " + (i + 1),
                        11, purple, true
                );

                questionCard.addView(number);

                TextView question = txt(
                        q.question, 18, fg, true
                );

                LinearLayout.LayoutParams qp =
                        new LinearLayout.LayoutParams(-1, -2);

                qp.topMargin = 7;
                questionCard.addView(question, qp);

                // Display all four options
                for (int j = 0; j < q.options.length; j++) {

                    int optionNumber = j + 1;

                    int optionColor = muted;
                    int backgroundColor = bg;

                    String suffix = "";

                    if (optionNumber == q.answer) {
                        optionColor = green;
                        backgroundColor = dark
                                ? 0xff193b35 : 0xffe5f7ef;
                        suffix = "  ✓ CORRECT";
                    }

                    if (optionNumber == q.selected
                            && q.selected != q.answer) {
                        optionColor = red;
                        backgroundColor = dark
                                ? 0xff48232e : 0xffffebee;
                        suffix = "  ✕ YOUR ANSWER";
                    }

                    LinearLayout option = new LinearLayout(this);
                    option.setOrientation(LinearLayout.VERTICAL);
                    option.setPadding(12, 10, 12, 10);
                    option.setBackground(
                            shape(backgroundColor, 13)
                    );

                    LinearLayout.LayoutParams op =
                            new LinearLayout.LayoutParams(-1, -2);

                    op.topMargin = 9;
                    questionCard.addView(option, op);

                    TextView optionText = txt(
                            (char) ('A' + j) + ".  " +
                                    q.options[j] + suffix,
                            14, optionColor, true
                    );

                    option.addView(optionText);
                }

                String selected = q.selected == 0
                        ? "Not answered"
                        : q.options[q.selected - 1];

                LinearLayout.LayoutParams summaryParams =
                        new LinearLayout.LayoutParams(-1, -2);

                summaryParams.topMargin = 12;

                TextView answerSummary = txt(
                        "Your answer: " + selected,
                        14,
                        q.selected == q.answer ? green : red,
                        true
                );

                questionCard.addView(
                        answerSummary, summaryParams
                );

                questionCard.addView(txt(
                        "Correct answer: " +
                                q.options[q.answer - 1],
                        14, green, true
                ));
            }

        } catch (Exception e) {

            root.addView(txt(
                    "Unable to load review.",
                    16, red, true
            ));
        }

        Button home = new Button(this);
        home.setText("BACK TO HOME");
        home.setTextColor(Color.WHITE);
        home.setAllCaps(false);
        home.setTextSize(15);
        home.setTypeface(null, Typeface.BOLD);
        home.setBackground(shape(purple, 18));

        LinearLayout.LayoutParams homeParams =
                new LinearLayout.LayoutParams(-1, -2);

        homeParams.topMargin = 24;
        root.addView(home, homeParams);

        home.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    void addLegend(LinearLayout parent, int color, String label) {

        TextView t = txt("● " + label, 11, color, true);

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(0, -2, 1);

        parent.addView(t, p);
    }
}
