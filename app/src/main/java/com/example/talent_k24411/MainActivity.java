package com.example.talent_k24411;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    enum BmiCategory {
        UNDERWEIGHT(R.string.category_underweight, R.string.advice_underweight,
                R.color.bmi_underweight, R.color.bmi_underweight_bg),
        NORMAL(R.string.category_normal, R.string.advice_normal,
                R.color.bmi_normal, R.color.bmi_normal_bg),
        OVERWEIGHT(R.string.category_overweight, R.string.advice_overweight,
                R.color.bmi_overweight, R.color.bmi_overweight_bg),
        OBESE(R.string.category_obese, R.string.advice_obese,
                R.color.bmi_obese, R.color.bmi_obese_bg);

        @StringRes
        final int labelRes;
        @StringRes
        final int adviceRes;
        @ColorRes
        final int colorRes;
        @ColorRes
        final int bgColorRes;

        BmiCategory(@StringRes int labelRes, @StringRes int adviceRes,
                    @ColorRes int colorRes, @ColorRes int bgColorRes) {
            this.labelRes = labelRes;
            this.adviceRes = adviceRes;
            this.colorRes = colorRes;
            this.bgColorRes = bgColorRes;
        }
    }

    private static final double IMPERIAL_BMI_FACTOR = 703.0;
    private static final double NORMAL_BMI_MIN = 18.5;
    private static final double NORMAL_BMI_MAX = 24.9;
    private static final double SCALE_MIN_BMI = 15.0;
    private static final double SCALE_MAX_BMI = 40.0;

    private MaterialButtonToggleGroup toggleUnit;
    private TextInputLayout tilWeight;
    private TextInputLayout tilHeight;
    private TextInputEditText etWeight;
    private TextInputEditText etHeight;
    private MaterialButton btnCalculate;
    private MaterialButton btnReset;
    private MaterialButton btnAbout;
    private MaterialCardView cardResult;
    private TextView tvBmiValue;
    private TextView tvBmiCategory;
    private TextView tvHealthyRange;
    private TextView tvBmiAdvice;
    private LinearProgressIndicator progressBmi;

    private boolean isMetric = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupListeners();
    }

    private void bindViews() {
        toggleUnit = findViewById(R.id.toggleUnit);
        tilWeight = findViewById(R.id.tilWeight);
        tilHeight = findViewById(R.id.tilHeight);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        btnAbout = findViewById(R.id.btnAbout);
        cardResult = findViewById(R.id.cardResult);
        tvBmiValue = findViewById(R.id.tvBmiValue);
        tvBmiCategory = findViewById(R.id.tvBmiCategory);
        tvHealthyRange = findViewById(R.id.tvHealthyRange);
        tvBmiAdvice = findViewById(R.id.tvBmiAdvice);
        progressBmi = findViewById(R.id.progressBmi);
    }

    private void setupListeners() {
        toggleUnit.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            boolean nextMetric = checkedId == R.id.btnMetric;
            if (nextMetric != isMetric) {
                isMetric = nextMetric;
                updateUnitLabels();
                clearErrors();
                hideResultCard();
            }
        });

        clearErrorOnTextChange(etWeight, tilWeight);
        clearErrorOnTextChange(etHeight, tilHeight);

        etHeight.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                handleCalculate();
                return true;
            }
            return false;
        });

        btnCalculate.setOnClickListener(v -> handleCalculate());
        btnReset.setOnClickListener(v -> resetForm());
        btnAbout.setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
    }

    private void updateUnitLabels() {
        tilWeight.setSuffixText(getString(isMetric ? R.string.suffix_kg : R.string.suffix_lbs));
        tilHeight.setSuffixText(getString(isMetric ? R.string.suffix_cm : R.string.suffix_in));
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

    private void handleCalculate() {
        Double weight = parsePositiveInput(etWeight, tilWeight,
                R.string.error_empty_weight, R.string.error_invalid_weight);
        Double height = parsePositiveInput(etHeight, tilHeight,
                R.string.error_empty_height, R.string.error_invalid_height);

        if (weight == null || height == null) {
            return;
        }

        hideKeyboard();
        double bmi = calculateBmi(weight, height, isMetric);
        renderResult(bmi, height);
    }

    private Double parsePositiveInput(@NonNull TextInputEditText editText,
                                      @NonNull TextInputLayout inputLayout,
                                      @StringRes int emptyErrorRes,
                                      @StringRes int invalidErrorRes) {
        CharSequence raw = editText.getText();
        String text = raw != null ? raw.toString().trim() : "";
        if (text.isEmpty()) {
            inputLayout.setError(getString(emptyErrorRes));
            return null;
        }
        try {
            double value = Double.parseDouble(text);
            if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0.0) {
                inputLayout.setError(getString(invalidErrorRes));
                return null;
            }
            inputLayout.setError(null);
            return value;
        } catch (NumberFormatException e) {
            inputLayout.setError(getString(invalidErrorRes));
            return null;
        }
    }

    private void renderResult(double bmi, double height) {
        BmiCategory category = classifyBmi(bmi);
        int accentColor = ContextCompat.getColor(this, category.colorRes);
        int badgeBgColor = ContextCompat.getColor(this, category.bgColorRes);

        tvBmiValue.setText(String.format(Locale.US, "%.1f", bmi));
        tvBmiCategory.setText(category.labelRes);
        tvBmiCategory.setTextColor(accentColor);
        ViewCompat.setBackgroundTintList(tvBmiCategory, ColorStateList.valueOf(badgeBgColor));

        progressBmi.setIndicatorColor(accentColor);
        progressBmi.setProgress(computeProgress(bmi), true);

        double minHealthyWeight = calculateHealthyWeight(NORMAL_BMI_MIN, height, isMetric);
        double maxHealthyWeight = calculateHealthyWeight(NORMAL_BMI_MAX, height, isMetric);
        int rangeFormatRes = isMetric ? R.string.healthy_range_metric : R.string.healthy_range_imperial;
        tvHealthyRange.setText(String.format(Locale.US, getString(rangeFormatRes),
                height, minHealthyWeight, maxHealthyWeight));

        tvBmiAdvice.setText(category.adviceRes);

        if (cardResult.getVisibility() != View.VISIBLE) {
            cardResult.setAlpha(0f);
            cardResult.setTranslationY(24f);
            cardResult.setVisibility(View.VISIBLE);
            cardResult.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(250)
                    .start();
        }
    }

    private void resetForm() {
        etWeight.setText("");
        etHeight.setText("");
        clearErrors();
        hideResultCard();
        etWeight.requestFocus();
    }

    private void clearErrors() {
        tilWeight.setError(null);
        tilHeight.setError(null);
    }

    private void hideResultCard() {
        cardResult.setVisibility(View.GONE);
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

    static double calculateBmi(double weight, double height, boolean metric) {
        if (weight <= 0.0 || height <= 0.0) {
            throw new IllegalArgumentException("Weight and height must be positive.");
        }
        if (metric) {
            double heightMeters = height / 100.0;
            return weight / (heightMeters * heightMeters);
        }
        return (weight * IMPERIAL_BMI_FACTOR) / (height * height);
    }

    static double calculateHealthyWeight(double targetBmi, double height, boolean metric) {
        if (metric) {
            double heightMeters = height / 100.0;
            return targetBmi * heightMeters * heightMeters;
        }
        return (targetBmi * height * height) / IMPERIAL_BMI_FACTOR;
    }

    @NonNull
    static BmiCategory classifyBmi(double bmi) {
        if (bmi < 18.5) {
            return BmiCategory.UNDERWEIGHT;
        } else if (bmi < 25.0) {
            return BmiCategory.NORMAL;
        } else if (bmi < 30.0) {
            return BmiCategory.OVERWEIGHT;
        } else {
            return BmiCategory.OBESE;
        }
    }

    static int computeProgress(double bmi) {
        double clamped = Math.max(SCALE_MIN_BMI, Math.min(SCALE_MAX_BMI, bmi));
        double fraction = (clamped - SCALE_MIN_BMI) / (SCALE_MAX_BMI - SCALE_MIN_BMI);
        return (int) Math.round(fraction * 100.0);
    }
}
