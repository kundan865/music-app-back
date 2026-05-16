package com.kundan.music_app.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class SongResponseDto {
    private String id;
    private String title;
    private String singerName;
    private String description;
    private String audioUrl;

    private String userName;
    private String userEmail;

    private LocalDateTime created;
}
