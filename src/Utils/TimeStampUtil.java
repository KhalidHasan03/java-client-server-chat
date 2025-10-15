package Utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TimeStampUtil {
    private static final DateTimeFormatter timeFMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static String now() {
        return LocalDateTime.now().format(timeFMT);
    }
}
