package lk.javainstitute.mediator.model;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

public class SQLiteHelper extends SQLiteOpenHelper {


    public SQLiteHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL("CREATE TABLE student (\n" +
                "    id      TEXT PRIMARY KEY,\n" +
                "    nic     TEXT,\n" +
                "    email   TEXT,\n" +
                "    fname   TEXT,\n" +
                "    lname   TEXT,\n" +
                "    city    TEXT,\n" +
                "    subject TEXT,\n" +
                "    grade   TEXT\n" +
                ");");
        Log.i("sqliteDB","onCreate");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

    }
}
