package com.example.barber_shop;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.barber_shop.barber.BarberHomeActivity;
import com.example.barber_shop.network.HttpHandler;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class loginActivity extends AppCompatActivity {
    private static final String LOGIN_URL = "http://10.0.2.2/barberA_api/login.php";

    private TextInputLayout tilPhone, tilPassword;
    private TextInputEditText etPhone, etPassword;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        findViewById(R.id.tvCreateAccount).setOnClickListener(view ->
                startActivity(new Intent(loginActivity.this, registryActivity.class)));
        btnLogin.setOnClickListener(view -> login());
    }

    private void login() {
        tilPhone.setError(null);
        tilPassword.setError(null);

        String phone = valueOf(etPhone).trim();
        String password = valueOf(etPassword);
        if (!phone.matches("[0-9]{8}")) {
            tilPhone.setError("Phone number must be exactly 8 digits");
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError("Password must contain at least 6 characters");
            return;
        }

        btnLogin.setEnabled(false);
        Map<String, String> body = new HashMap<>();
        body.put("phone", phone);
        body.put("password", password);

        new Thread(() -> {
            String response = new HttpHandler().makeJsonPostCall(LOGIN_URL, body);
            runOnUiThread(() -> handleLoginResponse(response));
        }).start();
    }

    private void handleLoginResponse(String response) {
        btnLogin.setEnabled(true);
        if (response == null) {
            Toast.makeText(this, "Could not reach the server", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            JSONObject json = new JSONObject(response);
            String message = json.optString("message", "Login failed");
            if (!json.optBoolean("success", false)) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                return;
            }

            JSONObject data = json.optJSONObject("data");
            int userId = data == null ? 0 : data.optInt("id", 0);
            if (userId <= 0) {
                Toast.makeText(this, "Invalid server response", Toast.LENGTH_LONG).show();
                return;
            }

            String fullName = data.optString("full_name");
            SharedPreferences preferences = getSharedPreferences("barber_session", MODE_PRIVATE);
            preferences.edit()
                    .putInt("user_id", userId)
                    .putString("full_name", fullName)
                    .apply();

            Intent intent = new Intent(this, BarberHomeActivity.class);
            intent.putExtra("full_name", fullName);
            startActivity(intent);
            finish();
        } catch (Exception ignored) {
            Toast.makeText(this, "Invalid server response", Toast.LENGTH_LONG).show();
        }
    }

    private String valueOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}
