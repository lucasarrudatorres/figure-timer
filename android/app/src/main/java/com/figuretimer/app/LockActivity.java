package com.figuretimer.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import org.json.JSONObject;

/** Tela exibida sobre o bloqueio, com fundo translúcido sobre o papel de parede. */
public class LockActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private RingView v;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!Model.active(Model.get(LockActivity.this, "s"))) { finish(); return; }
            v.invalidate();
            h.postDelayed(this, 1000);
        }
    };

    @SuppressWarnings("deprecation")
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); }
        else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        v = new RingView(this);
        v.setOnClickListener(x -> finish());
        setContentView(v);
    }

    @Override protected void onResume() { super.onResume(); h.post(tick); }
    @Override protected void onPause() { super.onPause(); h.removeCallbacks(tick); }

    static class RingView extends View {
        private final Context ctx;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        RingView(Context c) { super(c); ctx = c; }

        @Override protected void onDraw(Canvas c) {
            JSONObject s = Model.get(ctx, "s"), k = Model.get(ctx, "c");
            long e = Model.elapsed(s), g = Model.goal(k);
            float w = getWidth(), hh = getHeight(), cx = w / 2, cy = hh / 2, r = Math.min(w, hh) * .34f;
            c.drawColor(0x99000000);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.BUTT);
            p.setStrokeWidth(r * .015f);
            p.setColor(0x33FFFFFF);
            for (int i = 0; i < 60; i++) {
                double a = Math.PI * 2 * i / 60;
                float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                c.drawLine(cx + ca * r * 1.1f, cy + sa * r * 1.1f, cx + ca * r * 1.15f, cy + sa * r * 1.15f, p);
            }
            p.setStrokeWidth(r * .03f);
            c.drawCircle(cx, cy, r, p);
            p.setColor(0xFFB9F5E6);
            p.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), -90, 360f * Math.min(1f, (float) e / Math.max(1, g)), false, p);
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.create("sans-serif-thin", Typeface.NORMAL));
            p.setColor(0xFFEEF1F3);
            p.setTextSize(r * .36f);
            c.drawText(Model.dur(e), cx, cy + r * .12f, p);
            p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            p.setColor(0xFFB9F5E6);
            p.setTextSize(r * .1f);
            p.setLetterSpacing(.15f);
            c.drawText(Model.status(s.optString("mode")).toUpperCase(), cx, cy - r * .3f, p);
            p.setLetterSpacing(0);
            p.setColor(0xFF8B959D);
            p.setTextSize(r * .11f);
            c.drawText("Faltam " + Model.dur(Math.max(0, g - e)), cx, cy + r * .42f, p);
            p.setTextSize(r * .085f);
            c.drawText("Toque para sair", cx, hh - r * .35f, p);
        }
    }
}
