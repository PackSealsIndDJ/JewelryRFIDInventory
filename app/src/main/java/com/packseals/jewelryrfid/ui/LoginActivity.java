package com.packseals.jewelryrfid.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.AppUser;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.util.PasswordHasher;

public class LoginActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private TextView title;
    private TextView hint;
    private TextView error;
    private Button submit;
    private boolean firstRun;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSharedPreferences("session", MODE_PRIVATE).contains("username")) {
            openDashboard();
            return;
        }
        setContentView(R.layout.activity_login);
        repository = InventoryRepository.getInstance(this);
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        title = findViewById(R.id.loginTitle);
        hint = findViewById(R.id.loginHint);
        error = findViewById(R.id.authError);
        submit = findViewById(R.id.submitLogin);
        submit.setEnabled(false);
        repository.execute(() -> {
            boolean noAccounts = repository.userDao().countUsers() == 0;
            runOnUiThread(() -> {
                firstRun = noAccounts;
                title.setText(noAccounts ? "Create administrator" : "Jewelry inventory");
                hint.setText(noAccounts
                        ? "Create the first offline administrator account"
                        : "Sign in to your offline inventory");
                submit.setText(noAccounts ? "Create account" : "Sign in");
                submit.setEnabled(true);
            });
        });
        submit.setOnClickListener(view -> authenticate());
    }

    private void authenticate() {
        String username = textOf(usernameInput).trim();
        String password = textOf(passwordInput);
        if (username.isEmpty() || password.isEmpty()) {
            error.setText("Enter both a username and password.");
            return;
        }
        if (firstRun && password.length() < 10) {
            error.setText("Use at least 10 characters for the administrator password.");
            return;
        }
        submit.setEnabled(false);
        error.setText("");
        repository.execute(() -> {
            try {
                String role;
                if (firstRun) {
                    String[] passwordData = PasswordHasher.hash(password);
                    AppUser user = new AppUser();
                    user.username = username;
                    user.passwordSalt = passwordData[0];
                    user.passwordHash = passwordData[1];
                    user.role = "ADMIN";
                    repository.userDao().insert(user);
                    role = user.role;
                } else {
                    AppUser user = repository.userDao().findByUsername(username);
                    if (user == null) {
                        throw new IllegalArgumentException("Username or password is incorrect.");
                    }
                    if (!PasswordHasher.matches(password, user.passwordSalt, user.passwordHash)) {
                        throw new IllegalArgumentException("Username or password is incorrect.");
                    }
                    role = user.role;
                }
                getSharedPreferences("session", MODE_PRIVATE).edit()
                        .putString("username", username).putString("role", role).apply();
                runOnUiThread(this::openDashboard);
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    submit.setEnabled(true);
                    error.setText(exception.getMessage() == null
                            ? "Unable to authenticate. Try again." : exception.getMessage());
                });
            }
        });
    }

    private String textOf(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private void openDashboard() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
