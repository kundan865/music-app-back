package com.kundan.music_app.services.service;

import com.kundan.music_app.entity.Song;
import com.kundan.music_app.repository.SongRepository;
import com.kundan.music_app.response.SongResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface SongService {
    String uploadSong(MultipartFile file,String title,String description,
                             String singerName,String userEmail) throws IOException;

    SongResponseDto EditSong(String songId,MultipartFile file,String title,String description,
                             String singerName,String userEmail) throws IOException;

    List<SongResponseDto> getAllSongs();

    String deleteSong(String songId) throws IOException;
}
