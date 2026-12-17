package ma.projet.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class DateUtil {

    private DateUtil() {
    }

    /** Convertit une chaîne "dd/MM/yyyy" en Date. */
    public static Date date(String ddMMyyyy) {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        f.setLenient(false);
        try {
            return f.parse(ddMMyyyy);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Date invalide : " + ddMMyyyy, e);
        }
    }

    /** Format court : 14/03/2013 */
    public static String court(Date d) {
        return d == null ? "" : new SimpleDateFormat("dd/MM/yyyy").format(d);
    }

    /** Format long : 14 Mars 2013 */
    public static String longue(Date d) {
        if (d == null) {
            return "";
        }
        String[] p = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH).format(d).split(" ");
        p[1] = Character.toUpperCase(p[1].charAt(0)) + p[1].substring(1);
        return String.join(" ", p);
    }
}
