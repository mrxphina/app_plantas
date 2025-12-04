package com.example.app_plantas;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword, editTextPasswordConfirm;
    private Button buttonRegister;
    private TextView textViewLogin;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // --- Configuración de la barra de herramientas (Toolbar) ---
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Muestra la flecha de volver
            getSupportActionBar().setTitle("");                    // Sin título
        }

        // Acción de la flecha: volver a la actividad anterior
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // --- Inicialización de Firebase Auth ---
        mAuth = FirebaseAuth.getInstance();

        // --- Vinculación de los componentes del Layout ---
        editTextEmail = findViewById(R.id.etEmailReg);
        editTextPassword = findViewById(R.id.etPassReg);
        editTextPasswordConfirm = findViewById(R.id.etPass2Reg);
        buttonRegister = findViewById(R.id.btnCreateAccount);
        textViewLogin = findViewById(R.id.tvGoLogin);

        // --- Lógica del botón de Registro ---
        buttonRegister.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();
            String confirmPassword = editTextPasswordConfirm.getText().toString().trim();

            if (validateForm(email, password, confirmPassword)) {
                createAccount(email, password);
            }
        });

        // --- Lógica para ir a la pantalla de Login ---
        textViewLogin.setOnClickListener(v -> {
            // Vuelve a LoginActivity
            finish();
        });
    }

    private boolean validateForm(String email, String password, String confirmPassword) {
        if (TextUtils.isEmpty(email)) {
            editTextEmail.setError("El correo es obligatorio.");
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            editTextPassword.setError("La contraseña es obligatoria.");
            return false;
        }

        if (password.length() < 6) {
            editTextPassword.setError("La contraseña debe tener al menos 6 caracteres.");
            return false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            editTextPasswordConfirm.setError("Confirma la contraseña.");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            editTextPasswordConfirm.setError("Las contraseñas no coinciden.");
            return false;
        }

        return true;
    }

    private void createAccount(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Registro exitoso. Ahora, asegúrate de que tenemos el usuario antes de continuar.
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // ¡Éxito! El usuario está creado y la sesión iniciada.
                            Toast.makeText(RegisterActivity.this, "Cuenta creada exitosamente.", Toast.LENGTH_SHORT).show();

                            // Navega a la pantalla principal y limpia el historial.
                            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish(); // Cierra RegisterActivity.
                        } else {
                            // Esto es muy raro, el registro fue exitoso pero no se pudo obtener el usuario.
                            Toast.makeText(RegisterActivity.this, "Error inesperado al iniciar sesión después del registro.", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        // Si el registro falla, muestra un mensaje al usuario.
                        Toast.makeText(RegisterActivity.this, "El registro falló: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
