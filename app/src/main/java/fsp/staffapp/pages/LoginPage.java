package fsp.staffapp.pages;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import fsp.staffapp.R;
import fsp.staffapp.network.ApiClient;
import fsp.staffapp.network.StaffLoginApi;

public class LoginPage extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;
    private Button loginBtn;
    private TextView loginMessageException;

    static StaffLoginApi staffLogin = ApiClient::postStaffLogin;

    @Override
    protected void onCreate(Bundle instance) {
        super.onCreate(instance);
        setContentView(R.layout.activity_login);

        // Connect the layout elements
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginButton);
        loginMessageException = findViewById(R.id.loginMessage);

        loginBtn.setOnClickListener(view -> staffLogin());
    }

    private void staffLogin() {

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        // Check that both fields have been filled in
        if (email.isEmpty() || password.isEmpty()) {
            loginMessageException.setText(R.string.login_error);
            return;
        }

        loginBtn.setEnabled(false);

        // Send the login details to the backend
        staffLogin.postStaffLogin(email, password, new ApiClient.ApiCallback() {

            @Override
            public void onSuccess(String response) {

                // Open the main menu after a successful login
                Intent intent = new Intent(LoginPage.this, MainMenuPage.class);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {

                // Display an error and allow another attempt
                loginMessageException.setText(R.string.login_error);
                loginBtn.setEnabled(true);
            }
        });
    }
}