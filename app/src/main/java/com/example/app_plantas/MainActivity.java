package com.example.app_plantas;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener mAuthListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Configurar la Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Configurar el DrawerLayout y NavigationView
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Sincronizar el botón de hamburguesa con el DrawerLayout
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.nav_open, R.string.nav_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Configurar los botones del contenido principal
        setupButtons();

        // --- Listener para cambios de sesión (LA SOLUCIÓN CORRECTA) ---
        mAuthListener = firebaseAuth -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();
            if (user != null) {
                // El usuario ha iniciado sesión, actualizamos la UI.
                updateUI(user);
            } else {
                // El usuario ha cerrado sesión o nunca inició. Vamos a Login.
                goToLoginActivity();
            }
        };

        // Manejar el botón de retroceso para cerrar el drawer si está abierto
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Si el drawer está cerrado, permite que el sistema maneje el botón de retroceso
                    if (isTaskRoot()) {
                        finish();
                    } else {
                        setEnabled(false);
                        getOnBackPressedDispatcher().onBackPressed();
                    }
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Empezamos a escuchar los cambios de estado de la sesión.
        mAuth.addAuthStateListener(mAuthListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Dejamos de escuchar para evitar fugas de memoria.
        if (mAuthListener != null) {
            mAuth.removeAuthStateListener(mAuthListener);
        }
    }

    private void setupButtons() {
        Button btnMisPlantas = findViewById(R.id.btnMisPlantas);
        Button btnEstadisticas = findViewById(R.id.btnEstadisticas);
        Button btnSensores = findViewById(R.id.btnSensores);
        Button btnLogout = findViewById(R.id.btnLogout);

        if(btnMisPlantas != null) btnMisPlantas.setOnClickListener(v -> Toast.makeText(this, R.string.toast_mis_plantas, Toast.LENGTH_SHORT).show());
        if(btnEstadisticas != null) btnEstadisticas.setOnClickListener(v -> Toast.makeText(this, R.string.toast_estadisticas, Toast.LENGTH_SHORT).show());
        if(btnSensores != null) btnSensores.setOnClickListener(v -> Toast.makeText(this, R.string.toast_sensores, Toast.LENGTH_SHORT).show());
        if(btnLogout != null) btnLogout.setOnClickListener(v -> signOut());
    }

    private void updateUI(FirebaseUser user) {
        if (user == null) return;

        // Actualizar el mensaje de bienvenida
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        if (tvWelcome != null) {
            tvWelcome.setText("¡Hola, " + user.getEmail() + "!");
        }

        // Actualizar el header del NavigationView
        NavigationView navigationView = findViewById(R.id.nav_view);
        if (navigationView == null) return;
        
        View headerView = navigationView.getHeaderView(0);
        TextView tvHeaderName = headerView.findViewById(R.id.tvName);
        TextView tvHeaderEmail = headerView.findViewById(R.id.tvSubtitle);

        if (tvHeaderName != null) {
            tvHeaderName.setText("Bienvenido(a)");
        }
        if (tvHeaderEmail != null) {
            tvHeaderEmail.setText(user.getEmail());
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            Toast.makeText(this, "Ir a Mis Plantas", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_profile) {
            Toast.makeText(this, "Ir a Estadísticas", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_sensors) {
            Toast.makeText(this, "Ir a Sensores", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_logout) {
            signOut();
        }

        // Cerrar el drawer después de la selección
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void signOut() {
        mAuth.signOut();
        // El AuthStateListener se encargará de la redirección.
    }

    private void goToLoginActivity() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
