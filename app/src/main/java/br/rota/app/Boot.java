package br.rota.app;

import android.content.*;

public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) return;
        SharedPreferences p = c.getSharedPreferences("rota", Context.MODE_PRIVATE);
        // só reinicia sozinho se o rastreio já tinha sido ligado antes pelo celular
        if (p.getBoolean("ligado", false)) {
            c.startForegroundService(new Intent(c, RastreioService.class));
        }
    }
}
