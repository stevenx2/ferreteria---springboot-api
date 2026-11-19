package com.johan.ferreteria.problem;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ErrorDetails {

    private LocalDateTime timestamp;

    private String message;

    private int status;


    public ErrorDetails(String message, int status) {
        this.timestamp = LocalDateTime.now();
        this.message = message;
        this.status = status;
    }

}
