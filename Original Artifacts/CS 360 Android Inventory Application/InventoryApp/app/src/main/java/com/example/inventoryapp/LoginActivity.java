package com.example.inventoryapp;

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


public class LoginActivity extends AppCompatActivity {
    private Button createAccountButton;
    private Button loginButton;
    private AppDatabase db;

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
        db = new AppDatabase(this);
        createAccountButton = findViewById(R.id.buttonCreateAccount);
        loginButton = findViewById(R.id.buttonLogin);
    }

    // Use onClick attribute instead of listener to monitor Login Button
    public void onLoginClick(View view){
        EditText usernameField = findViewById(R.id.editTextUsername);
        EditText passwordField = findViewById(R.id.editTextPassword);

        // Validate login credentials and start main activity
        if (loginButton.getText().toString().equals(getString(R.string.login_button))) {
            long currentID = db.validateUser(usernameField.getText().toString(), passwordField.getText().toString());

            if (currentID != -1){
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("_id", currentID);
                startActivity(intent);
            }
            else{
                Toast.makeText(this,
                        "Incorrect username or password",
                        Toast.LENGTH_SHORT).show();
            }
        }
        // Add user information to db and start main activity
        else {
            EditText nameField = findViewById(R.id.editTextFullName);
            EditText emailField = findViewById(R.id.editTextEmail);
            EditText phoneField = findViewById(R.id.editTextPhone);
            long currentID = db.addUser(
                    usernameField.getText().toString().trim(),
                    passwordField.getText().toString().trim(),
                    nameField.getText().toString().trim(),
                    emailField.getText().toString().trim(),
                    phoneField.getText().toString().trim());

            if (currentID != -1){
                Toast.makeText(this,
                        "Account Created",
                        Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, MainActivity.class);
                intent.putExtra("_id", currentID);
                startActivity(intent);
            }
            else{
                Toast.makeText(this,
                        "Account Creation Failed",
                        Toast.LENGTH_SHORT).show();
            }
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