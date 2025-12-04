package com.example.focuslock.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SessionDao {

    @Insert
    long insert(SessionEntity e);

    @Query("SELECT * FROM sessions ORDER BY startAt DESC")
    List<SessionEntity> getAllDesc();

    @Query("SELECT * FROM sessions WHERE dayKey BETWEEN :start AND :end ORDER BY dayKey DESC, startAt DESC")
    List<SessionEntity> getBetweenDays(String start, String end);

    @Query("DELETE FROM sessions")
    int deleteAll();
}
