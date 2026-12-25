package br.rota.app;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.widget.*;
import java.util.UUID;

public class MainActivity extends Activity {
    private EditText banco, pagina;
    private TextView status;
    private SharedPreferences p;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = getSharedPreferences("rota", MODE_PRIVATE);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 60, 40, 40);
        banco = campo(l, "URL do Firebase", "banco");
        pagina = campo(l, "URL da página do mapa", "pagina");
        botao(l, "Iniciar rastreio", () -> iniciar());
        botao(l, "Parar", () -> {
            p.edit().putBoolean("ligado", false).apply();
            stopService(new Intent(this, RastreioService.class));
            status.setText("Rastreio parado");
        });
        botao(l, "Compartilhar link", () -> compartilhar());
        status = new TextView(this);
        status.setText("Quem tiver o link vê o percurso. Envie só a quem você confia.");
        l.addView(status);
        setContentView(l);
    }

    private EditText campo(LinearLayout l, String dica, String chave) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setSingleLine();
        e.setText(p.getString(chave, ""));
        l.addView(e);
        return e;
    }

    private void botao(LinearLayout l, String texto, Runnable acao) {
        Button x = new Button(this);
        x.setText(texto);
        x.setOnClickListener(v -> acao.run());
        l.addView(x);
    }

    private boolean salvar() {
        String b = banco.getText().toString().trim().replaceAll("/+$", "");
        String pg = pagina.getText().toString().trim();
        if (!b.startsWith("https://") || !pg.startsWith("https://")) {
            status.setText("Preencha as duas URLs começando com https://");
            return false;
        }
        p.edit().putString("banco", b).putString("pagina", pg).apply();
        return true;
    }

    private void iniciar() {
        if (!salvar()) return;
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            String[] pedidos = Build.VERSION.SDK_INT >= 33
                ? new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS}
                : new String[]{Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION};
            requestPermissions(pedidos, 1);
            status.setText("Permita a localização precisa e toque em Iniciar de novo");
            return;
        }
        // Cada início cria um percurso novo, com um link novo
        p.edit().putString("id", UUID.randomUUID().toString().replace("-", "")).putBoolean("ligado", true).apply();
        stopService(new Intent(this, RastreioService.class));
        startForegroundService(new Intent(this, RastreioService.class));
        status.setText("Rastreando. Agora toque em Compartilhar link");
    }

    private void compartilhar() {
        if (!salvar()) return;
        String id = p.getString("id", null);
        if (id == null) { status.setText("Inicie o rastreio primeiro"); return; }
        String link = p.getString("pagina", "") + "#id=" + id + "&db=" + Uri.encode(p.getString("banco", ""));
        Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, link);
        startActivity(Intent.createChooser(i, "Enviar link"));
    }
}
