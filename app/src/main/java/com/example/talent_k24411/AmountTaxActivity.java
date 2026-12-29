package com.example.talent_k24411;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class AmountTaxActivity extends AppCompatActivity {
    // Mức giảm trừ gia cảnh năm 2026 (triệu đồng/tháng) - Nghị quyết 110/2025/UBTVQH15
    private static final double PERSONAL_DEDUCTION = 15.5;
    private static final double DEPENDENT_DEDUCTION = 6.2;

    // Tỷ lệ đóng bảo hiểm bắt buộc của người lao động (tổng 10.5%)
    private static final double BHXH_RATE = 0.08;
    private static final double BHYT_RATE = 0.015;
    private static final double BHTN_RATE = 0.01;

    // Trần đóng bảo hiểm từ 01/07/2026 (triệu đồng/tháng):
    // - BHXH/BHYT: 20 x lương cơ sở 2.53 triệu (Nghị định 161/2026/NĐ-CP) = 50.6 triệu
    // - BHTN (Vùng I): 20 x lương tối thiểu vùng I 5.31 triệu (Nghị định 293/2025/NĐ-CP) = 106.2 triệu
    private static final double BHXH_BHYT_CAP = 50.6;
    private static final double BHTN_REGION_1_CAP = 106.2;

    private final DecimalFormat df = new DecimalFormat("#,##0.##");

    EditText edtSalary;
    EditText edtDependents;
    TextView txtNetSalary;
    TextView txtAmountText;
    TextView txtBreakdown;
    Button btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        addViews();
        addEvents();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addEvents() {
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processCloseActivity();
            }
        });
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(getResources().getText(R.string.str_ask_for_close));
        builder.setPositiveButton(R.string.str_say_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                finish();
            }
        });
        builder.setNegativeButton(R.string.str_say_no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        AlertDialog dialog = builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void addViews() {
        edtSalary = findViewById(R.id.edtSalary);
        edtDependents = findViewById(R.id.edtDependents);
        txtNetSalary = findViewById(R.id.txtNetSalary);
        txtAmountText = findViewById(R.id.txtTaxAmount);
        btnClose=findViewById(R.id.btnClose);
        txtBreakdown = findViewById(R.id.txtBreakdown);
    }

    public void TaxSimple(View view) {
        String raw = edtSalary.getText().toString().trim();
        if (raw.isEmpty()) {
            return;
        }
        int salary = (int) Math.round(Double.parseDouble(raw));
        int tax = getAmountTaxSimple(salary);
        int net = salary - tax;

        txtAmountText.setText(df.format(tax) + " triệu");
        txtNetSalary.setText(df.format(net) + " triệu");
        txtBreakdown.setText(
                "Chế độ: Tax Simple (không trừ gia cảnh & bảo hiểm)\n"
                        + "• Lương Gross: " + df.format(salary) + " triệu\n"
                        + "• Thuế TNCN (5 bậc 2026): " + df.format(tax) + " triệu\n"
                        + "• Thực nhận (Net): " + df.format(net) + " triệu"
        );
    }

    /**
     * Tính thuế TNCN lũy tiến từng phần (đơn vị: triệu đồng/tháng)
     * theo biểu thuế 5 bậc mới nhất năm 2026 của Việt Nam (Luật Thuế TNCN sửa đổi).
     * Không trừ giảm trừ gia cảnh và bảo hiểm.
     */
    int getAmountTaxSimple(int salary) {
        return (int) Math.round(calculateProgressiveTax2026(salary));
    }

    /**
     * Tính thuế TNCN đầy đủ (Tax Full) năm 2026:
     * trừ bảo hiểm bắt buộc (BHXH 8%, BHYT 1.5%, BHTN 1% theo trần 2026)
     * và giảm trừ gia cảnh (bản thân 15.5 triệu + người phụ thuộc 6.2 triệu/người).
     */
    public void TaxFull(View view) {
        String rawSalary = edtSalary.getText().toString().trim();
        if (rawSalary.isEmpty()) {
            return;
        }
        double salary = Double.parseDouble(rawSalary);
        if (salary < 0) {
            salary = 0;
        }

        int dependents = 0;
        String rawDep = edtDependents.getText().toString().trim();
        if (!rawDep.isEmpty()) {
            dependents = Math.max(0, Integer.parseInt(rawDep));
        }

        double bhxhBase = Math.min(salary, BHXH_BHYT_CAP);
        double bhtnBase = Math.min(salary, BHTN_REGION_1_CAP);

        double bhxh = bhxhBase * BHXH_RATE;
        double bhyt = bhxhBase * BHYT_RATE;
        double bhtn = bhtnBase * BHTN_RATE;
        double totalInsurance = bhxh + bhyt + bhtn;

        double depDeduction = dependents * DEPENDENT_DEDUCTION;
        double totalFamilyDeduction = PERSONAL_DEDUCTION + depDeduction;

        double incomeBeforeTax = Math.max(0, salary - totalInsurance);
        double taxableIncome = Math.max(0, incomeBeforeTax - totalFamilyDeduction);

        double tax = calculateProgressiveTax2026(taxableIncome);
        double netSalary = Math.max(0, incomeBeforeTax - tax);

        txtAmountText.setText(df.format(tax) + " triệu");
        txtNetSalary.setText(df.format(netSalary) + " triệu");
        txtBreakdown.setText(
                "Chế độ: Tax Full (Luật Việt Nam 2026)\n"
                        + "• Lương Gross: " + df.format(salary) + " triệu\n"
                        + "• BHXH (8%, trần 50.6): -" + df.format(bhxh) + " triệu\n"
                        + "• BHYT (1.5%, trần 50.6): -" + df.format(bhyt) + " triệu\n"
                        + "• BHTN (1%, trần 106.2 - Vùng I): -" + df.format(bhtn) + " triệu\n"
                        + "• Tổng bảo hiểm: -" + df.format(totalInsurance) + " triệu\n"
                        + "• Thu nhập trước thuế: " + df.format(incomeBeforeTax) + " triệu\n"
                        + "• Giảm trừ bản thân: -" + df.format(PERSONAL_DEDUCTION) + " triệu\n"
                        + "• Giảm trừ phụ thuộc (" + dependents + " × 6.2): -" + df.format(depDeduction) + " triệu\n"
                        + "• Thu nhập tính thuế: " + df.format(taxableIncome) + " triệu\n"
                        + "• Thuế TNCN (5 bậc 2026): -" + df.format(tax) + " triệu\n"
                        + "• Lương thực nhận (Net): " + df.format(netSalary) + " triệu"
        );
    }

    /**
     * Biểu thuế lũy tiến từng phần 5 bậc năm 2026 (đơn vị: triệu đồng/tháng):
     * - Bậc 1: Đến 10 triệu -> 5%
     * - Bậc 2: Trên 10 đến 30 triệu -> 10%
     * - Bậc 3: Trên 30 đến 60 triệu -> 20%
     * - Bậc 4: Trên 60 đến 100 triệu -> 30%
     * - Bậc 5: Trên 100 triệu -> 35%
     */
    private double calculateProgressiveTax2026(double taxableIncome) {
        if (taxableIncome <= 0) {
            return 0;
        }
        if (taxableIncome <= 10) {
            return taxableIncome * 0.05;
        } else if (taxableIncome <= 30) {
            return 10 * 0.05 + (taxableIncome - 10) * 0.10;
        } else if (taxableIncome <= 60) {
            return 10 * 0.05 + 20 * 0.10 + (taxableIncome - 30) * 0.20;
        } else if (taxableIncome <= 100) {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + (taxableIncome - 60) * 0.30;
        } else {
            return 10 * 0.05 + 20 * 0.10 + 30 * 0.20 + 40 * 0.30 + (taxableIncome - 100) * 0.35;
        }
    }
}
