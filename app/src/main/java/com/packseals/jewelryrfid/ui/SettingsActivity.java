package com.packseals.jewelryrfid.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.packseals.jewelryrfid.R;
import com.packseals.jewelryrfid.data.AppUser;
import com.packseals.jewelryrfid.data.InventoryRepository;
import com.packseals.jewelryrfid.util.PasswordHasher;
import com.packseals.jewelryrfid.util.UserSession;
import java.util.List;
import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {
    private InventoryRepository repository;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private MaterialAutoCompleteTextView roleInput;
    private MaterialButton createButton;
    private TextView message;
    private LinearLayout userList;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!UserSession.requireAdmin(this)) {
            return;
        }
        setContentView(R.layout.activity_settings);
        repository = InventoryRepository.getInstance(this);
        currentUsername = getSharedPreferences("session", MODE_PRIVATE)
                .getString("username", "");
        usernameInput = findViewById(R.id.newUsername);
        passwordInput = findViewById(R.id.newPassword);
        roleInput = findViewById(R.id.newRole);
        createButton = findViewById(R.id.createUser);
        message = findViewById(R.id.settingsMessage);
        userList = findViewById(R.id.userList);
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, new String[]{"Staff", "Administrator"});
        roleInput.setAdapter(roleAdapter);
        roleInput.setText("Staff", false);
        createButton.setOnClickListener(v -> createUser());
        refreshUsers();
    }

    private void createUser() {
        String username = value(usernameInput).trim().toLowerCase(Locale.ROOT);
        String password = value(passwordInput);
        if (!username.matches("[a-z0-9._-]{3,32}")) {
            message.setText("Username must be 3–32 letters, numbers, dots, underscores, or hyphens.");
            return;
        }
        if (password.length() < 10) {
            message.setText("Use at least 10 characters for the password.");
            return;
        }
        String role = "Administrator".equals(roleInput.getText().toString())
                ? "ADMIN" : "STAFF";
        createButton.setEnabled(false);
        repository.execute(() -> {
            try {
                String[] passwordData = PasswordHasher.hash(password);
                AppUser user = new AppUser();
                user.username = username;
                user.passwordSalt = passwordData[0];
                user.passwordHash = passwordData[1];
                user.role = role;
                repository.userDao().insert(user);
                runOnUiThread(() -> {
                    usernameInput.setText("");
                    passwordInput.setText("");
                    message.setText("Created " + username + " as "
                            + ("ADMIN".equals(user.role) ? "administrator." : "staff."));
                    createButton.setEnabled(true);
                    refreshUsers();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    message.setText("Could not create account: " + safeMessage(exception));
                    createButton.setEnabled(true);
                });
            }
        });
    }

    private void refreshUsers() {
        repository.execute(() -> {
            List<AppUser> users = repository.userDao().getUsers();
            runOnUiThread(() -> renderUsers(users));
        });
    }

    private void renderUsers(List<AppUser> users) {
        userList.removeAllViews();
        for (AppUser user : users) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(4, 12, 4, 12);
            TextView account = new TextView(this);
            account.setText(user.username + "  ·  "
                    + ("ADMIN".equals(user.role) ? "Administrator" : "Staff"));
            account.setTextColor(getColor(R.color.ink));
            account.setTextSize(15);
            row.addView(account);
            if (!currentUsername.equals(user.username)) {
                LinearLayout actions = new LinearLayout(this);
                actions.setGravity(Gravity.END);
                MaterialButton roleButton = new MaterialButton(this, null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle);
                roleButton.setText("ADMIN".equals(user.role) ? "Make staff" : "Promote to admin");
                roleButton.setOnClickListener(v -> changeRole(user));
                MaterialButton deleteButton = new MaterialButton(this, null,
                        com.google.android.material.R.attr.materialButtonOutlinedStyle);
                deleteButton.setText("Remove");
                deleteButton.setOnClickListener(v -> confirmDelete(user));
                actions.addView(roleButton);
                actions.addView(deleteButton);
                row.addView(actions);
            } else {
                TextView current = new TextView(this);
                current.setText("Signed-in administrator");
                current.setTextColor(getColor(R.color.muted));
                row.addView(current);
            }
            userList.addView(row);
            View divider = new View(this);
            divider.setBackgroundColor(0xFFE4D9CC);
            userList.addView(divider, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
        }
    }

    private void changeRole(AppUser user) {
        repository.execute(() -> {
            try {
                if ("ADMIN".equals(user.role) && repository.userDao().countAdmins() <= 1) {
                    throw new IllegalStateException("At least one administrator account must remain.");
                }
                user.role = "ADMIN".equals(user.role) ? "STAFF" : "ADMIN";
                repository.userDao().update(user);
                runOnUiThread(() -> {
                    message.setText("Updated role for " + user.username + ".");
                    refreshUsers();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Role update failed: " + safeMessage(exception)));
            }
        });
    }

    private void confirmDelete(AppUser user) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Remove " + user.username + "?")
                .setMessage("This account will no longer be able to sign in.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove", (dialog, which) -> deleteUser(user))
                .show();
    }

    private void deleteUser(AppUser user) {
        repository.execute(() -> {
            try {
                if ("ADMIN".equals(user.role) && repository.userDao().countAdmins() <= 1) {
                    throw new IllegalStateException("At least one administrator account must remain.");
                }
                repository.userDao().delete(user);
                runOnUiThread(() -> {
                    message.setText("Removed account " + user.username + ".");
                    refreshUsers();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> message.setText("Account removal failed: " + safeMessage(exception)));
            }
        });
    }

    private String value(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString();
    }

    private String safeMessage(Exception exception) {
        return TextUtils.isEmpty(exception.getMessage())
                ? "database operation failed" : exception.getMessage();
    }
}
