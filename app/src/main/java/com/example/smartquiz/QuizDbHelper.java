
package com.example.smartquiz;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class QuizDbHelper extends SQLiteOpenHelper {

    private static final String DB = "smartquiz.db";
    private static final int VERSION = 3;

    public QuizDbHelper(Context c) {
        super(c, DB, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE questions(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "subject TEXT, difficulty TEXT, question TEXT UNIQUE, " +
                        "o1 TEXT, o2 TEXT, o3 TEXT, o4 TEXT, answer INTEGER)"
        );

        db.execSQL(
                "CREATE TABLE scores(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, score INTEGER, total INTEGER, " +
                        "percent REAL, date TEXT)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {

        if (oldV < 2) {
            db.execSQL(
                    "DELETE FROM questions WHERE LOWER(TRIM(subject)) NOT IN (" +
                            "'data structures and algorithms'," +
                            "'data structures','dsa'," +
                            "'database management systems'," +
                            "'database management system','dbms'," +
                            "'operating systems','operating system','os'," +
                            "'computer networks','computer network','cn'," +
                            "'theory of computation','toc'," +
                            "'compiler design','compiler design and construction')"
            );
        }

        if (oldV < 3) {
            db.execSQL("ALTER TABLE questions ADD COLUMN o4 TEXT");

            // Remove old 3-option questions so the new 4-option bank loads.
            // The scores table is not deleted.
            db.execSQL("DELETE FROM questions");
        }
    }

    private boolean isAllowedSubject(String subject) {

        if (subject == null) return false;

        String s = subject.trim().toLowerCase(Locale.ROOT);

        return s.equals("data structures and algorithms")
                || s.equals("data structures")
                || s.equals("dsa")
                || s.equals("database management systems")
                || s.equals("database management system")
                || s.equals("dbms")
                || s.equals("operating systems")
                || s.equals("operating system")
                || s.equals("os")
                || s.equals("computer networks")
                || s.equals("computer network")
                || s.equals("cn")
                || s.equals("theory of computation")
                || s.equals("toc")
                || s.equals("compiler design")
                || s.equals("compiler design and construction");
    }

    private String[] getSubjectAliases(String subject) {

        if (subject == null) return new String[]{};

        String s = subject.trim().toLowerCase(Locale.ROOT);

        if (s.equals("data structures and algorithms")
                || s.equals("data structures") || s.equals("dsa")) {
            return new String[]{
                    "Data Structures and Algorithms",
                    "Data Structures", "DSA"
            };
        }

        if (s.equals("database management systems")
                || s.equals("database management system")
                || s.equals("dbms")) {
            return new String[]{
                    "Database Management Systems",
                    "Database Management System", "DBMS"
            };
        }

        if (s.equals("operating systems")
                || s.equals("operating system") || s.equals("os")) {
            return new String[]{
                    "Operating Systems", "Operating System", "OS"
            };
        }

        if (s.equals("computer networks")
                || s.equals("computer network") || s.equals("cn")) {
            return new String[]{
                    "Computer Networks", "Computer Network", "CN"
            };
        }

        if (s.equals("theory of computation") || s.equals("toc")) {
            return new String[]{"Theory of Computation", "TOC"};
        }

        if (s.equals("compiler design")
                || s.equals("compiler design and construction")) {
            return new String[]{
                    "Compiler Design", "Compiler Design and Construction"
            };
        }

        return new String[]{};
    }

    private void insertQuestion(SQLiteDatabase db, JSONObject o,
                                boolean replace) throws Exception {

        String subject = o.optString("subject", "").trim();

        if (!isAllowedSubject(subject)) return;

        String question = o.optString("question", "").trim();

        if (question.isEmpty()) return;

        JSONArray options = o.optJSONArray("options");

        if (options == null || options.length() != 4) return;

        int answer = o.optInt("answer", -1);

        if (answer < 1 || answer > 4) return;

        ContentValues v = new ContentValues();

        v.put("subject", subject);
        v.put("difficulty", o.optString("difficulty", "Easy"));
        v.put("question", question);
        v.put("o1", options.optString(0));
        v.put("o2", options.optString(1));
        v.put("o3", options.optString(2));
        v.put("o4", options.optString(3));
        v.put("answer", answer);

        db.insertWithOnConflict(
                "questions",
                null,
                v,
                replace
                        ? SQLiteDatabase.CONFLICT_REPLACE
                        : SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    public void seedIfEmpty(Context c) {

        SQLiteDatabase db = getWritableDatabase();

        Cursor cur = db.rawQuery("SELECT COUNT(*) FROM questions", null);

        cur.moveToFirst();
        int count = cur.getInt(0);
        cur.close();

        if (count > 0) return;

        try (InputStream is = c.getAssets().open("questions.json")) {

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            byte[] data = new byte[4096];
            int n;

            while ((n = is.read(data)) != -1) {
                buffer.write(data, 0, n);
            }

            JSONArray arr = new JSONArray(
                    buffer.toString(StandardCharsets.UTF_8.name())
            );

            db.beginTransaction();

            try {
                for (int i = 0; i < arr.length(); i++) {
                    insertQuestion(db, arr.getJSONObject(i), false);
                }

                db.setTransactionSuccessful();

            } finally {
                db.endTransaction();
            }

        } catch (Exception e) {
            android.util.Log.e(
                    "SmartQuiz",
                    "Question bank load failed",
                    e
            );
        }
    }

    public void importQuestions(JSONArray arr) {

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {
            for (int i = 0; i < arr.length(); i++) {
                insertQuestion(db, arr.getJSONObject(i), true);
            }

            db.setTransactionSuccessful();

        } catch (Exception e) {
            throw new RuntimeException(e);

        } finally {
            db.endTransaction();
        }
    }

    public ArrayList<Question> getQuestions(
            String subject, String difficulty) {

        ArrayList<Question> list = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        StringBuilder where = new StringBuilder("1=1");
        ArrayList<String> args = new ArrayList<>();

        String[] allowed = {
                "data structures and algorithms",
                "data structures", "dsa",
                "database management systems",
                "database management system", "dbms",
                "operating systems", "operating system", "os",
                "computer networks", "computer network", "cn",
                "theory of computation", "toc",
                "compiler design", "compiler design and construction"
        };

        where.append(" AND LOWER(TRIM(subject)) IN (");

        for (int i = 0; i < allowed.length; i++) {
            if (i > 0) where.append(",");
            where.append("?");
        }

        where.append(")");
        Collections.addAll(args, allowed);

        if (subject != null && !subject.equals("All Subjects")) {

            String[] aliases = getSubjectAliases(subject);

            if (aliases.length == 0) return list;

            where.append(" AND LOWER(TRIM(subject)) IN (");

            for (int i = 0; i < aliases.length; i++) {
                if (i > 0) where.append(",");
                where.append("?");
                args.add(aliases[i].toLowerCase(Locale.ROOT));
            }

            where.append(")");
        }

        if (difficulty != null
                && !difficulty.equals("All Difficulties")) {

            where.append(" AND LOWER(TRIM(difficulty))=?");
            args.add(difficulty.trim().toLowerCase(Locale.ROOT));
        }

        Cursor c = db.query(
                "questions",
                null,
                where.toString(),
                args.toArray(new String[0]),
                null,
                null,
                null
        );

        try {
            while (c.moveToNext()) {

                list.add(new Question(
                        c.getString(c.getColumnIndexOrThrow("subject")),
                        c.getString(c.getColumnIndexOrThrow("difficulty")),
                        c.getString(c.getColumnIndexOrThrow("question")),

                        new String[]{
                                c.getString(c.getColumnIndexOrThrow("o1")),
                                c.getString(c.getColumnIndexOrThrow("o2")),
                                c.getString(c.getColumnIndexOrThrow("o3")),
                                c.getString(c.getColumnIndexOrThrow("o4"))
                        },

                        c.getInt(c.getColumnIndexOrThrow("answer"))
                ));
            }

        } finally {
            c.close();
        }

        return list;
    }

    public void saveScore(String name, int score, int total) {

        ContentValues v = new ContentValues();

        v.put("name", name);
        v.put("score", score);
        v.put("total", total);
        v.put("percent", total == 0 ? 0 : score * 100.0 / total);

        v.put(
                "date",
                new java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        Locale.getDefault()
                ).format(new Date())
        );

        getWritableDatabase().insert("scores", null, v);
    }

    public int bestScore() {

        Cursor c = getReadableDatabase().rawQuery(
                "SELECT MAX(score) FROM scores", null
        );

        c.moveToFirst();

        int n = c.isNull(0) ? 0 : c.getInt(0);

        c.close();

        return n;
    }

    public String scoreHistory() {

        StringBuilder s = new StringBuilder();

        Cursor c = getReadableDatabase().rawQuery(
                "SELECT name,score,total,date " +
                        "FROM scores ORDER BY id DESC LIMIT 10",
                null
        );

        while (c.moveToNext()) {
            s.append(c.getString(0))
                    .append(" — ")
                    .append(c.getInt(1))
                    .append("/")
                    .append(c.getInt(2))
                    .append("  ·  ")
                    .append(c.getString(3))
                    .append("\n");
        }

        c.close();

        return s.length() == 0
                ? "No quiz attempts yet."
                : s.toString();
    }
}
