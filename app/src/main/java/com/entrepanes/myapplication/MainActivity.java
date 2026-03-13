package com.entrepanes.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * PANTALLA: Splash (MainActivity)
 *
 * Muestra el logo de Entre Panes 2 segundos
 * con animación de fade-in, luego pasa a Home.
 *
 * Esta es la pantalla de entrada de la app
 * (definida como LAUNCHER en AndroidManifest.xml).
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * CUANDO CONECTES LA API:
 *   Aquí puedes hacer el pre-cargado de datos:
 *   - Verificar sesión del usuario
 *   - Cargar configuración del servidor
 *   - Hacer warmup de la conexión
 *   Mientras carga, el splash se mantiene visible.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class MainActivity extends AppCompatActivity {

    // Duración del splash en milisegundos
    private static final int SPLASH_DURATION = 2000;

    // Vistas del layout
    private ImageView ivLogo;
    private TextView tvAppName;
    private TextView tvTagline;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ── Obtener referencias a las vistas ─────
        ivLogo      = findViewById(R.id.iv_logo_splash);
        tvAppName   = findViewById(R.id.tv_app_name_splash);
        tvTagline   = findViewById(R.id.tv_tagline_splash);
        progressBar = findViewById(R.id.progress_splash);

        // ── Animación fade-in del logo ───────────
        animarEntrada();

        // ── MODO LOCAL: ir directo a Home ────────
        // Espera SPLASH_DURATION ms y pasa a HomeActivity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            irAHome();
        }, SPLASH_DURATION);

        // ── CUANDO CONECTES LA API ───────────────
        // Aquí puedes precargar datos antes de ir a Home:
        //
        // ProductRepository.getInstance().getProducts(
        //     new ProductRepository.ProductCallback() {
        //         @Override
        //         public void onSuccess(List<Product> productos) {
        //             // Datos listos, ir a Home
        //             irAHome();
        //         }
        //         @Override
        //         public void onError(String error) {
        //             // Sin conexión: mostrar datos locales igual
        //             irAHome();
        //         }
        //     }
        // );
    }

    /**
     * Animación fade-in: logo aparece gradualmente
     */
    private void animarEntrada() {
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(800);
        fadeIn.setFillAfter(true);

        ivLogo.startAnimation(fadeIn);

        // Texto aparece un poco después del logo
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            AlphaAnimation fadeInText = new AlphaAnimation(0.0f, 1.0f);
            fadeInText.setDuration(600);
            fadeInText.setFillAfter(true);
            tvAppName.startAnimation(fadeInText);
            tvTagline.startAnimation(fadeInText);
        }, 400);
    }

    /**
     * Navegar a HomeActivity y cerrar el Splash.
     * finish() evita que el usuario pueda volver al splash.
     */
    private void irAHome() {
        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
        startActivity(intent);
        finish(); // Cerrar splash para que no vuelva con el botón atrás
    }
}
