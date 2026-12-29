package com.example.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CalculatorActivity extends AppCompatActivity {

    private static final String ERR_DIV_ZERO = "Cannot divide by 0";
    private static final String ERR_INVALID = "Invalid input";

    private TextView txtformula;
    private TextView txtExpression;
    private TextView txtMemoryBadge;
    private TextView txtMC, txtMR, txtMPlus, txtMMinus, txtMS, txtM;

    private String currentInput = "0";
    private double firstOperand = 0;
    private double lastSecondOperand = 0;
    private String pendingOperator = "";
    private String lastOperator = "";
    private boolean isNewInput = true;
    private boolean justEvaluated = false;
    private boolean isError = false;

    private double memoryValue = 0;
    private boolean hasMemory = false;

    private final DecimalFormat scientificFormat;

    public CalculatorActivity() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        scientificFormat = new DecimalFormat("0.######E0", symbols);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(
                    systemBars.left + dpToPx(12),
                    systemBars.top + dpToPx(8),
                    systemBars.right + dpToPx(12),
                    systemBars.bottom + dpToPx(12)
            );
            return insets;
        });
        addViews();
        addEvents();
        updateMemoryUI();
        updateDisplay();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void addViews() {
        txtformula = findViewById(R.id.txtformula);
        txtExpression = findViewById(R.id.txtExpression);
        txtMemoryBadge = findViewById(R.id.txtMemoryBadge);

        txtMC = findViewById(R.id.txtMC);
        txtMR = findViewById(R.id.txtMR);
        txtMPlus = findViewById(R.id.txtMPlus);
        txtMMinus = findViewById(R.id.txtMMinus);
        txtMS = findViewById(R.id.txtMS);
        txtM = findViewById(R.id.txtM);
    }

    private void addEvents() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Operators
        findViewById(R.id.btnPlus).setOnClickListener(v -> onOperatorPressed("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> onOperatorPressed("−"));
        findViewById(R.id.btnMul).setOnClickListener(v -> onOperatorPressed("×"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> onOperatorPressed("÷"));

        // Special & Unary functions
        findViewById(R.id.btnEqual).setOnClickListener(v -> onEqualPressed());
        findViewById(R.id.btnDecimal).setOnClickListener(v -> onDecimalPressed());
        findViewById(R.id.btnSign).setOnClickListener(v -> onSignPressed());
        findViewById(R.id.btnCE).setOnClickListener(v -> onClearEntry());
        findViewById(R.id.btnPercent).setOnClickListener(v -> onPercentPressed());
        findViewById(R.id.btn1x).setOnClickListener(v -> onReciprocalPressed());
        findViewById(R.id.btnx2).setOnClickListener(v -> onSquarePressed());
        findViewById(R.id.btnsqrt).setOnClickListener(v -> onSqrtPressed());

        // Memory functions
        txtMC.setOnClickListener(v -> onMemoryClear());
        txtMR.setOnClickListener(v -> onMemoryRecall());
        txtMPlus.setOnClickListener(v -> onMemoryAdd());
        txtMMinus.setOnClickListener(v -> onMemorySubtract());
        txtMS.setOnClickListener(v -> onMemoryStore());
        txtM.setOnClickListener(v -> onMemoryShow());
    }

    /** Called by digit buttons (0-9) via android:onClick="inputData". */
    public void inputData(View view) {
        if (isError) {
            resetAll();
        }
        String digit = ((Button) view).getText().toString();
        if (justEvaluated) {
            txtExpression.setText("");
            justEvaluated = false;
            pendingOperator = "";
        }
        if (isNewInput || "0".equals(currentInput)) {
            currentInput = digit;
            isNewInput = false;
        } else if (currentInput.length() < 15) {
            currentInput = currentInput + digit;
        }
        updateDisplay();
    }

    /** Called by C button via android:onClick="clearData". */
    public void clearData(View view) {
        resetAll();
        updateDisplay();
    }

    /** Called by Backspace button via android:onClick="backDel". */
    public void backDel(View view) {
        if (isError) {
            resetAll();
            updateDisplay();
            return;
        }
        if (justEvaluated) {
            txtExpression.setText("");
            return;
        }
        if (isNewInput) {
            return;
        }
        if (currentInput.length() > 1) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if ("-".equals(currentInput) || "-0".equals(currentInput)) {
                currentInput = "0";
            }
        } else {
            currentInput = "0";
        }
        updateDisplay();
    }

    private void onClearEntry() {
        if (isError || justEvaluated) {
            resetAll();
        } else {
            currentInput = "0";
            isNewInput = false;
        }
        updateDisplay();
    }

    private void onDecimalPressed() {
        if (isError) {
            resetAll();
        }
        if (justEvaluated) {
            txtExpression.setText("");
            justEvaluated = false;
            pendingOperator = "";
        }
        if (isNewInput) {
            currentInput = "0.";
            isNewInput = false;
        } else if (!currentInput.contains(".")) {
            currentInput = currentInput + ".";
        }
        updateDisplay();
    }

    private void onSignPressed() {
        if (isError) {
            return;
        }
        double value = parseCurrent();
        if (value == 0) {
            return;
        }
        currentInput = formatNumber(-value);
        isNewInput = false;
        updateDisplay();
    }

    private void onOperatorPressed(String op) {
        if (isError) {
            return;
        }
        double currentVal = parseCurrent();
        if (!pendingOperator.isEmpty() && !isNewInput && !justEvaluated) {
            Double result = calculate(firstOperand, currentVal, pendingOperator);
            if (result == null) {
                showError(ERR_DIV_ZERO);
                return;
            }
            firstOperand = result;
            currentInput = formatNumber(result);
            updateDisplay();
        } else {
            firstOperand = currentVal;
        }
        pendingOperator = op;
        isNewInput = true;
        justEvaluated = false;
        txtExpression.setText(formatNumber(firstOperand) + " " + pendingOperator);
    }

    private void onEqualPressed() {
        if (isError) {
            resetAll();
            updateDisplay();
            return;
        }
        if (!pendingOperator.isEmpty()) {
            double second = parseCurrent();
            Double result = calculate(firstOperand, second, pendingOperator);
            if (result == null) {
                showError(ERR_DIV_ZERO);
                return;
            }
            txtExpression.setText(
                    formatNumber(firstOperand) + " " + pendingOperator + " " + formatNumber(second) + " ="
            );
            lastOperator = pendingOperator;
            lastSecondOperand = second;
            firstOperand = result;
            currentInput = formatNumber(result);
            pendingOperator = "";
            isNewInput = true;
            justEvaluated = true;
            updateDisplay();
        } else if (justEvaluated && !lastOperator.isEmpty()) {
            double current = parseCurrent();
            Double result = calculate(current, lastSecondOperand, lastOperator);
            if (result == null) {
                showError(ERR_DIV_ZERO);
                return;
            }
            txtExpression.setText(
                    formatNumber(current) + " " + lastOperator + " " + formatNumber(lastSecondOperand) + " ="
            );
            firstOperand = result;
            currentInput = formatNumber(result);
            isNewInput = true;
            updateDisplay();
        }
    }

    private void onPercentPressed() {
        if (isError) {
            return;
        }
        double currentVal = parseCurrent();
        double percentVal;
        if (!pendingOperator.isEmpty() && ("+".equals(pendingOperator) || "−".equals(pendingOperator))) {
            percentVal = firstOperand * currentVal / 100.0;
        } else {
            percentVal = currentVal / 100.0;
        }
        currentInput = formatNumber(percentVal);
        if (pendingOperator.isEmpty()) {
            txtExpression.setText(formatNumber(percentVal));
        } else {
            txtExpression.setText(formatNumber(firstOperand) + " " + pendingOperator + " " + formatNumber(percentVal));
        }
        isNewInput = true;
        updateDisplay();
    }

    private void onReciprocalPressed() {
        if (isError) {
            return;
        }
        double value = parseCurrent();
        if (value == 0) {
            showError(ERR_DIV_ZERO);
            return;
        }
        double result = 1.0 / value;
        txtExpression.setText("1 / (" + formatNumber(value) + ")");
        currentInput = formatNumber(result);
        isNewInput = true;
        justEvaluated = true;
        updateDisplay();
    }

    private void onSquarePressed() {
        if (isError) {
            return;
        }
        double value = parseCurrent();
        double result = value * value;
        if (Double.isInfinite(result) || Double.isNaN(result)) {
            showError(ERR_INVALID);
            return;
        }
        txtExpression.setText("sqr(" + formatNumber(value) + ")");
        currentInput = formatNumber(result);
        isNewInput = true;
        justEvaluated = true;
        updateDisplay();
    }

    private void onSqrtPressed() {
        if (isError) {
            return;
        }
        double value = parseCurrent();
        if (value < 0) {
            showError(ERR_INVALID);
            return;
        }
        double result = Math.sqrt(value);
        txtExpression.setText("√(" + formatNumber(value) + ")");
        currentInput = formatNumber(result);
        isNewInput = true;
        justEvaluated = true;
        updateDisplay();
    }

    // region Memory functions
    private void onMemoryClear() {
        memoryValue = 0;
        hasMemory = false;
        updateMemoryUI();
        Toast.makeText(this, "Memory cleared", Toast.LENGTH_SHORT).show();
    }

    private void onMemoryRecall() {
        if (!hasMemory) {
            return;
        }
        if (isError) {
            resetAll();
        }
        currentInput = formatNumber(memoryValue);
        isNewInput = true;
        justEvaluated = false;
        updateDisplay();
    }

    private void onMemoryAdd() {
        if (isError) {
            return;
        }
        memoryValue += parseCurrent();
        hasMemory = true;
        isNewInput = true;
        updateMemoryUI();
        Toast.makeText(this, "M = " + formatNumber(memoryValue), Toast.LENGTH_SHORT).show();
    }

    private void onMemorySubtract() {
        if (isError) {
            return;
        }
        memoryValue -= parseCurrent();
        hasMemory = true;
        isNewInput = true;
        updateMemoryUI();
        Toast.makeText(this, "M = " + formatNumber(memoryValue), Toast.LENGTH_SHORT).show();
    }

    private void onMemoryStore() {
        if (isError) {
            return;
        }
        memoryValue = parseCurrent();
        hasMemory = true;
        isNewInput = true;
        updateMemoryUI();
        Toast.makeText(this, "Saved to Memory: " + formatNumber(memoryValue), Toast.LENGTH_SHORT).show();
    }

    private void onMemoryShow() {
        if (!hasMemory) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Memory")
                .setMessage("Stored value: " + formatNumber(memoryValue))
                .setPositiveButton("Recall (MR)", (dialog, which) -> onMemoryRecall())
                .setNegativeButton("Clear (MC)", (dialog, which) -> onMemoryClear())
                .setNeutralButton("Close", null)
                .show();
    }

    private void updateMemoryUI() {
        int activeColor = ContextCompat.getColor(this, R.color.bmi_text_primary);
        int disabledColor = ContextCompat.getColor(this, R.color.calc_memory_disabled);
        int mHighlightColor = ContextCompat.getColor(this, R.color.calc_memory_active);

        txtMC.setEnabled(hasMemory);
        txtMR.setEnabled(hasMemory);
        txtM.setEnabled(hasMemory);

        txtMC.setTextColor(hasMemory ? activeColor : disabledColor);
        txtMR.setTextColor(hasMemory ? activeColor : disabledColor);
        txtM.setTextColor(hasMemory ? mHighlightColor : disabledColor);
        txtMemoryBadge.setVisibility(hasMemory ? View.VISIBLE : View.GONE);
    }
    // endregion

    private Double calculate(double a, double b, String op) {
        switch (op) {
            case "+":
                return a + b;
            case "−":
            case "-":
                return a - b;
            case "×":
            case "X":
            case "*":
                return a * b;
            case "÷":
            case "/":
                if (b == 0) {
                    return null;
                }
                return a / b;
            default:
                return b;
        }
    }

    private double parseCurrent() {
        try {
            return Double.parseDouble(currentInput);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void resetAll() {
        currentInput = "0";
        firstOperand = 0;
        lastSecondOperand = 0;
        pendingOperator = "";
        lastOperator = "";
        isNewInput = true;
        justEvaluated = false;
        isError = false;
        txtExpression.setText("");
    }

    private void showError(String message) {
        isError = true;
        pendingOperator = "";
        isNewInput = true;
        justEvaluated = false;
        txtformula.setText(message);
    }

    private void updateDisplay() {
        if (!isError) {
            txtformula.setText(currentInput);
        }
    }

    private String formatNumber(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return ERR_INVALID;
        }
        if (value == 0.0) {
            return "0";
        }
        double abs = Math.abs(value);
        if (abs >= 1e12 || (abs < 1e-8 && abs > 0)) {
            return scientificFormat.format(value);
        }
        BigDecimal bd = BigDecimal.valueOf(value).stripTrailingZeros();
        return bd.toPlainString();
    }
}
