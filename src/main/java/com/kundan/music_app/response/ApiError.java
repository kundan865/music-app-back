package com.kundan.music_app.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiError {
    HttpStatus status;
    String error;
    String message;
    String path;
}

