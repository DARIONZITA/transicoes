package entidades;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Data {
    
    // Criamos o formatador apenas UMA vez (static)
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static long toEpoch(String ts) {
        try {
            // LocalDate é mais moderno e eficiente que SimpleDateFormat
            LocalDate date = LocalDate.parse(ts, FORMATTER);
            return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (Exception e) {
            return 0; // Tratar erro conforme necessidade
        }
    }
}