
package com.example.smartquiz;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public class ResultActivity extends Activity {

 int bg, fg, card, purple, muted;
 String raw, name;
 int score, total;

 @Override
 public void onCreate(Bundle b) {
  super.onCreate(b);

  raw = getIntent().getStringExtra("review");
  score = getIntent().getIntExtra("score", 0);
  total = getIntent().getIntExtra("total", 0);
  name = getIntent().getStringExtra("name");

  boolean dark = getSharedPreferences(
          "settings", MODE_PRIVATE
  ).getBoolean("dark", false);

  bg = dark ? 0xff11111f : 0xfff4f3fc;
  fg = dark ? 0xfff6f4ff : 0xff24213d;
  card = dark ? 0xff22223a : Color.WHITE;
  purple = 0xff7557e8;
  muted = dark ? 0xffb6b2d0 : 0xff77738e;

  getWindow().setStatusBarColor(bg);
  getWindow().setNavigationBarColor(bg);

  getWindow().getDecorView().setSystemUiVisibility(
          dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
  );

  build();
 }

 GradientDrawable shape(int color, int radius) {
  GradientDrawable d = new GradientDrawable();
  d.setColor(color);
  d.setCornerRadius(radius);
  return d;
 }

 TextView text(String value, int size, int color, boolean bold) {
  TextView t = new TextView(this);
  t.setText(value);
  t.setTextSize(size);
  t.setTextColor(color);
  if (bold) t.setTypeface(null, Typeface.BOLD);
  return t;
 }

 LinearLayout vertical() {
  LinearLayout l = new LinearLayout(this);
  l.setOrientation(LinearLayout.VERTICAL);
  return l;
 }

 void build() {

  ScrollView scroll = new ScrollView(this);

  LinearLayout root = vertical();
  root.setPadding(24, 30, 24, 28);
  root.setBackgroundColor(bg);

  scroll.addView(root);
  setContentView(scroll);

  TextView brand = text("SMARTQUIZ", 14, purple, true);
  brand.setLetterSpacing(0.15f);
  root.addView(brand);

  TextView title = text(
          "Quiz Completed!",
          29, fg, true
  );

  LinearLayout.LayoutParams titleParams =
          new LinearLayout.LayoutParams(-1, -2);
  titleParams.topMargin = 18;
  root.addView(title, titleParams);

  TextView greeting = text(
          "Well done, " + (name == null ? "Student" : name) + "!",
          16, muted, false
  );

  LinearLayout.LayoutParams greetingParams =
          new LinearLayout.LayoutParams(-1, -2);
  greetingParams.topMargin = 8;
  root.addView(greeting, greetingParams);

  int percentage = total == 0
          ? 0 : Math.round(score * 100f / total);

  // Score card
  LinearLayout scoreCard = vertical();
  scoreCard.setGravity(Gravity.CENTER);
  scoreCard.setPadding(20, 28, 20, 28);
  scoreCard.setBackground(shape(card, 28));

  LinearLayout.LayoutParams cardParams =
          new LinearLayout.LayoutParams(-1, -2);
  cardParams.topMargin = 28;
  root.addView(scoreCard, cardParams);

  TextView scoreLabel = text(
          "YOUR FINAL SCORE", 13, muted, true
  );
  scoreCard.addView(scoreLabel);

  TextView percentageText = text(
          percentage + "%", 54, purple, true
  );

  LinearLayout.LayoutParams percentParams =
          new LinearLayout.LayoutParams(-2, -2);
  percentParams.topMargin = 12;
  scoreCard.addView(percentageText, percentParams);

  TextView fraction = text(
          score + " out of " + total + " correct",
          17, fg, true
  );

  LinearLayout.LayoutParams fractionParams =
          new LinearLayout.LayoutParams(-2, -2);
  fractionParams.topMargin = 6;
  scoreCard.addView(fraction, fractionParams);

  // Result statistics
  LinearLayout stats = new LinearLayout(this);
  stats.setOrientation(LinearLayout.HORIZONTAL);

  LinearLayout.LayoutParams statsParams =
          new LinearLayout.LayoutParams(-1, -2);
  statsParams.topMargin = 18;
  root.addView(stats, statsParams);

  addStat(stats, "CORRECT", String.valueOf(score), 0xff25ae83);
  addStat(stats, "INCORRECT", String.valueOf(total - score), 0xffe16b78);
  addStat(stats, "ACCURACY", percentage + "%", purple);

  // Time card
  LinearLayout timeCard = vertical();
  timeCard.setPadding(20, 18, 20, 18);
  timeCard.setBackground(shape(card, 20));

  LinearLayout.LayoutParams timeParams =
          new LinearLayout.LayoutParams(-1, -2);
  timeParams.topMargin = 18;
  root.addView(timeCard, timeParams);

  timeCard.addView(
          text("TIME TAKEN", 12, muted, true)
  );

  long elapsed = getIntent().getLongExtra("elapsed", 0);

  timeCard.addView(
          text(elapsed + " seconds", 20, fg, true)
  );

  // Review button
  Button review = makeButton("REVIEW ANSWERS", purple);

  LinearLayout.LayoutParams reviewParams =
          new LinearLayout.LayoutParams(-1, -2);
  reviewParams.topMargin = 28;
  root.addView(review, reviewParams);

  review.setOnClickListener(v -> {
   Intent i = new Intent(this, ReviewActivity.class);
   i.putExtra("review", raw);
   startActivity(i);
  });

  // Home button
  Button home = makeButton("BACK TO HOME", card);

  LinearLayout.LayoutParams homeParams =
          new LinearLayout.LayoutParams(-1, -2);
  homeParams.topMargin = 12;
  root.addView(home, homeParams);

  home.setTextColor(fg);

  home.setOnClickListener(v -> {
   Intent i = new Intent(this, MainActivity.class);
   i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
   startActivity(i);
   finish();
  });
 }

 void addStat(LinearLayout parent, String label,
              String value, int color) {

  LinearLayout item = vertical();
  item.setGravity(Gravity.CENTER);
  item.setPadding(5, 18, 5, 18);
  item.setBackground(shape(card, 18));

  LinearLayout.LayoutParams params =
          new LinearLayout.LayoutParams(0, -2, 1);

  params.setMargins(4, 0, 4, 0);
  parent.addView(item, params);

  item.addView(text(value, 22, color, true));
  item.addView(text(label, 10, muted, true));
 }

 Button makeButton(String label, int color) {

  Button b = new Button(this);
  b.setText(label);
  b.setTextSize(14);
  b.setTypeface(null, Typeface.BOLD);
  b.setTextColor(Color.WHITE);
  b.setAllCaps(false);
  b.setBackground(shape(color, 18));
  b.setPadding(16, 12, 16, 12);

  return b;
 }
}
