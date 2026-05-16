package com.kundan.music_app.repository;

import com.kundan.music_app.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SongRepository extends JpaRepository<Song,String> {
    @Override
    Optional<Song> findById(String songId);
}
