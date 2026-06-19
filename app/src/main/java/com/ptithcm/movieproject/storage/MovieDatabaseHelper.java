package com.ptithcm.movieproject.storage;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.ptithcm.movieproject.models.*;

import java.util.ArrayList;
import java.util.List;

public class MovieDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "movies.db";
    private static final int DATABASE_VERSION = 6;

    public static final String TABLE_MOVIES = "movies";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_GENRE = "genre";
    public static final String COLUMN_RELEASE_DATE = "release_date";
    public static final String COLUMN_SYNOPSIS = "synopsis";
    public static final String COLUMN_ORIGINAL_URL = "original_url";
    public static final String COLUMN_RESOLVED_URL = "resolved_image_url";
    public static final String COLUMN_TYPE = "type"; // "NOW_SHOWING" or "COMING_SOON"
    public static final String COLUMN_DURATION = "duration";

    public MovieDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_MOVIES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT UNIQUE, " +
                COLUMN_GENRE + " TEXT, " +
                COLUMN_RELEASE_DATE + " TEXT, " +
                COLUMN_SYNOPSIS + " TEXT, " +
                COLUMN_ORIGINAL_URL + " TEXT, " +
                COLUMN_RESOLVED_URL + " TEXT, " +
                COLUMN_TYPE + " TEXT, " +
                COLUMN_DURATION + " INTEGER DEFAULT 120, " +
                "age_limit INTEGER DEFAULT 16, " +
                "country TEXT, " +
                "director TEXT, " +
                "language TEXT, " +
                "trailer_url TEXT)";
        db.execSQL(createTable);

        String createTicketsTable = "CREATE TABLE tickets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_email TEXT, " +
                "movie_title TEXT, " +
                "showtime TEXT, " +
                "seats TEXT, " +
                "order_code TEXT UNIQUE, " +
                "is_paid INTEGER, " +
                "subtotal_ticket REAL, " +
                "subtotal_food REAL, " +
                "discount REAL, " +
                "total REAL, " +
                "booking_date TEXT, " +
                "synced INTEGER DEFAULT 0)";
        db.execSQL(createTicketsTable);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL("CREATE TABLE IF NOT EXISTS user_avatars (email TEXT PRIMARY KEY, avatar_path TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
        db.execSQL("DROP TABLE IF EXISTS tickets");
        db.execSQL("DROP TABLE IF EXISTS user_avatars");
        onCreate(db);
    }

    public void saveUserAvatar(String email, String avatarPath) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("avatar_path", avatarPath);
        db.insertWithOnConflict("user_avatars", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public String getUserAvatar(String email) {
        if (email == null) return null;
        SQLiteDatabase db = getReadableDatabase();
        String result = null;
        Cursor cursor = null;
        try {
            cursor = db.query("user_avatars", new String[]{"avatar_path"}, "email = ?", new String[]{email}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                result = cursor.getString(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
        return result;
    }

    public void insertOrUpdateMovie(String title, String genre, String releaseDate, String synopsis, String originalUrl, String resolvedUrl, String type) {
        insertOrUpdateMovie(title, genre, releaseDate, synopsis, originalUrl, resolvedUrl, type, 120, 16, "Việt Nam", "Lý Hải", "Tiếng Việt", "");
    }

    public void insertOrUpdateMovie(String title, String genre, String releaseDate, String synopsis, String originalUrl, String resolvedUrl, String type, int duration) {
        insertOrUpdateMovie(title, genre, releaseDate, synopsis, originalUrl, resolvedUrl, type, duration, 16, "Việt Nam", "Lý Hải", "Tiếng Việt", "");
    }

    public void insertOrUpdateMovie(String title, String genre, String releaseDate, String synopsis, String originalUrl, String resolvedUrl, String type, int duration, int ageLimit, String country, String director, String language, String trailerUrl) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_GENRE, genre);
        values.put(COLUMN_RELEASE_DATE, releaseDate);
        values.put(COLUMN_SYNOPSIS, synopsis);
        values.put(COLUMN_ORIGINAL_URL, originalUrl);
        values.put(COLUMN_RESOLVED_URL, resolvedUrl);
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_DURATION, duration);
        values.put("age_limit", ageLimit);
        values.put("country", country);
        values.put("director", director);
        values.put("language", language);
        values.put("trailer_url", trailerUrl);

        long result = db.insertWithOnConflict(TABLE_MOVIES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        if (result == -1) {
            Log.e("MovieDatabaseHelper", "Failed to insert/update movie: " + title);
        } else {
            Log.d("MovieDatabaseHelper", "Successfully saved movie: " + title + " with duration: " + duration);
        }
    }

    public void updateResolvedUrl(String title, String resolvedUrl) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RESOLVED_URL, resolvedUrl);
        db.update(TABLE_MOVIES, values, COLUMN_TITLE + " = ?", new String[]{title});
    }

    public void clearAllMovies() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_MOVIES, null, null);
    }

    public void clearAllMoviesByType(String type) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_MOVIES, COLUMN_TYPE + " = ?", new String[]{type});
    }

    public String getResolvedUrlByTitle(String title) {
        SQLiteDatabase db = getReadableDatabase();
        String result = null;
        Cursor cursor = db.query(TABLE_MOVIES, new String[]{COLUMN_RESOLVED_URL}, COLUMN_TITLE + " = ?", new String[]{title}, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                result = cursor.getString(0);
            }
            cursor.close();
        }
        return result;
    }

    public String getOriginalUrlByTitle(String title) {
        SQLiteDatabase db = getReadableDatabase();
        String result = null;
        Cursor cursor = db.query(TABLE_MOVIES, new String[]{COLUMN_ORIGINAL_URL}, COLUMN_TITLE + " = ?", new String[]{title}, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                result = cursor.getString(0);
            }
            cursor.close();
        }
        return result;
    }

    public List<NowShowingMovie> getAllNowShowing() {
        List<NowShowingMovie> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_MOVIES, 
                new String[]{COLUMN_TITLE, COLUMN_GENRE, COLUMN_ORIGINAL_URL, COLUMN_DURATION}, 
                COLUMN_TYPE + " = ?", new String[]{"NOW_SHOWING"}, null, null, COLUMN_ID + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String title = cursor.getString(0);
                String genre = cursor.getString(1);
                String url = cursor.getString(2);
                int duration = cursor.getInt(3);
                list.add(new NowShowingMovie(title, genre, url, duration));
            }
            cursor.close();
        }
        return list;
    }

    public List<ComingSoonMovie> getAllComingSoon() {
        List<ComingSoonMovie> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_MOVIES, 
                new String[]{COLUMN_TITLE, COLUMN_RELEASE_DATE, COLUMN_GENRE, COLUMN_SYNOPSIS, COLUMN_DURATION}, 
                COLUMN_TYPE + " = ?", new String[]{"COMING_SOON"}, null, null, COLUMN_ID + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String title = cursor.getString(0);
                String releaseDate = cursor.getString(1);
                String genre = cursor.getString(2);
                String synopsis = cursor.getString(3);
                int duration = cursor.getInt(4);
                list.add(new ComingSoonMovie(title, releaseDate, genre, synopsis, "", duration));
            }
            cursor.close();
        }
        return list;
    }

    public void insertOrUpdateTicket(Ticket ticket) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_email", ticket.userEmail);
        values.put("movie_title", ticket.movieTitle);
        values.put("showtime", ticket.showtime);
        values.put("seats", ticket.seats);
        values.put("order_code", ticket.orderCode);
        values.put("is_paid", ticket.isPaid ? 1 : 0);
        values.put("subtotal_ticket", ticket.subtotalTicket);
        values.put("subtotal_food", ticket.subtotalFood);
        values.put("discount", ticket.discount);
        values.put("total", ticket.total);
        values.put("booking_date", ticket.bookingDate);
        values.put("synced", ticket.synced ? 1 : 0);

        db.insertWithOnConflict("tickets", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Ticket> getAllTickets() {
        List<Ticket> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("tickets", null, null, null, null, null, "id DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String subEmail = cursor.getString(cursor.getColumnIndexOrThrow("user_email"));
                String movieTitle = cursor.getString(cursor.getColumnIndexOrThrow("movie_title"));
                String showtime = cursor.getString(cursor.getColumnIndexOrThrow("showtime"));
                String seats = cursor.getString(cursor.getColumnIndexOrThrow("seats"));
                String orderCode = cursor.getString(cursor.getColumnIndexOrThrow("order_code"));
                boolean isPaid = cursor.getInt(cursor.getColumnIndexOrThrow("is_paid")) == 1;
                double subTotalTicket = cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal_ticket"));
                double subTotalFood = cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal_food"));
                double discount = cursor.getDouble(cursor.getColumnIndexOrThrow("discount"));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                String bDate = cursor.getString(cursor.getColumnIndexOrThrow("booking_date"));
                boolean synced = cursor.getInt(cursor.getColumnIndexOrThrow("synced")) == 1;

                Ticket t = new Ticket(
                    subEmail, movieTitle, showtime, seats, orderCode, isPaid, 
                    subTotalTicket, subTotalFood, discount, total, bDate
                );
                t.synced = synced;
                list.add(t);
            }
            cursor.close();
        }
        return list;
    }

    public List<Ticket> getUnsyncedTickets() {
        List<Ticket> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("tickets", null, "synced = 0", null, null, null, "id ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String subEmail = cursor.getString(cursor.getColumnIndexOrThrow("user_email"));
                String movieTitle = cursor.getString(cursor.getColumnIndexOrThrow("movie_title"));
                String showtime = cursor.getString(cursor.getColumnIndexOrThrow("showtime"));
                String seats = cursor.getString(cursor.getColumnIndexOrThrow("seats"));
                String orderCode = cursor.getString(cursor.getColumnIndexOrThrow("order_code"));
                boolean isPaid = cursor.getInt(cursor.getColumnIndexOrThrow("is_paid")) == 1;
                double subTotalTicket = cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal_ticket"));
                double subTotalFood = cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal_food"));
                double discount = cursor.getDouble(cursor.getColumnIndexOrThrow("discount"));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
                String bDate = cursor.getString(cursor.getColumnIndexOrThrow("booking_date"));

                Ticket t = new Ticket(
                    subEmail, movieTitle, showtime, seats, orderCode, isPaid, 
                    subTotalTicket, subTotalFood, discount, total, bDate
                );
                t.synced = false;
                list.add(t);
            }
            cursor.close();
        }
        return list;
    }

    public void markAsSynced(String orderCode) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("synced", 1);
        db.update("tickets", values, "order_code = ?", new String[]{orderCode});
    }

    public void deleteTicket(String orderCode) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("tickets", "order_code = ?", new String[]{orderCode});
    }
}
