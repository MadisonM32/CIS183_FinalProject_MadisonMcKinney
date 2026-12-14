package com.example.cis183_finalproject_madisonmckinney;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper
{
    private static final String DATABASE_NAME = "shut_box.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context)
    {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase database)
    {
        super.onConfigure(database);
        database.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase database)
    {
        database.execSQL("CREATE TABLE users (" + "email TEXT PRIMARY KEY COLLATE NOCASE, " + "first_name TEXT NOT NULL, " + "last_name TEXT NOT NULL, " + "password TEXT NOT NULL)");

        database.execSQL("CREATE TABLE games (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "email TEXT NOT NULL, " + "score INTEGER NOT NULL, " + "box_size INTEGER NOT NULL, " + "played_at TEXT NOT NULL, " + "FOREIGN KEY(email) REFERENCES users(email) " + "ON DELETE CASCADE ON UPDATE CASCADE)");

        seedDemoData(database);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion)
    {
        database.execSQL("DROP TABLE IF EXISTS games");
        database.execSQL("DROP TABLE IF EXISTS users");
        onCreate(database);
    }

    private void seedDemoData(SQLiteDatabase database)
    {
        if (DatabaseUtils.queryNumEntries(database, "users") > 0)
        {
            return;
        }

        String[][] demoUsers =
        {
                {"Mia", "Carter", "mia@example.com", "play123"},
                {"Noah", "Brooks", "noah@example.com", "play123"},
                {"Ava", "Patel", "ava@example.com", "play123"},
                {"Liam", "Chen", "liam@example.com", "play123"}
        };

        int[][] demoScores =
        {
                {18, 12, 24, 9},
                {31, 15, 28, 21},
                {7, 20, 11, 5},
                {26, 33, 19, 14}
        };

        String[][] gameDates =
        {
                {"2026-02-02 10:15", "2026-02-08 14:30", "2026-02-16 11:05", "2026-03-01 09:20"},
                {"2026-02-03 12:10", "2026-02-09 15:45", "2026-02-18 13:25", "2026-03-02 16:10"},
                {"2026-02-04 08:40", "2026-02-11 10:35", "2026-02-20 14:00", "2026-03-03 17:15"},
                {"2026-02-05 09:50", "2026-02-13 12:55", "2026-02-22 15:20", "2026-03-04 18:05"}
        };

        for (int userIndex = 0; userIndex < demoUsers.length; userIndex++)
        {
            ContentValues userValues = new ContentValues();
            userValues.put("first_name", demoUsers[userIndex][0]);
            userValues.put("last_name", demoUsers[userIndex][1]);
            userValues.put("email", demoUsers[userIndex][2]);
            userValues.put("password", demoUsers[userIndex][3]);
            database.insert("users", null, userValues);

            for (int gameIndex = 0; gameIndex < demoScores[userIndex].length; gameIndex++)
            {
                ContentValues gameValues = new ContentValues();
                gameValues.put("email", demoUsers[userIndex][2]);
                gameValues.put("score", demoScores[userIndex][gameIndex]);
                gameValues.put("box_size", 12);
                gameValues.put("played_at", gameDates[userIndex][gameIndex]);
                database.insert("games", null, gameValues);
            }
        }
    }

    public boolean addUser(String firstName, String lastName, String email, String password)
    {
        ContentValues values = new ContentValues();
        values.put("first_name", firstName);
        values.put("last_name", lastName);
        values.put("email", email);
        values.put("password", password);

        long rowNumber = getWritableDatabase().insert("users", null, values);
        return rowNumber != -1;
    }

    public User getUser(String email, String password)
    {
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.rawQuery("SELECT first_name, last_name, email, password FROM users WHERE email = ? AND password = ?", new String[]{email, password});

        User foundUser = null;
        if (cursor.moveToFirst())
        {
            foundUser = readUser(cursor);
        }
        cursor.close();
        return foundUser;
    }

    public User getUserByEmail(String email)
    {
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.rawQuery("SELECT first_name, last_name, email, password FROM users WHERE email = ?", new String[]{email});

        User foundUser = null;
        if (cursor.moveToFirst())
        {
            foundUser = readUser(cursor);
        }
        cursor.close();
        return foundUser;
    }

    private User readUser(Cursor cursor)
    {
        return new User(cursor.getString(0), cursor.getString(1), cursor.getString(2), cursor.getString(3));
    }

    public ArrayList<User> getAllUsers()
    {
        ArrayList<User> users = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery("SELECT first_name, last_name, email, password FROM users ORDER BY first_name, last_name", null);

        while (cursor.moveToNext())
        {
            users.add(readUser(cursor));
        }
        cursor.close();
        return users;
    }

    public boolean updateUser(String oldEmail, String firstName, String lastName,
                             String newEmail, String newPassword)
    {
        Cursor duplicateEmail = getReadableDatabase().rawQuery("SELECT email FROM users WHERE email = ? AND email != ?", new String[]{newEmail, oldEmail});
        boolean emailIsAlreadyUsed = duplicateEmail.moveToFirst();
        duplicateEmail.close();

        if (emailIsAlreadyUsed)
        {
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("first_name", firstName);
        values.put("last_name", lastName);
        values.put("email", newEmail);
        values.put("password", newPassword);

        int rowsChanged = getWritableDatabase().update("users", values, "email = ?", new String[]{oldEmail});
        return rowsChanged > 0;
    }

    public boolean deleteUser(String email)
    {
        int rowsDeleted = getWritableDatabase().delete("users", "email = ?", new String[]{email});
        return rowsDeleted > 0;
    }

    public void saveGame(String email, int score, int boxSize, String playedAt)
    {
        ContentValues values = new ContentValues();
        values.put("email", email);
        values.put("score", score);
        values.put("box_size", boxSize);
        values.put("played_at", playedAt);
        getWritableDatabase().insert("games", null, values);
    }

    public ArrayList<GameScore> getAllScores()
    {
        ArrayList<GameScore> scores = new ArrayList<>();
        Cursor cursor = getReadableDatabase().rawQuery("SELECT games.email, users.first_name, users.last_name, games.score, games.played_at " + "FROM games INNER JOIN users ON games.email = users.email", null);

        while (cursor.moveToNext())
        {
            String playerName = cursor.getString(1) + " " + cursor.getString(2);
            scores.add(new GameScore(cursor.getString(0), playerName, cursor.getInt(3), cursor.getString(4)));
        }
        cursor.close();
        return scores;
    }

    public static class User
    {
        public final String firstName;
        public final String lastName;
        public final String email;
        public final String password;

        public User(String firstName, String lastName, String email, String password)
        {
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
            this.password = password;
        }
    }

    public static class GameScore
    {
        public final String email;
        public final String playerName;
        public final int score;
        public final String playedAt;

        public GameScore(String email, String playerName, int score, String playedAt)
        {
            this.email = email;
            this.playerName = playerName;
            this.score = score;
            this.playedAt = playedAt;
        }
    }
}
