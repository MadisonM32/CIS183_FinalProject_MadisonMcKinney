# CIS183_FinalProject_MadisonMcKinney

Shut the Box is a small Java and XML Android app for the CIS183 final project.
The screens use a dark navy background with blue buttons.

## What the app does

- Creates accounts and lets a player sign in.
- Lets the signed-in player view and edit their own first name, last name, email, and password, or delete their account.
- Plays a 1-to-12 tile round using two dice. Picked tiles turn gray and flip automatically when their total matches the roll.
- Saves each completed round and its remaining-tile score in a local SQLite database.
- Shows every player's saved scores with filters for player, score order/date, and score range.

## Demo logins

All sample accounts use the password `play123`.

| Player | Email |
| --- | --- |
| Mia Carter | `mia@example.com` |
| Noah Brooks | `noah@example.com` |
| Ava Patel | `ava@example.com` |
| Liam Chen | `liam@example.com` |

The app creates these four sample users and four sample games per user the first time its local database is created.

## Moving controls in Android Studio

Each screen has its own XML layout under `app/src/main/res/layout`. Open a layout and choose the **Design** tab to move or resize its text boxes, buttons, and other controls. The Java code is in `app/src/main/java/com/example/cis183_finalproject_madisonmckinney`.

## Score filters

1. Filter by player: all players or one selected player.
2. Sort: lowest score, highest score, or newest game.
3. Score range: any score, 0 to 15, 16 to 30, or 31 and higher.
