package com.figuretimer.app;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.content.ContextCompat;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import org.json.JSONObject;

@CapacitorPlugin(
    name = "Figure",
    permissions = {
        @Permission(strings = {Manifest.permission.RECORD_AUDIO}, alias = "mic"),
        @Permission(strings = {Manifest.permission.POST_NOTIFICATIONS}, alias = "notif")
    }
)
public class FigurePlugin extends Plugin {
    static FigurePlugin inst;
    static volatile boolean visible = false;

    @Override public void load() { inst = this; }
    @Override protected void handleOnResume() { visible = true; }
    @Override protected void handleOnPause() { visible = false; }

    static JSObject state(Context x) {
        JSObject o = new JSObject();
        o.put("s", Model.get(x, "s").toString());
        o.put("c", Model.get(x, "c").toString());
        o.put("day", Model.sp(x).getString("day", ""));
        o.put("v", Model.sp(x).getBoolean("voice", false));
        return o;
    }

    static void emit(Context x) {
        if (inst != null) inst.notifyListeners("state", state(x), true);
    }

    static void startSvc(Context x) {
        Intent i = new Intent(x, TimerService.class).setAction("sync");
        try {
            if (Model.active(Model.get(x, "s"))) ContextCompat.startForegroundService(x, i);
            else x.stopService(i);
        } catch (Exception e) { /* app em segundo plano sem permissão para iniciar */ }
    }

    @PluginMethod public void sync(PluginCall call) {
        Context x = getContext();
        try {
            Model.put(x, "s", new JSONObject(call.getString("s", "{}")));
            Model.put(x, "c", new JSONObject(call.getString("c", "{}")));
            Model.sp(x).edit().putString("day", call.getString("day", "")).apply();
        } catch (Exception e) { call.reject("estado inválido"); return; }
        startSvc(x);
        call.resolve();
    }

    @PluginMethod public void getState(PluginCall call) { call.resolve(state(getContext())); }

    @PluginMethod public void openLock(PluginCall call) {
        Intent i = new Intent(getContext(), LockActivity.class);
        getActivity().startActivity(i);
        call.resolve();
    }

    @PluginMethod public void voice(PluginCall call) {
        Model.sp(getContext()).edit().putBoolean("voice", call.getBoolean("on", false)).apply();
        startSvc(getContext());
        call.resolve();
    }

    @PluginMethod public void perms(PluginCall call) {
        requestPermissionForAliases(new String[]{"mic", "notif"}, call, "permsDone");
    }

    @PermissionCallback private void permsDone(PluginCall call) {
        JSObject o = new JSObject();
        o.put("mic", getPermissionState("mic") == PermissionState.GRANTED);
        o.put("notif", getPermissionState("notif") == PermissionState.GRANTED);
        call.resolve(o);
    }

    @PluginMethod public void autoLock(PluginCall call) {
        Context x = getContext();
        boolean on = call.getBoolean("on", true), ok = true;
        Model.sp(x).edit().putBoolean("autolock", on).apply();
        if (on && Build.VERSION.SDK_INT >= 34) {
            NotificationManager nm = x.getSystemService(NotificationManager.class);
            if (!nm.canUseFullScreenIntent()) {
                ok = false;
                try {
                    x.startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:" + x.getPackageName())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (Exception e) { /* tela indisponível neste aparelho */ }
            }
        }
        JSObject o = new JSObject();
        o.put("ok", ok);
        call.resolve(o);
    }
}
