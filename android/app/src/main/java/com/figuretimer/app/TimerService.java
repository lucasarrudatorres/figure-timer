package com.figuretimer.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import androidx.core.content.ContextCompat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

/** Serviço em primeiro plano: notificação permanente, alertas e comandos de voz. */
public class TimerService extends Service {
    static final int ID = 4201;
    static final String CH = "figure-timer", CHA = "figure-lock";
    private static final String[] W = {"quarenta e cinco", "meia hora", "uma hora", "quarenta", "quinze", "sessenta", "trinta", "quatro", "vinte", "cinco", "oito", "nove", "sete", "seis", "tres", "dois", "duas", "dez", "uma", "um"};
    private static final int[] N = {45, 30, 60, 40, 15, 60, 30, 4, 20, 5, 8, 9, 7, 6, 3, 2, 2, 10, 1, 1};

    private final Handler h = new Handler(Looper.getMainLooper());
    private SpeechRecognizer sr;
    private TextToSpeech tts;
    private boolean ttsOk, voice;
    private long lastNote;

    private final BroadcastReceiver off = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            if (Model.sp(c).getBoolean("autolock", false) && Model.active(Model.get(c, "s"))) fullScreen();
        }
    };

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            try { step(); } catch (Exception e) { /* tenta de novo no próximo segundo */ }
            h.postDelayed(this, 1000);
        }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CH, "Cronômetro do turno", NotificationManager.IMPORTANCE_LOW));
        NotificationChannel a = new NotificationChannel(CHA, "Tela de bloqueio", NotificationManager.IMPORTANCE_HIGH);
        a.setSound(null, null);
        nm.createNotificationChannel(a);
        tts = new TextToSpeech(this, st -> {
            if (st == TextToSpeech.SUCCESS) { tts.setLanguage(new Locale("pt", "BR")); ttsOk = true; }
        });
        ContextCompat.registerReceiver(this, off, new IntentFilter(Intent.ACTION_SCREEN_OFF), ContextCompat.RECEIVER_NOT_EXPORTED);
        h.post(tick);
    }

    @Override public int onStartCommand(Intent i, int f, int id) {
        String a = i == null ? null : i.getAction();
        try { if ("cmd".equals(a)) apply(i.getStringExtra("mode"), 0); } catch (Exception e) { /* ignora */ }
        voice = Model.sp(this).getBoolean("voice", false);
        promote(note());
        if (!Model.active(Model.get(this, "s"))) {
            stopForeground(Service.STOP_FOREGROUND_REMOVE);
            stopSelf();
            return START_NOT_STICKY;
        }
        setVoice(voice);
        return START_STICKY;
    }

    @Override public void onDestroy() {
        h.removeCallbacksAndMessages(null);
        try { unregisterReceiver(off); } catch (Exception e) { /* já removido */ }
        if (sr != null) sr.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }

    private void promote(Notification n) {
        boolean mic = voice && checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        int t = 0;
        if (Build.VERSION.SDK_INT >= 34) {
            t = ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE;
            if (mic) t |= ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE;
        } else if (Build.VERSION.SDK_INT >= 30 && mic) {
            t = ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE;
        }
        try {
            if (Build.VERSION.SDK_INT >= 29) startForeground(ID, n, t); else startForeground(ID, n);
        } catch (Exception e) {
            try { startForeground(ID, n); } catch (Exception e2) { /* sem permissão agora */ }
        }
    }

    private PendingIntent pi(String mode, int code) {
        return PendingIntent.getService(this, code, new Intent(this, TimerService.class).setAction("cmd").putExtra("mode", mode),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private Notification note() {
        JSONObject s = Model.get(this, "s"), c = Model.get(this, "c");
        long e = Model.elapsed(s), g = Model.goal(c), left = Math.max(0, g - e);
        boolean rec = Model.rec(s);
        Notification.Builder b = new Notification.Builder(this, CH)
            .setSmallIcon(R.drawable.ic_stat)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setColor(0xFF4FD1B0)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setContentTitle(Model.status(s.optString("mode")) + (rec ? "" : " · " + Model.dur(e)))
            .setContentText("Faltam " + Model.dur(left) + " para a meta")
            .setProgress(100, (int) Math.min(100, e * 100 / Math.max(1, g)), false)
            .setContentIntent(PendingIntent.getActivity(this, 0, getPackageManager().getLaunchIntentForPackage(getPackageName()),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT))
            .addAction(0, "Gravar", pi("record", 1))
            .addAction(0, "Descanso", pi("rest", 2))
            .addAction(0, "Refeição", pi("dinner", 3));
        if (rec) b.setShowWhen(true).setUsesChronometer(true).setWhen(System.currentTimeMillis() - e);
        else b.setShowWhen(false);
        if (Build.VERSION.SDK_INT >= 31) b.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        return b.build();
    }

    private void refresh() {
        lastNote = System.currentTimeMillis();
        getSystemService(NotificationManager.class).notify(ID, note());
    }

    private void fullScreen() {
        PendingIntent p = PendingIntent.getActivity(this, 9, new Intent(this, LockActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(this, CHA)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("Figure Timer")
            .setContentText("Cronômetro ativo")
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(p, true)
            .setAutoCancel(true)
            .setTimeoutAfter(15000)
            .build();
        getSystemService(NotificationManager.class).notify(4202, n);
    }

    private void apply(String mode, int min) throws Exception {
        JSONObject s = Model.get(this, "s");
        if (!Model.active(s)) return;
        if ((mode.equals("record") || mode.equals("cook")) && !s.optBoolean("test") && System.currentTimeMillis() >= Model.limit(s)) { speak("Limite de gravação atingido."); return; }
        Model.change(s, mode);
        s.put("resumeAt", min > 0 ? System.currentTimeMillis() + min * 60000L : 0);
        Model.put(this, "s", s);
        FigurePlugin.emit(this);
        refresh();
    }

    private void step() throws Exception {
        JSONObject s = Model.get(this, "s"), c = Model.get(this, "c");
        if (!Model.active(s)) { stopForeground(Service.STOP_FOREGROUND_REMOVE); stopSelf(); return; }
        long n = System.currentTimeMillis();
        boolean ch = false;
        if (n > Model.limit(s) + 3600000L && !Model.rec(s)) {
            s.put("closed", true);
            Model.put(this, "s", s);
            FigurePlugin.emit(this);
            stopForeground(Service.STOP_FOREGROUND_REMOVE);
            stopSelf();
            return;
        }
        if (!FigurePlugin.visible) {
            String m = s.optString("mode");
            if (m.equals("rest") && s.optLong("resumeAt") > 0 && n >= s.optLong("resumeAt")) {
                long resume = s.optLong("resumeAt");
                s.put("resumeAt", 0); ch = true;
                if (s.optBoolean("test") || n < Model.limit(s)) { Model.change(s, "record"); s.put("since", resume); m = "record"; speak("Descanso terminado. Voltando a gravar."); }
                else speak("Limite de gravação atingido.");
            }
            long e = Model.elapsed(s);
            int hr = (int) (e / 3600000L);
            if (hr > s.optInt("hour")) {
                s.put("hour", hr); ch = true;
                speak(hr >= c.optInt("goal", 6) ? "Meta diária concluída!" : "Você completou " + hr + " horas de gravação.");
            }
            if (Model.rec(s) && !m.equals("cook") && Model.block(s) >= 3600000L && !s.optBoolean("restAlert")) {
                s.put("restAlert", true); ch = true; speak("Hora de descansar.");
            }
            if ((m.equals("rest") || m.equals("dinner")) && !s.optBoolean("restAlert")
                && n - s.optLong("since") >= (m.equals("rest") ? c.optLong("rest", 10) : c.optLong("dinnerMin", 60)) * 60000L) {
                s.put("restAlert", true); ch = true; speak("Intervalo terminado.");
            }
            if (!s.optBoolean("dinnerDone") && !s.optBoolean("mealAlert") && !m.equals("dinner") && n >= Model.meal(c, s)) {
                s.put("mealAlert", true); ch = true; speak("Horário recomendado para a refeição.");
            }
            if (c.optBoolean("cook") && !s.optBoolean("cookDone") && !s.optBoolean("cookAlert") && n >= Model.at(c.optString("cookAt", "18:00"), s)) {
                s.put("cookAlert", true); ch = true; speak("Horário de cozinhar.");
            }
            if (Model.rec(s) && s.optLong("end") > 0 && !s.optBoolean("endAlert") && n >= s.optLong("end") && n < Model.limit(s)) {
                s.put("endAlert", true); ch = true;
                Calendar k = Calendar.getInstance(); k.setTimeInMillis(Model.limit(s));
                int mm = k.get(Calendar.MINUTE);
                speak("Fim do turno. Você pode gravar até as " + k.get(Calendar.HOUR_OF_DAY) + " horas" + (mm > 0 ? " e " + mm + " minutos" : "") + ".");
            }
            if (Model.rec(s) && !s.optBoolean("test") && n >= Model.limit(s)) {
                Model.change(s, "idle"); ch = true; speak("Limite de gravação atingido.");
            }
            if (ch) { Model.put(this, "s", s); FigurePlugin.emit(this); }
        }
        if (ch || n - lastNote >= 30000) refresh();
    }

    private void speak(String m) {
        if (ttsOk) tts.speak(m, TextToSpeech.QUEUE_ADD, null, "f" + System.nanoTime());
    }

    // ---- Voz ----

    private void setVoice(boolean on) {
        boolean ok = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        if (on && ok && sr == null && SpeechRecognizer.isRecognitionAvailable(this)) {
            sr = SpeechRecognizer.createSpeechRecognizer(this);
            sr.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle p) { }
                @Override public void onBeginningOfSpeech() { }
                @Override public void onRmsChanged(float v) { }
                @Override public void onBufferReceived(byte[] b) { }
                @Override public void onEndOfSpeech() { }
                @Override public void onPartialResults(Bundle p) { }
                @Override public void onEvent(int t, Bundle p) { }
                @Override public void onError(int e) {
                    h.postDelayed(() -> listen(), e == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ? 1500 : 600);
                }
                @Override public void onResults(Bundle b) {
                    ArrayList<String> l = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (l != null) for (String t : l) if (cmd(t)) break;
                    h.postDelayed(() -> listen(), 400);
                }
            });
            listen();
        } else if ((!on || !ok) && sr != null) {
            sr.destroy();
            sr = null;
        }
    }

    private void listen() {
        if (sr == null) return;
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
        try { sr.startListening(i); } catch (Exception e) { /* tenta no próximo ciclo */ }
    }

    private int num(String q) {
        Matcher m = Pattern.compile("(\\d+)").matcher(q);
        if (m.find()) return Integer.parseInt(m.group(1));
        for (int i = 0; i < W.length; i++) if (q.contains(W[i])) return N[i];
        return 0;
    }

    private boolean cmd(String raw) {
        String t = Normalizer.normalize(raw.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").replaceAll("[.,!?]", " ");
        Matcher mt = Pattern.compile("\\b(timer|taimer|tiamer)\\b").matcher(t);
        if (!mt.find()) return false;
        String q = t.substring(mt.end()).trim();
        try {
            JSONObject s = Model.get(this, "s"), c = Model.get(this, "c");
            if (!Model.active(s)) { speak("Inicie o turno antes de usar comandos."); return true; }
            if (q.matches(".*(paus|descans|parar).*")) {
                int n = Math.min(120, num(q));
                apply("rest", n);
                speak(n > 0 ? "Descanso de " + n + " minutos iniciado." : "Descanso iniciado.");
            } else if (q.contains("cozinh") && c.optBoolean("cook")) {
                apply("cook", 0); speak("Gravando na cozinha.");
            } else if (q.matches(".*(almoc|jant|refeic|comer).*")) {
                apply("dinner", 0); speak("Horário da refeição iniciado.");
            } else if (q.matches(".*(status|quanto|tempo|situac).*")) {
                long e = Model.elapsed(s), l = Math.max(0, Model.goal(c) - e);
                speak("Gravado " + e / 3600000L + " horas e " + e / 60000L % 60 + " minutos. Faltam " + l / 3600000L + " horas e " + l / 60000L % 60 + " minutos.");
            } else if (q.matches(".*(grav|retom|volt|continu|comec|inici).*")) {
                apply("record", 0); speak("Gravando.");
            } else return false;
        } catch (Exception e) { /* comando ignorado */ }
        return true;
    }
}
