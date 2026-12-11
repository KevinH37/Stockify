package sv.edu.itca.appcoleccion.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import sv.edu.itca.appcoleccion.MainActivity;
import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvRegisterLink;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);
        
        // Create test user if no users exist
        dbHelper.createTestUserIfNeeded();

        // Initialize views
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        etEmail = emailLayout.findViewById(R.id.emailInput);
        etPassword = passwordLayout.findViewById(R.id.passwordInput);
        btnLogin = findViewById(R.id.loginButton);
        tvRegisterLink = findViewById(R.id.registerLink);
        
        // Set click listeners
        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegisterLink.setOnClickListener(v -> showRegistrationNotAvailable());
        
        // Solo en compilaciones de depuración se precargan las credenciales de prueba
        if (sv.edu.itca.appcoleccion.BuildConfig.DEBUG) {
            etEmail.setText("test@example.com");
            etPassword.setText("password123");
        }
    }

    private void attemptLogin() {
        // Reset errors
        emailLayout.setError(null);
        passwordLayout.setError(null);

        // Get values
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        boolean cancel = false;
        View focusView = null;

        // Validate email
        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.error_field_required));
            focusView = emailLayout;
            cancel = true;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_invalid_email));
            focusView = emailLayout;
            cancel = true;
        }

        // Validate password
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_field_required));
            if (focusView == null) focusView = passwordLayout;
            cancel = true;
        }

        if (cancel) {
            // There was an error, focus the first form field with an error
            focusView.requestFocus();
        } else {
            // Attempt to log in
            if (dbHelper.checkUser(email, password)) {
                // Login successful
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                // Login failed
                passwordLayout.setError(getString(R.string.error_incorrect_credentials));
                etPassword.requestFocus();
            }
        }
    }

    private void showRegistrationNotAvailable() {
        Toast.makeText(this, 
            "El registro de nuevos usuarios no está disponible en este momento", 
            Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
