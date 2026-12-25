package com.packseals.jewelryrfid.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "app_users")
public class AppUser {
    @PrimaryKey
    @NonNull
    public String username = "";
    @NonNull
    public String passwordSalt = "";
    @NonNull
    public String passwordHash = "";
    @NonNull
    public String role = "STAFF";
}
