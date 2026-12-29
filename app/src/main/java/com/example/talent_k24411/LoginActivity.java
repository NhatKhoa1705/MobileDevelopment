package com.example.talent_k24411;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "login_prefs";
    private static final String KEY_SAVED_USERNAME = "saved_username";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final int MIN_PASSWORD_LENGTH = 4;

    private View llLoginHeader;
    private MaterialCardView cardLogin;
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private MaterialCheckBox cbRemember;
    private MaterialButton btnLogin;
    private MaterialButton btnClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        restoreSavedUsername();
        setupListeners();
        playEntranceAnimations();
    }

    private void bindViews() {
        llLoginHeader = findViewById(R.id.llLoginHeader);
        cardLogin = findViewById(R.id.cardLogin);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnLogin = findViewById(R.id.btnLogin);
        btnClear = findViewById(R.id.btnClear);
    }

    private void restoreSavedUsername() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean remember = prefs.getBoolean(KEY_REMEMBER_ME, false);
        cbRemember.setChecked(remember);
        if (remember) {
            String savedUser = prefs.getString(KEY_SAVED_USERNAME, "");
            etUsername.setText(savedUser);
        }
    }

    private void setupListeners() {
        clearErrorOnTextChange(etUsername, tilUsername);
        clearErrorOnTextChange(etPassword, tilPassword);

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnClear.setOnClickListener(v -> clearForm());
    }

    private void playEntranceAnimations() {
        DecelerateInterpolator interpolator = new DecelerateInterpolator(1.5f);

        llLoginHeader.setAlpha(0f);
        llLoginHeader.setTranslationY(-36f);
        llLoginHeader.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(450)
                .setInterpolator(interpolator)
                .start();

        cardLogin.setAlpha(0f);
        cardLogin.setTranslationY(48f);
        cardLogin.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(120)
                .setDuration(500)
                .setInterpolator(interpolator)
                .start();
    }

    private void clearErrorOnTextChange(@NonNull TextInputEditText editText,
                                        @NonNull TextInputLayout inputLayout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (inputLayout.getError() != null) {
                    inputLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void attemptLogin() {
        String username = getTrimmedText(etUsername);
        String password = getTrimmedText(etPassword);

        boolean valid = true;
        if (username.isEmpty()) {
            tilUsername.setError(getString(R.string.login_error_empty_username));
            valid = false;
        } else {
            tilUsername.setError(null);
        }

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.login_error_empty_password));
            valid = false;
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            tilPassword.setError(getString(R.string.login_error_short_password));
            valid = false;
        } else {
            tilPassword.setError(null);
        }

        if (!valid) {
            Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
            cardLogin.startAnimation(shake);
            return;
        }

        hideKeyboard();
        saveRememberPreference(username);
        Toast.makeText(this, getString(R.string.login_success_welcome, username), Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void saveRememberPreference(@NonNull String username) {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        boolean remember = cbRemember.isChecked();
        editor.putBoolean(KEY_REMEMBER_ME, remember);
        editor.putString(KEY_SAVED_USERNAME, remember ? username : "");
        editor.apply();
    }

    private void clearForm() {
        etUsername.setText("");
        etPassword.setText("");
        tilUsername.setError(null);
        tilPassword.setError(null);
        etUsername.requestFocus();
    }

    @NonNull
    private String getTrimmedText(@NonNull TextInputEditText editText) {
        CharSequence raw = editText.getText();
        return raw != null ? raw.toString().trim() : "";
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
            currentFocus.clearFocus();
        }
    }
}
