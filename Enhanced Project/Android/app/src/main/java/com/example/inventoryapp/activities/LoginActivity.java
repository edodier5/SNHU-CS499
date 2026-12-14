package com.example.inventoryapp.activities;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.widget.Button;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.inventoryapp.R;
import com.example.inventoryapp.api.DbApiClient;
import com.example.inventoryapp.models.AuthModel;
import com.example.inventoryapp.models.requests.AccountRegistrationRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class LoginActivity extends AppCompatActivity {
    private Button createAccountButton;
    private Button loginButton;
    private DbApiClient.ApiInterface api;
    private AccountRegistrationRequest request;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        api = DbApiClient.getApiInterface(this);
        request = new AccountRegistrationRequest("","","","","");

        createAccountButton = findViewById(R.id.buttonCreateAccount);
        loginButton = findViewById(R.id.buttonLogin);
    }

    // Use onClick attribute instead of listener to monitor Login Button
    public void onLoginClick(View view){
        EditText usernameField = findViewById(R.id.editTextUsername);
        EditText passwordField = findViewById(R.id.editTextPassword);

        // Validate login credentials and start main activity
        if (loginButton.getText().toString().equals(getString(R.string.login_button))) {
            request.setUsername(usernameField.getText().toString());
            request.setPassword(passwordField.getText().toString());
            api.loginUser(request).enqueue(new Callback<AuthModel>() {
                @Override
                public void onResponse(Call<AuthModel> call, Response<AuthModel> response) {
                    if (response.isSuccessful()) {
                        SharedPreferences prefs = getSharedPreferences( "ApplicationPreferences", MODE_PRIVATE);
                        prefs.edit().putString("token", response.body().getToken()).apply();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        //intent.putExtra("id", currentID);
                        startActivity(intent);
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Incorrect username or password",
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AuthModel> call, Throwable throwable) {
                    Toast.makeText(LoginActivity.this,
                            "Failed to reach application server",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Add user information to db and start main activity
        else {
            EditText nameField = findViewById(R.id.editTextFullName);
            EditText emailField = findViewById(R.id.editTextEmail);
            EditText phoneField = findViewById(R.id.editTextPhone);
            request.setUsername(usernameField.getText().toString());
            request.setPassword(passwordField.getText().toString());
            request.setName(nameField.getText().toString().trim());
            request.setEmail(emailField.getText().toString().trim());
            request.setPhone(phoneField.getText().toString().trim());
            api.registerUser(request).enqueue(new Callback<AuthModel>() {
                @Override
                public void onResponse(Call<AuthModel> call, Response<AuthModel> response) {
                    if (response.isSuccessful()) {
                        SharedPreferences prefs = getSharedPreferences( "ApplicationPreferences", MODE_PRIVATE);
                        prefs.edit().putString("token", response.body().getToken()).apply();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        //intent.putExtra("id", currentID);
                        startActivity(intent);
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Account Creation Failed.",
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AuthModel> call, Throwable throwable) {
                    Toast.makeText(LoginActivity.this,
                            "Failed to reach application Server",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // Use onClick attribute instead of listener to monitor CreateAccount Button
    public void onCreateAccountClick(View view){
        // Enable fields for account information and change button labels
        if (findViewById(R.id.editTextFullName).getVisibility() == View.GONE){
            findViewById(R.id.editTextFullName).setVisibility(View.VISIBLE);
            findViewById(R.id.editTextFullName).setEnabled(true);
            findViewById(R.id.editTextEmail).setVisibility(View.VISIBLE);
            findViewById(R.id.editTextEmail).setEnabled(true);
            findViewById(R.id.editTextPhone).setVisibility(View.VISIBLE);
            findViewById(R.id.editTextPhone).setEnabled(true);
            loginButton.setText(R.string.create_button);
            createAccountButton.setText(R.string.cancel_button);

        }
        // Disable fields for account information and change button labels
        else{
            findViewById(R.id.editTextFullName).setVisibility(View.GONE);
            findViewById(R.id.editTextFullName).setEnabled(false);
            findViewById(R.id.editTextEmail).setVisibility(View.GONE);
            findViewById(R.id.editTextEmail).setEnabled(false);
            findViewById(R.id.editTextPhone).setVisibility(View.GONE);
            findViewById(R.id.editTextPhone).setEnabled(false);
            loginButton.setText(R.string.login_button);
            createAccountButton.setText(R.string.createAccount_button);
        }
    }
}