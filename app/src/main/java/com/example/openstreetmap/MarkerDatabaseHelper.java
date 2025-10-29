package com.example.openstreetmap;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class MarkerDatabaseHelper extends SQLiteOpenHelper {
    
    private static final String DATABASE_NAME = "markers.db";
    private static final int DATABASE_VERSION = 1;
    
    private static final String TABLE_MARKERS = "markers";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_LATITUDE = "latitude";
    private static final String COLUMN_LONGITUDE = "longitude";
    
    private static final String CREATE_TABLE_MARKERS = 
        "CREATE TABLE " + TABLE_MARKERS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_NAME + " TEXT NOT NULL, " +
        COLUMN_DESCRIPTION + " TEXT, " +
        COLUMN_LATITUDE + " REAL NOT NULL, " +
        COLUMN_LONGITUDE + " REAL NOT NULL" +
        ")";
    
    public MarkerDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_MARKERS);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MARKERS);
        onCreate(db);
    }
    
    public long saveMarker(String name, String description, double latitude, double longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_LATITUDE, latitude);
        values.put(COLUMN_LONGITUDE, longitude);
        
        long id = db.insert(TABLE_MARKERS, null, values);
        db.close();
        return id;
    }
    
    public List<MarkerData> getAllMarkers() {
        List<MarkerData> markers = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_MARKERS, 
            new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_DESCRIPTION, COLUMN_LATITUDE, COLUMN_LONGITUDE},
            null, null, null, null, null);
        
        if (cursor.moveToFirst()) {
            do {
                MarkerData marker = new MarkerData(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE))
                );
                markers.add(marker);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return markers;
    }
    
    public MarkerData getMarkerById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MARKERS,
            new String[]{COLUMN_ID, COLUMN_NAME, COLUMN_DESCRIPTION, COLUMN_LATITUDE, COLUMN_LONGITUDE},
            COLUMN_ID + "=?",
            new String[]{String.valueOf(id)},
            null, null, null);
        
        MarkerData marker = null;
        if (cursor.moveToFirst()) {
            marker = new MarkerData(
                cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LATITUDE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LONGITUDE))
            );
        }
        
        cursor.close();
        db.close();
        return marker;
    }
    
    public boolean deleteMarker(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_MARKERS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
}
