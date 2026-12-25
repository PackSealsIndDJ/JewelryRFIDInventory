package com.packseals.jewelryrfid.util;

import android.content.Context;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public final class UserSession {
    private UserSession() {}

    public static boolean isAdmin(Context context) {
        return "ADMIN".equals(context.getSharedPreferences("session", Context.MODE_PRIVATE)
                .getString("role", "STAFF"));
    }

    public static boolean requireAdmin(AppCompatActivity activity) {
        if (isAdmin(activity)) {
            return true;
        }
        Toast.makeText(activity, "Administrator access is required.", Toast.LENGTH_SHORT).show();
        activity.finish();
        return false;
    }
}
