package com.example.a30_13;



import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DBNAME = "ParticipantDB.db";

    public DBHelper(Context context) {
        super(context, DBNAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // id primary key, name, skill, email
        db.execSQL("CREATE TABLE participants(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, skill TEXT, email TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS participants");
        onCreate(db);
    }

    public boolean insertParticipant(String name, String skill, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("skill", skill);
        cv.put("email", email);
        long res = db.insert("participants", null, cv);
        return res != -1;
    }

    // return cursor sorted by skill then by name
    public Cursor getParticipantsSortedBySkill() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM participants ORDER BY skill COLLATE NOCASE ASC, name COLLATE NOCASE ASC", null);
    }
}
