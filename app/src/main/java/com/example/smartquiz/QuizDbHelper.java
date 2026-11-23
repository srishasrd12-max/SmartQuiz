package com.example.smartquiz;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class QuizDbHelper extends SQLiteOpenHelper {
    private static final String DB="smartquiz.db"; private static final int VERSION=1;
    public QuizDbHelper(Context c){super(c,DB,null,VERSION);}
    @Override public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE questions(id INTEGER PRIMARY KEY AUTOINCREMENT, subject TEXT, difficulty TEXT, question TEXT UNIQUE, o1 TEXT, o2 TEXT, o3 TEXT, answer INTEGER)");
        db.execSQL("CREATE TABLE scores(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, score INTEGER, total INTEGER, percent REAL, date TEXT)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldV,int newV){db.execSQL("DROP TABLE IF EXISTS questions");db.execSQL("DROP TABLE IF EXISTS scores");onCreate(db);}
    public void seedIfEmpty(Context c){
        SQLiteDatabase db=getWritableDatabase(); Cursor cur=db.rawQuery("SELECT COUNT(*) FROM questions",null); cur.moveToFirst(); int count=cur.getInt(0);cur.close(); if(count>0)return;
        try(InputStream is=c.getAssets().open("questions.json")){byte[] b=new byte[is.available()];is.read(b); JSONArray arr=new JSONArray(new String(b,StandardCharsets.UTF_8)); db.beginTransaction();
            for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i); JSONArray a=o.getJSONArray("options"); ContentValues v=new ContentValues();v.put("subject",o.getString("subject"));v.put("difficulty",o.getString("difficulty"));v.put("question",o.getString("question"));v.put("o1",a.getString(0));v.put("o2",a.getString(1));v.put("o3",a.getString(2));v.put("answer",o.getInt("answer"));db.insertWithOnConflict("questions",null,v,SQLiteDatabase.CONFLICT_IGNORE);} db.setTransactionSuccessful();db.endTransaction();
        }catch(Exception e){android.util.Log.e("SmartQuiz","Question bank load failed",e);}
    }
    public void importQuestions(JSONArray arr){SQLiteDatabase db=getWritableDatabase(); db.beginTransaction(); try{for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);JSONArray a=o.getJSONArray("options");ContentValues v=new ContentValues();v.put("subject",o.getString("subject"));v.put("difficulty",o.optString("difficulty","Easy"));v.put("question",o.getString("question"));v.put("o1",a.getString(0));v.put("o2",a.getString(1));v.put("o3",a.getString(2));v.put("answer",o.getInt("answer"));db.insertWithOnConflict("questions",null,v,SQLiteDatabase.CONFLICT_REPLACE);}db.setTransactionSuccessful();}catch(Exception e){throw new RuntimeException(e);}finally{db.endTransaction();}}
    public ArrayList<Question> getQuestions(String subject,String difficulty){ArrayList<Question> list=new ArrayList<>();SQLiteDatabase db=getReadableDatabase();String where="1=1";ArrayList<String> args=new ArrayList<>();if(!subject.equals("All Subjects")){where+=" AND subject=?";args.add(subject);}if(!difficulty.equals("All Difficulties")){where+=" AND difficulty=?";args.add(difficulty);}Cursor c=db.query("questions",null,where,args.toArray(new String[0]),null,null,null);while(c.moveToNext())list.add(new Question(c.getString(c.getColumnIndexOrThrow("subject")),c.getString(c.getColumnIndexOrThrow("difficulty")),c.getString(c.getColumnIndexOrThrow("question")),new String[]{c.getString(c.getColumnIndexOrThrow("o1")),c.getString(c.getColumnIndexOrThrow("o2")),c.getString(c.getColumnIndexOrThrow("o3"))},c.getInt(c.getColumnIndexOrThrow("answer"))));c.close();return list;}
    public void saveScore(String name,int score,int total){ContentValues v=new ContentValues();v.put("name",name);v.put("score",score);v.put("total",total);v.put("percent",total==0?0:score*100.0/total);v.put("date",new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date()));getWritableDatabase().insert("scores",null,v);}
    public int bestScore(){Cursor c=getReadableDatabase().rawQuery("SELECT MAX(score) FROM scores",null);c.moveToFirst();int n=c.isNull(0)?0:c.getInt(0);c.close();return n;}
    public String scoreHistory(){StringBuilder s=new StringBuilder();Cursor c=getReadableDatabase().rawQuery("SELECT name,score,total,date FROM scores ORDER BY id DESC LIMIT 10",null);while(c.moveToNext())s.append(c.getString(0)).append(" — ").append(c.getInt(1)).append("/").append(c.getInt(2)).append("  ·  ").append(c.getString(3)).append("\n");c.close();return s.length()==0?"No quiz attempts yet.":s.toString();}
}
