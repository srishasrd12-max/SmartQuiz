
package com.example.smartquiz;

import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;

import java.util.*;
import org.json.*;

public class QuizActivity extends Activity {

    ArrayList<Question> questions = new ArrayList<>();

    String student;
    int index = 0, seconds = 30;

    CountDownTimer timer;

    TextView counter, clock, questionText;
    RadioGroup choices;
    RadioButton[] radios = new RadioButton[4];

    ProgressBar progress;
    Button prev, next;

    int bg = 0xfff5f5fb, fg = 0xff202038;
    long started;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        student = getIntent().getStringExtra("name");

        String sub = getIntent().getStringExtra("subject");
        String dif = getIntent().getStringExtra("difficulty");

        QuizDbHelper db = new QuizDbHelper(this);
        db.seedIfEmpty(this);

        ArrayList<Question> all = db.getQuestions(sub, dif);

        if (b != null && b.containsKey("questionSet")) {
            try {
                JSONArray saved = new JSONArray(
                        b.getString("questionSet")
                );

                for (int k = 0; k < saved.length(); k++) {
                    questions.add(
                            Question.fromJson(saved.getJSONObject(k))
                    );
                }

            } catch (Exception ignored) {
            }
        }

        if (questions.isEmpty()) {

            Collections.shuffle(all);

            if (all.size() > 30) {
                all = new ArrayList<>(all.subList(0, 30));
            }

            questions = all;
        }

        if (questions.isEmpty()) {
            Toast.makeText(
                    this,
                    "No questions available for this selection",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        if (b == null) {
            shuffleOptions();
        }

        if (b != null) {

            index = b.getInt("index", 0);
            seconds = b.getInt("seconds", 30);

            started = b.getLong(
                    "started",
                    System.currentTimeMillis()
            );

            try {
                JSONArray a = new JSONArray(b.getString("answers"));

                for (int i = 0;
                     i < Math.min(a.length(), questions.size());
                     i++) {

                    questions.get(i).selected = a.optInt(i, 0);
                }

            } catch (Exception ignored) {
            }

        } else {
            started = System.currentTimeMillis();
        }

        bg = getSharedPreferences("settings", MODE_PRIVATE)
                .getBoolean("dark", false)
                ? 0xff171725 : 0xfff5f5fb;

        fg = bg == 0xff171725
                ? 0xfff4f4ff : 0xff202038;

        build();
        showQuestion();
    }

    void shuffleOptions() {

        for (Question q : questions) {

            if (q.options == null || q.options.length != 4
                    || q.answer < 1 || q.answer > 4) {
                continue;
            }

            String correctAnswer = q.options[q.answer - 1];

            ArrayList<String> shuffled =
                    new ArrayList<>(Arrays.asList(q.options));

            Collections.shuffle(shuffled);

            q.options = shuffled.toArray(new String[0]);
            q.answer = shuffled.indexOf(correctAnswer) + 1;
        }
    }

    TextView txt(String s, int size, boolean bold) {

        TextView t = new TextView(this);

        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(fg);

        if (bold) {
            t.setTypeface(null, 1);
        }

        return t;
    }

    void build() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);

        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 18);
        root.setBackgroundColor(bg);

        scroll.addView(root);
        setContentView(scroll);

        counter = txt("", 16, true);
        root.addView(counter);

        progress = new ProgressBar(
                this,
                null,
                android.R.attr.progressBarStyleHorizontal
        );

        progress.setMax(questions.size());
        root.addView(progress);

        clock = txt("", 18, true);
        root.addView(clock);

        questionText = txt("", 21, true);
        questionText.setMinHeight(dp(90));
        questionText.setPadding(0, 20, 0, 20);

        root.addView(questionText);

        choices = new RadioGroup(this);
        choices.setOrientation(RadioGroup.VERTICAL);

        for (int i = 0; i < 4; i++) {

            radios[i] = new RadioButton(this);

            radios[i].setTextColor(fg);
            radios[i].setTextSize(17);
            radios[i].setPadding(8, 14, 8, 14);
            radios[i].setId(100 + i);

            choices.addView(radios[i]);
        }

        root.addView(choices);

        // Navigation buttons appear immediately below all four options.
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);

        prev = new Button(this);
        prev.setText("PREVIOUS");

        next = new Button(this);
        next.setText("NEXT");

        nav.addView(
                prev,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        nav.addView(
                next,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        root.addView(nav);

        prev.setOnClickListener(v -> {

            saveAnswer();

            if (index > 0) {
                index--;
                seconds = 30;
                showQuestion();
            }
        });

        next.setOnClickListener(v -> {

            saveAnswer();

            if (index == questions.size() - 1) {
                finishQuiz();
            } else {
                index++;
                seconds = 30;
                showQuestion();
            }
        });
    }

    int dp(int x) {
        return (int) (
                x * getResources().getDisplayMetrics().density + 0.5f
        );
    }

    void showQuestion() {

        if (timer != null) {
            timer.cancel();
        }

        Question q = questions.get(index);

        counter.setText(
                "Question " + (index + 1) + " of " + questions.size()
        );

        progress.setProgress(index + 1);

        questionText.setText(q.question);

        choices.clearCheck();

        for (int i = 0; i < 4; i++) {

            radios[i].setText(
                    (char) ('A' + i) + ".  " + q.options[i]
            );

            radios[i].setChecked(q.selected == i + 1);
        }

        prev.setEnabled(index > 0);

        next.setText(
                index == questions.size() - 1
                        ? "Finish" : "NEXT"
        );

        timer = new CountDownTimer(seconds * 1000L, 1000) {

            public void onTick(long ms) {

                seconds = (int) Math.ceil(ms / 1000.0);

                clock.setText(
                        "Time remaining: " + seconds + "s"
                );
            }

            public void onFinish() {

                seconds = 0;

                clock.setText("Time's up!");

                saveAnswer();

                if (index < questions.size() - 1) {

                    index++;
                    seconds = 30;

                    showQuestion();

                } else {
                    finishQuiz();
                }
            }

        }.start();
    }

    void saveAnswer() {

        int id = choices.getCheckedRadioButtonId();

        questions.get(index).selected =
                id < 0 ? 0 : id - 99;
    }

    void finishQuiz() {

        if (timer != null) {
            timer.cancel();
        }

        saveAnswer();

        int score = 0;

        for (Question q : questions) {
            if (q.selected == q.answer) {
                score++;
            }
        }

        new QuizDbHelper(this).saveScore(
                student,
                score,
                questions.size()
        );

        try {

            JSONArray a = new JSONArray();

            for (Question q : questions) {
                a.put(q.toJson());
            }

            Intent i = new Intent(
                    this,
                    ResultActivity.class
            );

            i.putExtra("review", a.toString());
            i.putExtra("name", student);
            i.putExtra("score", score);
            i.putExtra("total", questions.size());
            i.putExtra("result", true);

            i.putExtra(
                    "elapsed",
                    (System.currentTimeMillis() - started) / 1000
            );

            startActivity(i);
            finish();

        } catch (Exception e) {
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {

        super.onSaveInstanceState(out);

        saveAnswer();

        out.putInt("index", index);
        out.putInt("seconds", seconds);
        out.putLong("started", started);

        try {

            JSONArray a = new JSONArray();
            JSONArray full = new JSONArray();

            for (Question q : questions) {
                a.put(q.selected);
                full.put(q.toJson());
            }

            out.putString("answers", a.toString());
            out.putString("questionSet", full.toString());

        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onDestroy() {

        if (timer != null) {
            timer.cancel();
        }

        super.onDestroy();
    }
}
