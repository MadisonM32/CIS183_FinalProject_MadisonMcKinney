package com.example.cis183_finalproject_madisonmckinney;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity
{
    private DatabaseHelper databaseHelper;
    private SharedPreferences savedSettings;
    private String currentEmail;

    private ArrayList<Integer> standingTiles = new ArrayList<>();
    private final ArrayList<Integer> selectedTiles = new ArrayList<>();
    private final Random random = new Random();
    private boolean roundWasSaved;
    private int currentRoll;

    private TextView gameScoreText;
    private TextView tilesLeftText;
    private TextView rollResultText;
    private TextView gameMessageText;
    private TextView selectedTilesText;
    private final ArrayList<Button> tileButtons = new ArrayList<>();
    private Button rollTwoDiceButton;
    private Button finishRoundButton;
    private Button playAgainButton;
    private Button gameHomeButton;

    private Spinner playerFilterSpinner;
    private Spinner sortFilterSpinner;
    private Spinner scoreRangeSpinner;
    private TextView scoreSummaryText;
    private TextView scoresText;
    private final ArrayList<String> scoreFilterEmails = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        databaseHelper = new DatabaseHelper(this);
        savedSettings = getSharedPreferences("ShutBoxSettings", MODE_PRIVATE);
        currentEmail = savedSettings.getString("current_email", null);

        //Keep the user signed in on this device until they choose Log Out.
        if (currentEmail != null && databaseHelper.getUserByEmail(currentEmail) != null)
        {
            showDashboardScreen();
        }
        else
        {
            currentEmail = null;
            showLoginScreen();
        }
    }

    private void showLoginScreen()
    {
        setScreenLayout(R.layout.activity_main);

        EditText emailInput = findViewById(R.id.editLoginEmail);
        EditText passwordInput = findViewById(R.id.editLoginPassword);
        Button loginButton = findViewById(R.id.buttonLogin);
        Button registerButton = findViewById(R.id.buttonOpenRegister);

        loginButton.setOnClickListener(view ->
        {
            login(emailInput, passwordInput);
        });

        registerButton.setOnClickListener(view -> showRegisterScreen());
    }

    private void setScreenLayout(int layoutId)
    {
        setContentView(layoutId);

        ViewGroup contentContainer = findViewById(android.R.id.content);
        if (contentContainer == null || contentContainer.getChildCount() == 0)
        {
            return;
        }

        View screenRoot = contentContainer.getChildAt(0);
        int originalLeft = screenRoot.getPaddingLeft();
        int originalTop = screenRoot.getPaddingTop();
        int originalRight = screenRoot.getPaddingRight();
        int originalBottom = screenRoot.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(screenRoot, (view, windowInsets) ->
        {
            Insets safeArea = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());view.setPadding(originalLeft + safeArea.left, originalTop + safeArea.top, originalRight + safeArea.right, originalBottom + safeArea.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(screenRoot);
    }

    private void login(EditText emailInput, EditText passwordInput)
    {
        String email = emailInput.getText().toString().trim().toLowerCase(Locale.US);
        String password = passwordInput.getText().toString();

        if (email.isEmpty())
        {
            emailInput.setError("Enter your email.");
            emailInput.requestFocus();
            return;
        }

        if (password.isEmpty())
        {
            passwordInput.setError("Enter your password.");
            passwordInput.requestFocus();
            return;
        }

        DatabaseHelper.User user = databaseHelper.getUser(email, password);
        if (user == null)
        {
            passwordInput.setError("Email or password does not match.");
            passwordInput.requestFocus();
            return;
        }

        currentEmail = user.email;
        savedSettings.edit().putString("current_email", currentEmail).apply();
        showDashboardScreen();
    }

    private void showRegisterScreen()
    {
        setScreenLayout(R.layout.activity_register);

        EditText firstNameInput = findViewById(R.id.editFirstName);
        EditText lastNameInput = findViewById(R.id.editLastName);
        EditText emailInput = findViewById(R.id.editEmail);
        EditText passwordInput = findViewById(R.id.editPassword);
        EditText confirmPasswordInput = findViewById(R.id.editConfirmPassword);

        Button createAccountButton = findViewById(R.id.buttonCreateAccount);
        Button backButton = findViewById(R.id.buttonBackToLogin);

        createAccountButton.setOnClickListener(view ->
        {
            String firstName = firstNameInput.getText().toString().trim();
            String lastName = lastNameInput.getText().toString().trim();
            String email = emailInput.getText().toString().trim().toLowerCase(Locale.US);
            String password = passwordInput.getText().toString();
            String confirmPassword = confirmPasswordInput.getText().toString();

            if (firstName.isEmpty())
            {
                firstNameInput.setError("Enter your first name.");
                firstNameInput.requestFocus();
                return;
            }

            if (lastName.isEmpty())
            {
                lastNameInput.setError("Enter your last name.");
                lastNameInput.requestFocus();
                return;
            }

            if (email.isEmpty())
            {
                emailInput.setError("Enter your email address.");
                emailInput.requestFocus();
                return;
            }

            if (password.isEmpty())
            {
                passwordInput.setError("Enter a password.");
                passwordInput.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches())
            {
                emailInput.setError("Enter a valid email address.");
                return;
            }

            if (password.length() < 4)
            {
                passwordInput.setError("Use at least 4 characters for this class demo.");
                return;
            }

            if (!password.equals(confirmPassword))
            {
                confirmPasswordInput.setError("The passwords do not match.");
                confirmPasswordInput.requestFocus();
                return;
            }

            if (!databaseHelper.addUser(firstName, lastName, email, password))
            {
                emailInput.setError("An account already uses this email.");
                return;
            }

            currentEmail = email;
            savedSettings.edit().putString("current_email", currentEmail).apply();
            Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
            showDashboardScreen();
        });

        backButton.setOnClickListener(view -> showLoginScreen());
    }

    private void showDashboardScreen()
    {
        DatabaseHelper.User user = databaseHelper.getUserByEmail(currentEmail);
        if (user == null)
        {
            currentEmail = null;
            savedSettings.edit().remove("current_email").apply();
            showLoginScreen();
            return;
        }

        setScreenLayout(R.layout.activity_dashboard);

        TextView welcomeText = findViewById(R.id.textWelcome);
        welcomeText.setText("Welcome, " + user.firstName + "!");

        Button playButton = findViewById(R.id.buttonStartGame);
        Button scoresButton = findViewById(R.id.buttonViewScores);
        Button profileButton = findViewById(R.id.buttonMyProfile);
        Button logoutButton = findViewById(R.id.buttonLogout);

        playButton.setOnClickListener(view -> startNewGame());
        scoresButton.setOnClickListener(view -> showScoresScreen());
        profileButton.setOnClickListener(view -> showProfileScreen());
        logoutButton.setOnClickListener(view ->
        {
            currentEmail = null;
            savedSettings.edit().remove("current_email").apply();
            showLoginScreen();
        });
    }

    private void showProfileScreen()
    {
        DatabaseHelper.User user = databaseHelper.getUserByEmail(currentEmail);
        if (user == null)
        {
            showLoginScreen();
            return;
        }

        setScreenLayout(R.layout.activity_profile);

        EditText firstNameInput = findViewById(R.id.editProfileFirstName);
        EditText lastNameInput = findViewById(R.id.editProfileLastName);
        EditText emailInput = findViewById(R.id.editProfileEmail);
        EditText passwordInput = findViewById(R.id.editProfilePassword);

        firstNameInput.setText(user.firstName);
        lastNameInput.setText(user.lastName);
        emailInput.setText(user.email);

        Button saveButton = findViewById(R.id.buttonSaveProfile);
        Button deleteButton = findViewById(R.id.buttonDeleteAccount);
        Button homeButton = findViewById(R.id.buttonProfileHome);

        saveButton.setOnClickListener(view ->
        {
            String firstName = firstNameInput.getText().toString().trim();
            String lastName = lastNameInput.getText().toString().trim();
            String newEmail = emailInput.getText().toString().trim().toLowerCase(Locale.US);
            String newPassword = passwordInput.getText().toString();

            if (firstName.isEmpty())
            {
                firstNameInput.setError("Enter your first name.");
                firstNameInput.requestFocus();
                return;
            }

            if (lastName.isEmpty())
            {
                lastNameInput.setError("Enter your last name.");
                lastNameInput.requestFocus();
                return;
            }

            if (newEmail.isEmpty())
            {
                emailInput.setError("Enter your email address.");
                emailInput.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(newEmail).matches())
            {
                emailInput.setError("Enter a valid email address.");
                return;
            }

            if (!newPassword.isEmpty() && newPassword.length() < 4)
            {
                passwordInput.setError("Use at least 4 characters.");
                return;
            }

            if (newPassword.isEmpty())
            {
                newPassword = user.password;
            }

            String oldEmail = currentEmail;
            boolean updated = databaseHelper.updateUser(oldEmail, firstName, lastName, newEmail, newPassword);
            if (!updated)
            {
                emailInput.setError("That email is already used by another player.");
                return;
            }

            currentEmail = newEmail;
            savedSettings.edit().putString("current_email", currentEmail).apply();
            Toast.makeText(this, "Your information was saved.", Toast.LENGTH_SHORT).show();
            showDashboardScreen();
        });

        deleteButton.setOnClickListener(view ->
        {
            new AlertDialog.Builder(this)
                    .setTitle("Delete your account?")
                    .setMessage("Your account and saved games will be removed from this device.")
                    .setNegativeButton("Keep account", null)
                    .setPositiveButton("Delete account", (dialog, which) ->
                    {
                        databaseHelper.deleteUser(currentEmail);
                        currentEmail = null;
                        savedSettings.edit().remove("current_email").apply();
                        showLoginScreen();
                    })
                    .show();
        });

        homeButton.setOnClickListener(view -> showDashboardScreen());
    }

    private void showScoresScreen()
    {
        setScreenLayout(R.layout.activity_scores);

        playerFilterSpinner = findViewById(R.id.spinnerScorePlayer);
        sortFilterSpinner = findViewById(R.id.spinnerScoreSort);
        scoreRangeSpinner = findViewById(R.id.spinnerScoreRange);
        scoreSummaryText = findViewById(R.id.textScoreSummary);
        scoresText = findViewById(R.id.textScores);

        ArrayList<String> playerNames = new ArrayList<>();
        scoreFilterEmails.clear();
        playerNames.add("All players");
        scoreFilterEmails.add(null);

        for (DatabaseHelper.User user : databaseHelper.getAllUsers())
        {
            playerNames.add(user.firstName + " " + user.lastName);
            scoreFilterEmails.add(user.email);
        }

        setSpinnerItems(playerFilterSpinner, playerNames);
        setSpinnerItems(sortFilterSpinner, new String[]
        {
                "Lowest score first",
                "Highest score first",
                "Newest game first"
        });
        setSpinnerItems(scoreRangeSpinner, new String[]
        {
                "Any score",
                "0 to 15 points",
                "16 to 30 points",
                "31 or more points"
        });

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener()
        {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id)
            {
                updateScoresList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent)
            {
            }
        };

        playerFilterSpinner.setOnItemSelectedListener(filterListener);
        sortFilterSpinner.setOnItemSelectedListener(filterListener);
        scoreRangeSpinner.setOnItemSelectedListener(filterListener);

        Button homeButton = findViewById(R.id.buttonScoresHome);
        homeButton.setOnClickListener(view -> showDashboardScreen());

        updateScoresList();
    }

    private void setSpinnerItems(Spinner spinner, String[] items)
    {
        setSpinnerItems(spinner, Arrays.asList(items));
    }

    private void setSpinnerItems(Spinner spinner, List<String> items)
    {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items)
        {
            @Override
            public View getView(int position, View convertView, ViewGroup parent)
            {
                TextView itemText = (TextView) super.getView(position, convertView, parent);
                itemText.setTextSize(18);
                return itemText;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent)
            {
                TextView itemText = (TextView) super.getDropDownView(position, convertView, parent);
                itemText.setTextSize(18);
                return itemText;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void updateScoresList()
    {
        if (scoreSummaryText == null || scoresText == null || playerFilterSpinner == null ||
                sortFilterSpinner == null || scoreRangeSpinner == null)
        {
            return;
        }

        ArrayList<DatabaseHelper.GameScore> filteredScores = new ArrayList<>(databaseHelper.getAllScores());
        int playerPosition = playerFilterSpinner.getSelectedItemPosition();
        int scoreRangePosition = scoreRangeSpinner.getSelectedItemPosition();

        if (playerPosition > 0 && playerPosition < scoreFilterEmails.size())
        {
            String chosenEmail = scoreFilterEmails.get(playerPosition);
            ArrayList<DatabaseHelper.GameScore> playerScores = new ArrayList<>();

            for (DatabaseHelper.GameScore score : filteredScores)
            {
                if (score.email.equalsIgnoreCase(chosenEmail))
                {
                    playerScores.add(score);
                }
            }

            filteredScores = playerScores;
        }

        if (scoreRangePosition != 0)
        {
            ArrayList<DatabaseHelper.GameScore> rangeScores = new ArrayList<>();

            for (DatabaseHelper.GameScore score : filteredScores)
            {
                boolean isInRange = false;
                if (scoreRangePosition == 1 && score.score >= 0 && score.score <= 15)
                {
                    isInRange = true;
                }
                else if (scoreRangePosition == 2 && score.score >= 16 && score.score <= 30)
                {
                    isInRange = true;
                }
                else if (scoreRangePosition == 3 && score.score >= 31)
                {
                    isInRange = true;
                }

                if (isInRange)
                {
                    rangeScores.add(score);
                }
            }

            filteredScores = rangeScores;
        }

        final int sortPosition = sortFilterSpinner.getSelectedItemPosition();
        Collections.sort(filteredScores, new Comparator<DatabaseHelper.GameScore>()
        {
            @Override
            public int compare(DatabaseHelper.GameScore first, DatabaseHelper.GameScore second)
            {
                if (sortPosition == 1)
                {
                    return Integer.compare(second.score, first.score);
                }
                if (sortPosition == 2)
                {
                    return second.playedAt.compareTo(first.playedAt);
                }
                return Integer.compare(first.score, second.score);
            }
        });

        if (filteredScores.isEmpty())
        {
            scoreSummaryText.setText("No games match these filters.");
            scoresText.setText("Try changing the player, score order, or score range above.");
            return;
        }

        int bestScore = filteredScores.get(0).score;
        String bestPlayer = filteredScores.get(0).playerName;
        StringBuilder scoreLines = new StringBuilder();
        for (int index = 0; index < filteredScores.size(); index++)
        {
            DatabaseHelper.GameScore score = filteredScores.get(index);
            if (score.score < bestScore)
            {
                bestScore = score.score;
                bestPlayer = score.playerName;
            }

            scoreLines.append("#")
                    .append(index + 1)
                    .append("  ")
                    .append(score.playerName)
                    .append("\nScore: ")
                    .append(score.score)
                    .append(" points\nPlayed: ")
                    .append(score.playedAt)
                    .append("\n\n");
        }

        String gameWord = filteredScores.size() == 1 ? "game" : "games";
        scoreSummaryText.setText("Showing " + filteredScores.size() + " " + gameWord + "  •  Best score: " + bestScore + " points by " + bestPlayer);scoresText.setText(scoreLines.toString());
    }

    private void startNewGame()
    {
        standingTiles.clear();
        selectedTiles.clear();
        currentRoll = 0;

        for (int number = 1; number <= 12; number++)
        {
            standingTiles.add(number);
        }

        roundWasSaved = false;
        showGameScreen();
    }

    private void showGameScreen()
    {
        setScreenLayout(R.layout.activity_game);

        gameScoreText = findViewById(R.id.textGameScore);
        tilesLeftText = findViewById(R.id.textTilesLeft);
        rollResultText = findViewById(R.id.textRollResult);
        gameMessageText = findViewById(R.id.textGameMessage);
        selectedTilesText = findViewById(R.id.textSelectedTiles);
        rollTwoDiceButton = findViewById(R.id.buttonRollTwoDice);
        finishRoundButton = findViewById(R.id.buttonFinishRound);
        playAgainButton = findViewById(R.id.buttonPlayAgain);
        gameHomeButton = findViewById(R.id.buttonGameHome);

        tileButtons.clear();
        Button[] numberButtons =
        {
                findViewById(R.id.tile1),
                findViewById(R.id.tile2),
                findViewById(R.id.tile3),
                findViewById(R.id.tile4),
                findViewById(R.id.tile5),
                findViewById(R.id.tile6),
                findViewById(R.id.tile7),
                findViewById(R.id.tile8),
                findViewById(R.id.tile9),
                findViewById(R.id.tile10),
                findViewById(R.id.tile11),
                findViewById(R.id.tile12)
        };

        for (int index = 0; index < numberButtons.length; index++)
        {
            Button numberButton = numberButtons[index];
            int tileNumber = index + 1;
            tileButtons.add(numberButton);
            numberButton.setOnClickListener(view -> toggleTile(tileNumber));
        }

        updateTilesLeftText();
        gameScoreText.setText("Score so far: " + addRemainingTiles());
        rollResultText.setText("Roll the dice to start.");
        gameMessageText.setText("Tap numbers that add up to the dice roll. Matching tiles flip automatically.");
        updateSelectionSummary();

        rollTwoDiceButton.setOnClickListener(view -> rollDice());
        finishRoundButton.setOnClickListener(view -> finishRound("You ended the round."));
        playAgainButton.setOnClickListener(view -> startNewGame());
        gameHomeButton.setOnClickListener(view -> showDashboardScreen());

        playAgainButton.setVisibility(View.GONE);
        gameHomeButton.setVisibility(View.GONE);
        updateTileButtons();
        updateRollButtons();
    }

    private void rollDice()
    {
        if (roundWasSaved || currentRoll > 0)
        {
            return;
        }

        int firstDie = random.nextInt(6) + 1;
        int secondDie = random.nextInt(6) + 1;
        int rollTotal = firstDie + secondDie;
        rollResultText.setText("You rolled " + rollTotal + ".");

        currentRoll = rollTotal;
        selectedTiles.clear();

        if (!hasMatchingCombination(standingTiles, currentRoll, 0))
        {
            finishRound("No tile group can make " + rollTotal + ". Round over!");
            return;
        }

        tilesLeftText.setText("Tap numbers that add up to " + currentRoll + ".");
        gameMessageText.setText("Tap a number or group. Matching totals flip automatically.");
        updateTileButtons();
        updateSelectionSummary();
        updateRollButtons();
    }

    //This checks whether any group of the standing numbers can make the roll.
    private boolean hasMatchingCombination(ArrayList<Integer> tiles, int target, int startIndex)
    {
        if (target == 0)
        {
            return true;
        }

        if (target < 0)
        {
            return false;
        }

        for (int index = startIndex; index < tiles.size(); index++)
        {
            if (hasMatchingCombination(tiles, target - tiles.get(index), index + 1))
            {
                return true;
            }
        }

        return false;
    }

    private void toggleTile(int tileNumber)
    {
        if (roundWasSaved || currentRoll == 0 || !standingTiles.contains(tileNumber))
        {
            return;
        }

        if (selectedTiles.contains(tileNumber))
        {
            selectedTiles.remove(Integer.valueOf(tileNumber));
        }
        else if (sumSelectedTiles() + tileNumber <= currentRoll)
        {
            selectedTiles.add(tileNumber);
        }
        else
        {
            Toast.makeText(this, "That number would go past your roll.", Toast.LENGTH_SHORT).show();
        }

        if (sumSelectedTiles() == currentRoll)
        {
            applySelectedTiles();
            return;
        }

        updateTileButtons();
        updateSelectionSummary();
        updateRollButtons();
    }

    private int sumSelectedTiles()
    {
        int total = 0;
        for (Integer tile : selectedTiles)
        {
            total += tile;
        }
        return total;
    }

    private void updateSelectionSummary()
    {
        int selectedTotal = sumSelectedTiles();
        if (currentRoll == 0)
        {
            selectedTilesText.setText("Selected total: 0");
        }
        else if (selectedTiles.isEmpty())
        {
            selectedTilesText.setText("Selected total: 0 of " + currentRoll);
        }
        else
        {
            StringBuilder pickedNumbers = new StringBuilder("Selected: ");
            for (int index = 0; index < selectedTiles.size(); index++)
            {
                if (index > 0)
                {
                    pickedNumbers.append(" + ");
                }
                pickedNumbers.append(selectedTiles.get(index));
            }
            pickedNumbers.append(" = ").append(selectedTotal).append(" of ").append(currentRoll);
            selectedTilesText.setText(pickedNumbers.toString());
        }
    }

    //Remove the picked tiles as soon as they equal the dice total.
    private void applySelectedTiles()
    {
        if (currentRoll == 0 || sumSelectedTiles() != currentRoll)
        {
            return;
        }

        ArrayList<Integer> tilesToFlip = new ArrayList<>(selectedTiles);
        for (Integer tile : tilesToFlip)
        {
            standingTiles.remove(tile);
        }

        selectedTiles.clear();
        currentRoll = 0;
        updateTilesLeftText();
        gameScoreText.setText("Score so far: " + addRemainingTiles());
        rollResultText.setText("Tiles flipped. Roll again.");

        if (standingTiles.isEmpty())
        {
            finishRound("You shut the box! Your score is zero.");
            return;
        }

        gameMessageText.setText("Good move. Roll the two dice again when ready.");
        updateTileButtons();
        updateSelectionSummary();
        updateRollButtons();
    }

    private void updateTileButtons()
    {
        for (int index = 0; index < tileButtons.size(); index++)
        {
            Button tileButton = tileButtons.get(index);
            int tileNumber = index + 1;
            boolean isStanding = standingTiles.contains(tileNumber);
            boolean isSelected = selectedTiles.contains(tileNumber);

            tileButton.setEnabled(isStanding && currentRoll > 0 && !roundWasSaved);
            if (!isStanding)
            {
                tileButton.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.tile_down)));
                tileButton.setTextColor(getColor(R.color.text_muted));
                tileButton.setAlpha(0.55f);
            }
            else if (isSelected)
            {
                tileButton.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.tile_selected)));
                tileButton.setTextColor(getColor(R.color.white));
                tileButton.setAlpha(1.0f);
            }
            else
            {
                tileButton.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.tile_button)));
                tileButton.setTextColor(getColor(R.color.text_primary));
                tileButton.setAlpha(1.0f);
            }
        }
    }

    private void updateTilesLeftText()
    {
        if (standingTiles.isEmpty())
        {
            tilesLeftText.setText("Tiles left: none");
            return;
        }

        tilesLeftText.setText("Tiles still standing: " + standingTiles.size());
    }

    private int addRemainingTiles()
    {
        int total = 0;
        for (Integer tile : standingTiles)
        {
            total += tile;
        }
        return total;
    }

    private void updateRollButtons()
    {
        boolean canStartRoll = !roundWasSaved && currentRoll == 0;
        rollTwoDiceButton.setVisibility(canStartRoll ? View.VISIBLE : View.GONE);
        rollTwoDiceButton.setEnabled(canStartRoll);
        finishRoundButton.setVisibility(roundWasSaved ? View.GONE : View.VISIBLE);
    }

    private void finishRound(String message)
    {
        if (!roundWasSaved)
        {
            int finalScore = addRemainingTiles();
            String playedAt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
            databaseHelper.saveGame(currentEmail, finalScore, 12, playedAt);
            gameScoreText.setText("Final: " + finalScore + " points");
            updateTilesLeftText();
            rollResultText.setText("Round complete.");
            roundWasSaved = true;
            gameMessageText.setText(message + "\nFinal score: " + finalScore + " points\nNumbers still up: " + standingTiles);
        }

        currentRoll = 0;
        selectedTiles.clear();
        updateTileButtons();
        updateSelectionSummary();
        updateRollButtons();
        playAgainButton.setVisibility(View.VISIBLE);
        gameHomeButton.setVisibility(View.VISIBLE);
    }
}
