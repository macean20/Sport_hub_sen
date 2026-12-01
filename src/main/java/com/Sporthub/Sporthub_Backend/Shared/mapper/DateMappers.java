package com.Sporthub.Sporthub_Backend.Shared.mapper;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;


@Component
public class DateMappers {

    public String formatLocalDate(LocalDate date , String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return date.format(formatter);
    }
     public String formatLocalTime(LocalTime time , String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return time.format(formatter);
    
}

}
