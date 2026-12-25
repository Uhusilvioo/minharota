package br.rota.app;

import android.app.*;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.location.*;
import android.os.*;
import java.io.OutputStream;
import java.net.*;
import java.util.concurrent.*;

public class RastreioService extends Service implements LocationListener {
    private final ScheduledExecutorService rede = Executors.newSingleThreadScheduledExecutor();
    private final ConcurrentLinkedQueue<String[]> fila = new ConcurrentLinkedQueue<>();
    private LocationManager lm;
    private String base;

    @Override public int onStartCommand(Intent i, int flags, int startId) {
        SharedPreferences p = getSharedPreferences("rota", MODE_PRIVATE);
        base = p.getString("banco", "") + "/rotas/" + p.getString("id", "") + "/pontos/";
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("r", "Rastreio", NotificationManager.IMPORTANCE_LOW));
        PendingIntent abrir = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, "r")
            .setContentTitle("Serviço do sistema em execução")
            .setContentText("Toque para abrir")
            .setSmallIcon(android.R.drawable.sym_def_app_icon)
            .setContentIntent(abrir).setOngoing(true).build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        else startForeground(1, n);
        lm = getSystemService(LocationManager.class);
        try {
            // a cada 10 s, se andou pelo menos 10 m
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 10000, 10, this, Looper.getMainLooper());
        } catch (SecurityException e) { stopSelf(); }
        rede.scheduleWithFixedDelay(this::enviar, 5, 10, TimeUnit.SECONDS);
        return START_NOT_STICKY;
    }

    @Override public void onLocationChanged(Location l) {
        String json = "{\"lat\":" + l.getLatitude() + ",\"lng\":" + l.getLongitude() + ",\"t\":" + l.getTime() + "}";
        fila.add(new String[]{String.valueOf(l.getTime()), json});
    }

    // Sem internet, os pontos ficam na fila e são enviados depois
    private void enviar() {
        String[] item;
        while ((item = fila.peek()) != null) {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(base + item[0] + ".json").openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                c.setRequestMethod("PUT");
                c.setDoOutput(true);
                try (OutputStream o = c.getOutputStream()) { o.write(item[1].getBytes("UTF-8")); }
                int codigo = c.getResponseCode();
                c.disconnect();
                if (codigo >= 300) return;
                fila.poll();
            } catch (Exception e) { return; }
        }
    }

    @Override public void onDestroy() {
        if (lm != null) lm.removeUpdates(this);
        rede.execute(this::enviar);
        rede.shutdown();
    }
    @Override public void onProviderEnabled(String s) {}
    @Override public void onProviderDisabled(String s) {}
    @Override public void onStatusChanged(String s, int i, Bundle b) {}
    @Override public IBinder onBind(Intent i) { return null; }
}
