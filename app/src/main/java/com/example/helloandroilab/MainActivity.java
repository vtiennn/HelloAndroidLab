package com.example.helloandroilab;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    TextView textViewDisplay, textViewExpression;
    Button button0, button1, button2, button3, button4, button5, button6, button7, button8, button9;
    Button buttonAdd, buttonSubtract, buttonMutiple, buttonDivide, buttonEqual, buttonDelete;
    Button buttonDecimal, buttonSign, buttonBackspace; // New buttons

    String currentInput = "";
    String firstOperand = "";
    String operator = "";
    StringBuilder expressionBuilder = new StringBuilder();
    boolean errorDisplayed = false;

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

        textViewDisplay = findViewById(R.id.textView);
        textViewExpression = findViewById(R.id.textViewExpression);

        // Initialize Number Buttons
        button0 = findViewById(R.id.button0);
        button1 = findViewById(R.id.button1);
        button2 = findViewById(R.id.button2);
        button3 = findViewById(R.id.button3);
        button4 = findViewById(R.id.button4);
        button5 = findViewById(R.id.button5);
        button6 = findViewById(R.id.button6);
        button7 = findViewById(R.id.button7);
        button8 = findViewById(R.id.button8);
        button9 = findViewById(R.id.button9);

        // Initialize Operator Buttons
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonSubtract = findViewById(R.id.buttonSubtract);
        buttonMutiple = findViewById(R.id.buttonMutiple);
        buttonDivide = findViewById(R.id.buttonDivide);
        buttonEqual = findViewById(R.id.buttonEqual);
        buttonDelete = findViewById(R.id.buttonDelete);

        // Initialize New Buttons
        buttonDecimal = findViewById(R.id.buttonDecimal);
        buttonSign = findViewById(R.id.buttonSign);
        buttonBackspace = findViewById(R.id.buttonBackspace);

        // Set OnClickListener for all buttons
        button0.setOnClickListener(this);
        button1.setOnClickListener(this);
        button2.setOnClickListener(this);
        button3.setOnClickListener(this);
        button4.setOnClickListener(this);
        button5.setOnClickListener(this);
        button6.setOnClickListener(this);
        button7.setOnClickListener(this);
        button8.setOnClickListener(this);
        button9.setOnClickListener(this);

        buttonAdd.setOnClickListener(this);
        buttonSubtract.setOnClickListener(this);
        buttonMutiple.setOnClickListener(this);
        buttonDivide.setOnClickListener(this);
        buttonEqual.setOnClickListener(this);
        buttonDelete.setOnClickListener(this);

        buttonDecimal.setOnClickListener(this);
        buttonSign.setOnClickListener(this);
        buttonBackspace.setOnClickListener(this);

        clearAll(); // Clear display initially and set expression visibility
    }

    @Override
    public void onClick(View v) {
        if (errorDisplayed) {
            clearAll();
            errorDisplayed = false;
        }
        textViewExpression.setVisibility(View.VISIBLE);

        Button button = (Button) v;
        String buttonText = button.getText().toString();
        int id = v.getId();

        if (id == R.id.button0 || id == R.id.button1 || id == R.id.button2 || id == R.id.button3 ||
            id == R.id.button4 || id == R.id.button5 || id == R.id.button6 || id == R.id.button7 ||
            id == R.id.button8 || id == R.id.button9) {
            handleNumberInput(buttonText);
        } else if (id == R.id.buttonDecimal) {
            handleDecimalInput();
        } else if (id == R.id.buttonAdd || id == R.id.buttonSubtract || id == R.id.buttonMutiple || id == R.id.buttonDivide) {
            handleOperatorInput(buttonText);
        } else if (id == R.id.buttonEqual) {
            handleEqualsInput();
        } else if (id == R.id.buttonDelete) {
            clearAll();
        } else if (id == R.id.buttonBackspace) {
            handleBackspaceInput();
        } else if (id == R.id.buttonSign) {
            handleSignToggleInput();
        }
        updateDisplay();
    }

    private void handleNumberInput(String number) {
        if (expressionBuilder.toString().contains("=")){
            expressionBuilder.setLength(0);
            firstOperand = "";
            operator = "";
        }
        currentInput += number;
        expressionBuilder.append(number);
    }

    private void handleDecimalInput() {
        if (!currentInput.contains(".")) {
            if (currentInput.isEmpty()) {
                currentInput = "0.";
                expressionBuilder.append("0.");
            } else {
                currentInput += ".";
                expressionBuilder.append(".");
            }
        }
    }

    private void handleOperatorInput(String op) {
        if (!currentInput.isEmpty()) {
            if (!firstOperand.isEmpty() && !operator.isEmpty()) {
                 calculateResult(false); // Calculate intermediate result
                 firstOperand = currentInput; // Result is the new first operand
            } else {
                firstOperand = currentInput;
            }
            operator = op;
            expressionBuilder.append(" " + operator + " ");
            currentInput = "";
        } else if (!firstOperand.isEmpty() && operator.isEmpty()) { // Allows changing operator
            operator = op;
            // Remove last operator if present and append new one
            if (expressionBuilder.length() > 0 && expressionBuilder.charAt(expressionBuilder.length() - 2) == ' '){
                expressionBuilder.setLength(expressionBuilder.length() - 3); // Remove " op "
            }
            expressionBuilder.append(" " + operator + " ");
        } else if (firstOperand.isEmpty() && currentInput.isEmpty() && op.equals("-")){
            // Allow starting with a negative number
            currentInput = "-";
            expressionBuilder.append("-");
        }
    }

    private void handleEqualsInput() {
        if (!currentInput.isEmpty() && !firstOperand.isEmpty() && !operator.isEmpty()) {
            calculateResult(true);
        }
    }

    private void handleBackspaceInput() {
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (expressionBuilder.length() > 0) {
                // Smart backspace for expression (removes " op " or last digit)
                if (expressionBuilder.length() >= 3 && expressionBuilder.substring(expressionBuilder.length() - 3).matches(" [x/+\-]{1} ")) {
                     // If last part is " op ", currentInput should be empty, this case might not be hit if logic is correct
                } else {
                    expressionBuilder.setLength(expressionBuilder.length() - 1);
                }
            }
        } else if (!operator.isEmpty() && currentInput.isEmpty() && expressionBuilder.length() >= 3 && expressionBuilder.substring(expressionBuilder.length()-3).trim().equals(operator)) {
            // Backspacing an operator
            operator = "";
            expressionBuilder.setLength(expressionBuilder.length() - 3);
            currentInput = firstOperand;
            firstOperand = "";
        }
    }

    private void handleSignToggleInput() {
        if (!currentInput.isEmpty()) {
            if (currentInput.startsWith("-")) {
                currentInput = currentInput.substring(1);
                // More complex logic needed for expressionBuilder if it's already long
                // For simplicity, this affects current number display mostly.
                // If expressionBuilder ends with this negative number, remove its sign.
                String negNumStr = "(-" + currentInput + ")";
                int lastIndexOfNeg = expressionBuilder.lastIndexOf(negNumStr);
                if (lastIndexOfNeg != -1 && lastIndexOfNeg == expressionBuilder.length() - negNumStr.length()){
                    expressionBuilder.setLength(lastIndexOfNeg);
                    expressionBuilder.append(currentInput);
                } else {
                    String currentNumInExpr = "-"+currentInput;
                    if(expressionBuilder.toString().endsWith(currentNumInExpr)){
                         expressionBuilder.setLength(expressionBuilder.length() - currentNumInExpr.length());
                         expressionBuilder.append(currentInput);
                    }
                }

            } else {
                String oldCurrentInput = currentInput;
                currentInput = "-" + currentInput;
                // If expressionBuilder ends with this positive number, make it negative.
                if(expressionBuilder.toString().endsWith(oldCurrentInput)){
                    expressionBuilder.setLength(expressionBuilder.length() - oldCurrentInput.length());
                    expressionBuilder.append(currentInput); // Or use parentheses: "(-" + oldCurrentInput + ")"
                } else {
                     // This case is tricky, if it's not the last element, how to update expression?
                     // For now, only update if it is the last part of expressionBuilder
                }
            }
        }
    }

    private void calculateResult(boolean isEqualsPressed) {
        if (firstOperand.isEmpty() || operator.isEmpty() || currentInput.isEmpty()) {
            return;
        }
        // Prevent calculation if last char of currentInput is a decimal point without following digits
        if (currentInput.endsWith(".")) {
             textViewDisplay.setText("Error");
             errorDisplayed = true;
             return;
        }

        double num1 = Double.parseDouble(firstOperand);
        double num2 = Double.parseDouble(currentInput);
        double result = 0;
        String resultStr;

        switch (operator) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "x":
                result = num1 * num2;
                break;
            case "/":
                if (num2 != 0) {
                    result = num1 / num2;
                } else {
                    textViewDisplay.setText("Error");
                    textViewExpression.setText(expressionBuilder.toString() + " = Error");
                    errorDisplayed = true;
                    return;
                }
                break;
        }

        if (result == (long) result) {
            resultStr = String.format("%d", (long) result);
        } else {
            resultStr = String.format("%.10f", result).replaceAll("0*$", "").replaceAll("\\.$", ""); // Format and remove trailing zeros/decimal
        }

        if (isEqualsPressed) {
            expressionBuilder.append(" = " + resultStr);
            textViewExpression.setText(expressionBuilder.toString());
            textViewExpression.setVisibility(View.GONE);
        } else {
            // For chained operations, update expressionBuilder to the intermediate result
            expressionBuilder.setLength(0);
            expressionBuilder.append(resultStr);
        }
        
        currentInput = resultStr;
        firstOperand = resultStr; // For chained ops after equals, or for next op in chain
        if(!isEqualsPressed) {
             // operator remains for chained calculations, firstOperand is set to result
        } else {
            operator = ""; // Clear operator after equals
        }
    }

    private void clearAll() {
        currentInput = "";
        firstOperand = "";
        operator = "";
        expressionBuilder.setLength(0);
        textViewDisplay.setText("0");
        textViewExpression.setText("");
        textViewExpression.setVisibility(View.VISIBLE);
        errorDisplayed = false;
    }

    private void updateDisplay() {
        if (currentInput.isEmpty() && !firstOperand.isEmpty() && !operator.isEmpty()) {
            // After an operator is pressed, show the first operand and operator in expression
            // and keep currentInput display clear or show 0
            textViewDisplay.setText("0");
        } else if (currentInput.isEmpty() && firstOperand.isEmpty() && operator.isEmpty()){
            textViewDisplay.setText("0");
        } else {
            textViewDisplay.setText(currentInput);
        }
        textViewExpression.setText(expressionBuilder.toString());
    }
}
