
package com.example.smartquiz;

import org.json.JSONArray;
import org.json.JSONObject;

public class Question {

    public String subject, difficulty, question;

    // Four answer options: A, B, C and D
    public String[] options = new String[4];

    // Correct answer position: 1 to 4
    public int answer;

    // Selected answer: 0 means unanswered
    public int selected = 0;

    public Question(String subject, String difficulty,
                    String question, String[] options, int answer) {

        this.subject = subject;
        this.difficulty = difficulty;
        this.question = question;
        this.options = options;
        this.answer = answer;
    }

    public JSONObject toJson() throws Exception {

        JSONObject o = new JSONObject();

        o.put("subject", subject);
        o.put("difficulty", difficulty);
        o.put("question", question);

        JSONArray a = new JSONArray();

        for (String s : options) {
            a.put(s);
        }

        o.put("options", a);
        o.put("answer", answer);
        o.put("selected", selected);

        return o;
    }

    public static Question fromJson(JSONObject o) throws Exception {

        JSONArray a = o.getJSONArray("options");

        String[] opts = new String[a.length()];

        for (int i = 0; i < a.length(); i++) {
            opts[i] = a.getString(i);
        }

        Question q = new Question(
                o.optString("subject", "General"),
                o.optString("difficulty", "Easy"),
                o.getString("question"),
                opts,
                o.getInt("answer")
        );

        q.selected = o.optInt("selected", 0);

        return q;
    }
}
