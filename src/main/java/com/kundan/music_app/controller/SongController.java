package com.kundan.music_app.controller;

import com.kundan.music_app.response.SongResponseDto;
import com.kundan.music_app.services.service.SongService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @GetMapping("")
    public ResponseEntity<List<SongResponseDto>> getAllSongsHandler(){
        return ResponseEntity.ok(songService.getAllSongs());
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadSong(@RequestParam("file")MultipartFile file,
                                        @RequestParam("title") String title,
                                        @RequestParam("description")String description,
                                        @RequestParam("singerName")String singerName,
                                        Principal principal)throws IOException {
        String userEmail = principal.getName();

        return ResponseEntity.ok(songService.uploadSong(file,title,description,singerName,userEmail));
    }
    @PutMapping("/{songId}")
    public ResponseEntity<?> EditSong(
            @PathVariable String songId,
            @RequestParam(value = "file",required = false)MultipartFile file,
            @RequestParam(value = "title",required = false) String title,
            @RequestParam(value = "description",required = false)String description,
            @RequestParam(value = "singerName",required = false)String singerName,
            Principal principal)throws IOException {
        String userEmail = principal.getName();

        return ResponseEntity.ok(songService.EditSong(songId,file,title,description,singerName,userEmail));
    }

    @DeleteMapping("/{songId}")
    public ResponseEntity<String> deleteSongHandler(@PathVariable String songId)throws IOException{
        return ResponseEntity.ok(songService.deleteSong(songId));
    }

}
