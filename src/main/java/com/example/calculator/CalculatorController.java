package com.example.calculator;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class CalculatorController {

    private BigDecimal firstNum = BigDecimal.ZERO;

    private boolean firstNumCommaClicked;

    private BigDecimal secondNum = BigDecimal.ZERO;

    private boolean secondNumCommaClicked;

    private TypeOfEquation typeOfEquation = null;

    @FXML
    private Button zeroButton, oneButton, twoButton, threeButton, fourButton, fiveButton;

    @FXML
    private Button sixButton, sevenButton, eightButton, nineButton, equalsButton, plusButton;

    @FXML
    private Button minusButton, multiplyButton, divideButton, commaButton, plusMinusButton;

    @FXML
    private Button backspaceButton, clearButton, clearEverythingButton;

    @FXML
    private Label result, equation;

    @FXML
    private void initialize() {
        result.setText("0");
        zeroButton.setOnAction(e -> {
            if (!Objects.equals(result.getText(), "0")) {
                result.setText(result.getText() + "0");
            }
            updateFirstAndSecNum();
        });
        oneButton.setOnAction(e -> numericButtonAction("1"));
        twoButton.setOnAction(e -> numericButtonAction("2"));
        threeButton.setOnAction(e -> numericButtonAction("3"));
        fourButton.setOnAction(e -> numericButtonAction("4"));
        fiveButton.setOnAction(e -> numericButtonAction("5"));
        sixButton.setOnAction(e -> numericButtonAction("6"));
        sevenButton.setOnAction(e -> numericButtonAction("7"));
        eightButton.setOnAction(e -> numericButtonAction("8"));
        nineButton.setOnAction(e -> numericButtonAction("9"));

        plusButton.setOnAction(e -> equationButtonAction(TypeOfEquation.PLUS));
        minusButton.setOnAction(e -> equationButtonAction(TypeOfEquation.MINUS));
        multiplyButton.setOnAction(e -> equationButtonAction(TypeOfEquation.MULTIPLY));
        divideButton.setOnAction(e -> equationButtonAction(TypeOfEquation.DIVIDE));
        equalsButton.setOnAction(e -> {
            if (typeOfEquation == null) {
                return;
            }
            setEquation(true);
            calculateEquation();
        });

        backspaceButton.setOnAction(e -> {
            if (equation.getText().contains("=")) {
                clearEverything();
                return;
            }

            if (Objects.equals(result.getText(), "0")) return;

            if (result.getText().length() == 1 || (result.getText().length() == 2 && result.getText().contains("-"))) {
                result.setText("0");
                updateFirstAndSecNum();
                return;
            }

            if (result.getText().charAt(result.getText().length() - 1) == '.') {
                if (typeOfEquation == null) {
                    firstNumCommaClicked = false;
                } else {
                    secondNumCommaClicked = false;
                }
            }

            result.setText(result.getText().substring(0, result.getText().length() - 1));

            updateFirstAndSecNum();
        });
        clearButton.setOnAction(e -> {
            if (equation.getText().contains("=")) {
                clearEverything();
                return;
            }
            result.setText("0");
            if (typeOfEquation == null) {
                firstNum = BigDecimal.valueOf(0);
            } else {
                secondNum = BigDecimal.valueOf(0);
            }
        });
        clearEverythingButton.setOnAction(e -> clearEverything());

        plusMinusButton.setOnAction(e -> {

            if (equation.getText().contains("=")) {
                equation.setText("");
            }

            if (result.getText().equals("0")) {
                return;
            }

            if (typeOfEquation == null) {

                firstNum = firstNum.negate();
            } else {
                secondNum = secondNum.negate();
            }

            if (result.getText().contains("-")) {
                result.setText(result.getText().substring(1));
            } else {
                result.setText("-" + result.getText());
            }
        });
        commaButton.setOnAction(e -> {
            if (typeOfEquation == null) {
                if (firstNumCommaClicked) {
                    return;
                }
                firstNumCommaClicked = true;
                result.setText(result.getText() + ".");
                return;
            }
            if (secondNumCommaClicked) {
                return;
            }
            secondNumCommaClicked = true;
            result.setText(result.getText() + ".");
        });
    }

    private void numericButtonAction(String number) {
        if (Objects.equals(result.getText(), "0")) {
            result.setText(number);
        } else if (equation.getText().contains("=")) {
            equation.setText("");
            result.setText(number);
        } else {
            result.setText(result.getText() + number);
        }
        updateFirstAndSecNum();
    }

    private void equationButtonAction(TypeOfEquation type) {
        if (typeOfEquation != null && secondNum.compareTo(BigDecimal.ZERO) != 0) {
            calculateEquation();
            secondNum = BigDecimal.valueOf(0);
        }
        typeOfEquation = type;
        result.setText("0");
        setEquation(false);
    }

    private void updateFirstAndSecNum() {
        if (typeOfEquation == null) {
            firstNum = new BigDecimal(result.getText());
        } else {
            secondNum = new BigDecimal(result.getText());
        }
    }

    private void clearEverything() {
        equation.setText("");
        result.setText("0");
        firstNum = BigDecimal.valueOf(0);
        secondNum = BigDecimal.valueOf(0);
        typeOfEquation = null;
        firstNumCommaClicked = false;
        secondNumCommaClicked = false;
    }

    private void calculateEquation() {
        switch (typeOfEquation) {
            case PLUS:
                firstNum = firstNum.add(secondNum);
                secondNum = BigDecimal.valueOf(0);
                typeOfEquation = null;
                result.setText(formatNumber(firstNum));
                break;
            case MINUS:
                firstNum = firstNum.subtract(secondNum);
                secondNum = BigDecimal.valueOf(0);
                typeOfEquation = null;
                result.setText(formatNumber(firstNum));
                break;
            case DIVIDE:
                if (secondNum.compareTo(BigDecimal.ZERO) == 0) {
                    return;
                }
                firstNum = firstNum.divide(secondNum, 10, RoundingMode.HALF_UP);
                secondNum = BigDecimal.valueOf(0);
                typeOfEquation = null;
                result.setText(formatNumber(firstNum));
                break;
            case MULTIPLY:
                firstNum = firstNum.multiply(secondNum);
                secondNum = BigDecimal.valueOf(0);
                typeOfEquation = null;
                result.setText(formatNumber(firstNum));
                break;
            default:
                break;
        }
    }

    private void setEquation(boolean isEqualsButtonPressed) {
        if (isEqualsButtonPressed) {
            equation.setText(formatNumber(firstNum) + " " + typeOfEquation + " " + formatNumber(secondNum) + " =");
        } else {
            equation.setText(formatNumber(firstNum) + " " + typeOfEquation);
        }
    }

    public static String formatNumber(BigDecimal number) {
        number = number.stripTrailingZeros();

        if (number.scale() <= 0) {
            return number.toBigInteger().toString();
        }

        number = number.setScale(
                Math.min(number.scale(), 10),
                RoundingMode.HALF_UP
        );

        return number.toPlainString();
    }

}
