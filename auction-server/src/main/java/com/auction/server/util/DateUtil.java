package com.auction.server.util;

import java.time.LocalDateTime; 
import java.time.format.DateTimeFormatter;       
import java.time.format.DateTimeFormatterBuilder; 






















public final class DateUtil {

    private DateUtil() {} 

    











    private static final DateTimeFormatter LENIENT = new DateTimeFormatterBuilder()
            .append(DateTimeFormatter.ISO_LOCAL_DATE)   
            .optionalStart().appendLiteral('T').optionalEnd() 
            .optionalStart().appendLiteral(' ').optionalEnd() 
            .append(DateTimeFormatter.ISO_LOCAL_TIME)   
            .toFormatter();

    








    public static LocalDateTime parse(String text) {
        if (text == null || text.isBlank()) return LocalDateTime.now();
        return LocalDateTime.parse(text.trim(), LENIENT);
    }
}
