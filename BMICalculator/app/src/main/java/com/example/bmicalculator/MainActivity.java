package com.example.bmicalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editWeight;
    private EditText editHeight;
    private Spinner spinnerWeightUnit;
    private Spinner spinnerHeightUnit;
    private TextView textBmiValue;
    private TextView textBmiCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        editWeight = findViewById(R.id.editWeight);
        editHeight = findViewById(R.id.editHeight);
        spinnerWeightUnit = findViewById(R.id.spinnerWeightUnit);
        spinnerHeightUnit = findViewById(R.id.spinnerHeightUnit);
        textBmiValue = findViewById(R.id.textBmiValue);
        textBmiCategory = findViewById(R.id.textBmiCategory);

        Button buttonCalculate = findViewById(R.id.buttonCalculate);
        Button buttonReset = findViewById(R.id.buttonReset);

        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBMI();
            }
        });

        buttonReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetForm();
            }
        });
    }

    private void calculateBMI() {
        String weightText = editWeight.getText().toString().trim();
        String heightText = editHeight.getText().toString().trim();

        if (weightText.isEmpty()) {
            Toast.makeText(this, "Please enter weight", Toast.LENGTH_SHORT).show();
            editWeight.requestFocus();
            return;
        }

        if (heightText.isEmpty()) {
            Toast.makeText(this, "Please enter height", Toast.LENGTH_SHORT).show();
            editHeight.requestFocus();
            return;
        }

        double weight;
        double height;

        try {
            weight = Double.parseDouble(weightText);
            height = Double.parseDouble(heightText);
        } catch (NumberFormatException exception) {
            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        if (Double.isNaN(weight) || Double.isInfinite(weight)
                || Double.isNaN(height) || Double.isInfinite(height)) {
            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        if (weight <= 0) {
            Toast.makeText(this, "Weight must be greater than zero", Toast.LENGTH_SHORT).show();
            editWeight.requestFocus();
            return;
        }

        if (height <= 0) {
            Toast.makeText(this, "Height must be greater than zero", Toast.LENGTH_SHORT).show();
            editHeight.requestFocus();
            return;
        }

        String weightUnit = spinnerWeightUnit.getSelectedItem().toString();
        String heightUnit = spinnerHeightUnit.getSelectedItem().toString();

        // Convert weight to kilograms.
        if (weightUnit.equals("lbs")) {
            weight = weight * 0.45359237;
        }

        // Convert height to meters.
        if (heightUnit.equals("cm")) {
            height = height / 100;
        } else if (heightUnit.equals("inch")) {
            height = height * 0.0254;
        }

        if (weight < 10 || weight > 500) {
            Toast.makeText(this, "Weight must be between 10 and 500 kg", Toast.LENGTH_SHORT).show();
            editWeight.requestFocus();
            return;
        }

        if (height < 0.5 || height > 2.5) {
            Toast.makeText(this, "Height must be between 0.5 and 2.5 meters", Toast.LENGTH_SHORT).show();
            editHeight.requestFocus();
            return;
        }

        double bmi = weight / (height * height);
        showResult(bmi);
    }

    private void showResult(double bmi) {
        String bmiValue = String.format(Locale.US, "%.2f", bmi);
        textBmiValue.setText(bmiValue);

        String category;
        int categoryColor;

        if (bmi < 18.5) {
            category = "Underweight";
            categoryColor = getResources().getColor(R.color.gothic_underweight, getTheme());
        } else if (bmi < 25) {
            category = "Normal weight";
            categoryColor = getResources().getColor(R.color.gothic_normal, getTheme());
        } else if (bmi < 30) {
            category = "Overweight";
            categoryColor = getResources().getColor(R.color.gothic_overweight, getTheme());
        } else {
            category = "Obesity";
            categoryColor = getResources().getColor(R.color.gothic_obesity, getTheme());
        }

        textBmiCategory.setText(category);
        textBmiCategory.setTextColor(categoryColor);
    }

    private void resetForm() {
        editWeight.setText("");
        editHeight.setText("");
        spinnerWeightUnit.setSelection(0);
        spinnerHeightUnit.setSelection(0);
        textBmiValue.setText(getString(R.string.bmi_value_default));
        textBmiCategory.setText(getString(R.string.bmi_category_default));
        textBmiCategory.setTextColor(getResources().getColor(R.color.gothic_secondary_text, getTheme()));
        editWeight.requestFocus();
    }
}