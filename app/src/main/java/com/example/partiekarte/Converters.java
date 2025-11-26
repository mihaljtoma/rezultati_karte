package com.example.partiekarte;
import androidx.room.TypeConverter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class Converters {

    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @TypeConverter
    public static String fromDate(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
        return dateFormat.format(date);
    }

    @TypeConverter
    public static Date toDate(String dateString) {
        if (dateString == null) {
            return null;
        }
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
            return dateFormat.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    @TypeConverter
    public static String fromStringList(List<String> stringList) {
        StringBuilder stringBuilder = new StringBuilder();
        for (String string : stringList) {
            stringBuilder.append(string).append(",");
        }
        return stringBuilder.toString();
    }

    @TypeConverter
    public static List<String> toStringList(String string) {
        return new ArrayList<>(Arrays.asList(string.split(",")));
    }
}