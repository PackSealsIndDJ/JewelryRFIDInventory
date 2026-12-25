package com.packseals.jewelryrfid.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface UserDao {
    @Insert
    void insert(AppUser user);

    @Query("SELECT COUNT(*) FROM app_users")
    int countUsers();

    @Query("SELECT * FROM app_users WHERE username = :username LIMIT 1")
    AppUser findByUsername(String username);

    @Query("SELECT * FROM app_users ORDER BY username")
    List<AppUser> getUsers();

    @Query("SELECT COUNT(*) FROM app_users WHERE role = 'ADMIN'")
    int countAdmins();

    @Update
    void update(AppUser user);

    @Delete
    void delete(AppUser user);
}
