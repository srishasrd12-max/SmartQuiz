package com.example.smartquiz;

import org.json.JSONArray;
import org.json.JSONObject;

public class Question {
    public String subject, difficulty, question;
    public String[] options = new String[3];
    public int answer;
    public int selected = 0;
    public Question(String subject, String difficulty, String question, String[] options, int answer) {
        this.subject=subject; this.difficulty=difficulty; this.question=question; this.options=options; this.answer=answer;
    }
    public JSONObject toJson() throws Exception {
        JSONObject o=new JSONObject(); o.put("subject",subject); o.put("difficulty",difficulty); o.put("question",question);
        JSONArray a=new JSONArray(); for(String s:options)a.put(s); o.put("options",a); o.put("answer",answer); o.put("selected",selected); return o;
    }
    public static Question fromJson(JSONObject o) throws Exception {
        JSONArray a=o.getJSONArray("options"); String[] opts={a.getString(0),a.getString(1),a.getString(2)};
        Question q=new Question(o.optString("subject","General"),o.optString("difficulty","Easy"),o.getString("question"),opts,o.getInt("answer")); q.selected=o.optInt("selected",0); return q;
    }
}
