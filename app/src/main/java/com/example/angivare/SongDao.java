package com.example.angivare;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SongDao {
    @Insert
    void insert(Song song);

    @Query("SELECT * FROM PlayHistory ORDER BY timestamp DESC")
    List<Song> getAllListenedSongs();

    @Delete
    void delete(Song song);

    @Query("DELETE FROM PlayHistory")
    void deleteAll();
}
