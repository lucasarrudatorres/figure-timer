package com.figuretimer.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;
import java.util.Locale;
import org.json.JSONObject;

/** Espelho nativo do estado do turno (mesma lógica do JavaScript). */
final class Model {
    static SharedPreferences sp(Context x) { return x.getSharedPreferences("ft", 0); }

    static JSONObject get(Context x, String k) {
        try { return new JSONObject(sp(x).getString(k, "{}")); } catch (Exception e) { return new JSONObject(); }
    }

    static void put(Context x, String k, JSONObject o) { sp(x).edit().putString(k, o.toString()).apply(); }

    static boolean active(JSONObject s) { return s.has("mode") && !s.optBoolean("closed"); }

    static long at(String hm, JSONObject s) {
        String[] p = hm.split(":");
        Calendar k = Calendar.getInstance();
        if (s.optLong("start") > 0) k.setTimeInMillis(s.optLong("start"));
        k.set(Calendar.HOUR_OF_DAY, Integer.parseInt(p[0]));
        k.set(Calendar.MINUTE, Integer.parseInt(p[1]));
        k.set(Calendar.SECOND, 0);
        k.set(Calendar.MILLISECOND, 0);
        long t = k.getTimeInMillis(), st = s.optLong("start");
        
        return t;
    }

    static long limit(JSONObject s) {
        long l = s.optLong("limit", 0);
        long hard = at(s.optString("shift").equals("manhã") ? "14:00" : "22:40", s);
        return l > 0 ? Math.min(l, hard) : hard;
    }

    static boolean rec(JSONObject s) {
        String m = s.optString("mode");
        return m.equals("record") || m.equals("cook");
    }

    static long run(JSONObject s) {
        long n = System.currentTimeMillis();
        return rec(s) ? Math.max(0, (s.optBoolean("test") ? n : Math.min(n, limit(s))) - s.optLong("since")) : 0;
    }

    static long elapsed(JSONObject s) { return s.optLong("done") + run(s); }
    static long block(JSONObject s) { return s.optLong("block") + (s.optString("mode").equals("record") ? run(s) : 0); }
    static long goal(JSONObject c) { return c.optLong("goal", 6) * 3600000L; }

    static long meal(JSONObject c, JSONObject s) {
        return c.optBoolean("cook")
            ? at(c.optString("cookAt", "18:00"), s) + c.optLong("cookMin", 90) * 60000L
            : at(c.optString("dinnerAt", "19:00"), s);
    }

    static void change(JSONObject s, String mode) throws Exception {
        String m = s.optString("mode");
        if ((mode.equals("record") || mode.equals("cook")) && !s.optBoolean("test") && System.currentTimeMillis() >= limit(s)) return;
        if (m.equals(mode)) return;
        long t = System.currentTimeMillis();
        if (m.equals("rest")) s.put("restMs", s.optLong("restMs") + Math.max(0, t - s.optLong("since")));
        if (m.equals("dinner")) s.put("mealMs", s.optLong("mealMs") + Math.max(0, t - s.optLong("since")));
        if (rec(s)) { long e = elapsed(s), b = block(s); s.put("done", e); s.put("block", b); }
        if (m.equals("dinner")) s.put("dinnerDone", true);
        if (m.equals("cook")) s.put("cookDone", true);
        if (m.equals("rest") || m.equals("dinner") || m.equals("cook")) s.put("block", 0);
        s.put("mode", mode);
        s.put("since", t);
        s.put("restAlert", false);
        s.put("resumeAt", 0);
    }

    static String status(String m) {
        switch (m) {
            case "record": return "Gravando";
            case "cook": return "Gravando na cozinha";
            case "rest": return "Descanso";
            case "dinner": return "Refeição";
            default: return "Pausado";
        }
    }

    static String dur(long ms) {
        long s = Math.max(0, ms / 1000);
        return String.format(Locale.US, "%02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }
}
