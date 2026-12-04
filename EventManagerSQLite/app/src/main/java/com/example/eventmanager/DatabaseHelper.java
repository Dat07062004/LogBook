package com.example.eventmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "events.db";
    public static final int DATABASE_VERSION = 1;
    public static final String TABLE_EVENTS = "events";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_ORGANISER = "organiser";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_DATE + " TEXT NOT NULL, "
                + COLUMN_LOCATION + " TEXT NOT NULL, "
                + COLUMN_ORGANISER + " TEXT NOT NULL, "
                + COLUMN_TYPE + " TEXT NOT NULL, "
                + COLUMN_STATUS + " TEXT NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the initial schema. Preserve existing event data for future upgrades.
    }

    public long insertEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = eventValues(event);
        return db.insert(TABLE_EVENTS, null, values);
    }

    public ArrayList<Event> getAllEvents() {
        ArrayList<Event> events = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                COLUMN_ID + " ASC"
        );

        try {
            if (cursor.moveToFirst()) {
                do {
                    events.add(eventFromCursor(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return events;
    }

    public Event getEventById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = COLUMN_ID + " = ?";
        String[] selectionArgs = new String[]{String.valueOf(id)};
        Cursor cursor = db.query(
                TABLE_EVENTS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                return eventFromCursor(cursor);
            }
        } finally {
            cursor.close();
        }
        return null;
    }

    public int updateEvent(Event event) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = eventValues(event);
        String whereClause = COLUMN_ID + " = ?";
        String[] whereArgs = new String[]{String.valueOf(event.getId())};
        return db.update(TABLE_EVENTS, values, whereClause, whereArgs);
    }

    public int deleteEvent(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String whereClause = COLUMN_ID + " = ?";
        String[] whereArgs = new String[]{String.valueOf(id)};
        return db.delete(TABLE_EVENTS, whereClause, whereArgs);
    }

    private ContentValues eventValues(Event event) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ORGANISER, event.getOrganiser());
        values.put(COLUMN_TYPE, event.getType());
        values.put(COLUMN_STATUS, event.getStatus());
        return values;
    }

    private Event eventFromCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
        String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
        String organiser = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORGANISER));
        String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS));

        return new Event(id, name, date, location, organiser, type, status);
    }
}
