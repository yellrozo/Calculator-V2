package com.example.calculator;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    private Button buttonAdd, buttonSubtract, buttonDivide, buttonMultiply, buttonClean, buttonPower;
    private Button properties;
    private TextView operation, result;
    private EditText number1, number2;

    // Для сохранения состояния
    private static final String KEY_NUM1 = "num1";
    private static final String KEY_NUM2 = "num2";
    private static final String KEY_OPERATION = "operation";
    private static final String KEY_RESULT = "result";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupClickListeners();

        // Восстановление состояния после поворота
        if (savedInstanceState != null) {
            number1.setText(savedInstanceState.getString(KEY_NUM1, ""));
            number2.setText(savedInstanceState.getString(KEY_NUM2, ""));
            operation.setText(savedInstanceState.getString(KEY_OPERATION, "+"));
            result.setText(savedInstanceState.getString(KEY_RESULT, ""));
        }

        showKeyboard();
        number1.requestFocus();
    }

    // Сохраняем состояние перед поворотом
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_NUM1, number1.getText().toString());
        outState.putString(KEY_NUM2, number2.getText().toString());
        outState.putString(KEY_OPERATION, operation.getText().toString());
        outState.putString(KEY_RESULT, result.getText().toString());
    }

    private void initViews() {
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonSubtract = findViewById(R.id.buttonSubtract);
        buttonClean = findViewById(R.id.buttonClean);
        buttonDivide = findViewById(R.id.buttonDivide);
        buttonMultiply = findViewById(R.id.buttonMultiply);
        buttonPower = findViewById(R.id.buttonPower);
        properties = findViewById(R.id.properties);
        operation = findViewById(R.id.operation);
        result = findViewById(R.id.result);
        number1 = findViewById(R.id.number1);
        number2 = findViewById(R.id.number2);
    }

    private void setupClickListeners() {
        buttonAdd.setOnClickListener(this);
        buttonSubtract.setOnClickListener(this);
        buttonDivide.setOnClickListener(this);
        buttonMultiply.setOnClickListener(this);
        buttonClean.setOnClickListener(this);
        buttonPower.setOnClickListener(this);
        properties.setOnClickListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showKeyboard();
    }

    private void showKeyboard() {
        number1.postDelayed(new Runnable() {
            @Override
            public void run() {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(number1, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        }, 100);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onClick(View v) {
        int viewId = v.getId();

        if (viewId == R.id.properties) {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            startActivity(intent);
            return;
        }

        // Остальной код калькулятора...
        float num1 = 0;
        float num2 = 0;
        float res = 0;

        if (number1.getText().toString().isEmpty() || number2.getText().toString().isEmpty()) {
            result.setText("0");
            if (number1.getText().toString().isEmpty()) {
                number1.requestFocus();
            } else {
                number2.requestFocus();
            }
            return;
        }

        try {
            num1 = Float.parseFloat(number1.getText().toString());
            num2 = Float.parseFloat(number2.getText().toString());
        } catch (NumberFormatException e) {
            result.setText("0");
            number1.requestFocus();
            return;
        }

        if (viewId == R.id.buttonDivide) {
            operation.setText("/");
            if (num2 != 0) {
                res = num1 / num2;
            } else {
                result.setText("Ошибка");
                return;
            }
        } else if (viewId == R.id.buttonMultiply) {
            operation.setText("×");
            res = num1 * num2;
        } else if (viewId == R.id.buttonSubtract) {
            operation.setText("-");
            res = num1 - num2;
        } else if (viewId == R.id.buttonAdd) {
            operation.setText("+");
            res = num1 + num2;
        } else if (viewId == R.id.buttonPower) {
            operation.setText("^");
            res = (float) Math.pow(num1, num2);
        } else if (viewId == R.id.buttonClean) {
            number1.setText("");
            number2.setText("");
            operation.setText("+");
            result.setText("");
            number1.requestFocus();
            return;
        }

        if (res == (long) res) {
            result.setText(String.valueOf((long) res));
        } else {
            String formattedResult = String.format("%.6f", res);
            formattedResult = formattedResult.replaceAll("0*$", "").replaceAll("\\.$", "");
            result.setText(formattedResult);
        }

        number1.requestFocus();
    }
}