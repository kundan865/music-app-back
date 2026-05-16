package com.kundan.music_app.mapper;

import com.kundan.music_app.entity.Song;
import com.kundan.music_app.response.SongResponseDto;

import java.util.List;

public class SongMapper {

    public static SongResponseDto toDto(Song song) {
        if (song == null) return null;

        return SongResponseDto.builder()
                .id(song.getId())
                .title(song.getTitle())
                .singerName(song.getSingerName())
                .description(song.getDescription())
                .audioUrl(song.getAudioUrl())
                .userName(
                        song.getUser() != null
                                ? (song.getUser().getFirstName() + " " + song.getUser().getLastName())
                                : "Unknown"
                )
                .userEmail(
                        song.getUser() != null
                                ? song.getUser().getEmail()
                                : null
                )
                .created(song.getCreated())
                .build();
    }

    public static List<SongResponseDto> toDtoList(List<Song> songs) {
        return songs.stream()
                .map(SongMapper::toDto)
                .toList();
    }
}