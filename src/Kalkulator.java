import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

public class Kalkulator {

    // Custom Colors
    Color customBlack = new Color(28, 28, 28);
    Color customOrange = new Color(255, 149, 0);

    // Button Values and Symbols (TAMBAH √)
   String[] buttonValues = {
        "AC", "+/-", "%", "÷",
        "7", "8", "9", "x",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "0", ".", "√", "="
    };

     String[] rightSymbols = { "÷", "x", "-", "+", "="};
     String[] topSymbols = { "AC", "+/-", "%","√"};

    // GUI Components
    JFrame frame;
    JLabel displayLabel;
    JPanel displayPanel;
    JPanel buttonsPanel;

    // Calculator Logic Variables
    String operator = null;
    String A = "0"; 
    String B = null;

    public Kalkulator() {

        frame = new JFrame("Kalkulator");
        frame.setSize(300, 480);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        displayLabel = new JLabel("0", SwingConstants.RIGHT);
        displayLabel.setFont(new Font("Arial", Font.PLAIN, 40));
        displayLabel.setForeground(Color.WHITE);
        displayLabel.setBackground(customBlack);
        displayLabel.setOpaque(true);
        displayLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        displayPanel = new JPanel(new BorderLayout());
        displayPanel.add(displayLabel, BorderLayout.CENTER);

        // grid 5 baris × 4 kolom
        buttonsPanel = new JPanel(new GridLayout(5, 4, 1, 1));
        buttonsPanel.setBackground(Color.BLACK);

        frame.add(displayPanel, BorderLayout.NORTH);
        frame.add(buttonsPanel, BorderLayout.CENTER);

        // CREATE BUTTONS
        for (int i = 0; i < buttonValues.length; i++) {
            JButton button = new JButton(buttonValues[i]);
            String buttonValue = buttonValues[i];

            button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 30));
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createLineBorder(customBlack, 1));
            button.setPreferredSize(new Dimension(60, 60));

            // Button colors
            if (Arrays.asList(rightSymbols).contains(buttonValue)) {
                button.setBackground(customOrange);
                button.setForeground(Color.WHITE);
            } else if (Arrays.asList(topSymbols).contains(buttonValue) || buttonValue.equals(".")) {
                button.setBackground(Color.LIGHT_GRAY);
                button.setForeground(Color.BLACK);
            } else {
                button.setBackground(Color.DARK_GRAY);
                button.setForeground(Color.WHITE);
            }

            // Action Listener
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String buttonValue = ((JButton) e.getSource()).getText();

                    if (Arrays.asList(topSymbols).contains(buttonValue)) {
                        // AC, +/-, %, √
                        if (buttonValue.equals("AC")) {
                            clearAll();
                        } 
                        else if (buttonValue.equals("+/-")) {
                            double num = Double.parseDouble(displayLabel.getText());
                            num *= -1;
                            displayLabel.setText(removeZeroDecimal(num));
                        } 
                        else if (buttonValue.equals("%")) {
                            double num = Double.parseDouble(displayLabel.getText());
                            num /= 100;
                            displayLabel.setText(removeZeroDecimal(num));
                        }
                        else if (buttonValue.equals("√")) {
                            double num = Double.parseDouble(displayLabel.getText());

                            if (num < 0) {
                                displayLabel.setText("Error");
                                clearAll();
                                return;
                            }

                            double result = Math.sqrt(num);
                            displayLabel.setText(removeZeroDecimal(result));

                            if (operator == null) {
                                A = displayLabel.getText();
                            } else {
                                B = displayLabel.getText();
                            }
                        }
                    } 
                    else if (Arrays.asList(rightSymbols).contains(buttonValue)) {
                        // Operators
                        if (buttonValue.equals("=")) {
                            if (operator != null && B != null) {
                                double numA = Double.parseDouble(A);
                                double numB = Double.parseDouble(B);
                                double result = 0;

                                switch (operator) {
                                    case "+": result = numA + numB; break;
                                    case "-": result = numA - numB; break;
                                    case "*": result = numA * numB; break;
                                    case "/":
                                        if (numB == 0) {
                                            displayLabel.setText("Error");
                                            clearAll();
                                            return;
                                        }
                                        result = numA / numB;
                                        break;
                                }

                                displayLabel.setText(removeZeroDecimal(result));
                                A = displayLabel.getText();
                                B = null;
                                operator = null;
                            }
                        } 
                        else {
                            // + - * /
                            if (operator == null) {
                                A = displayLabel.getText();
                                operator = buttonValue;
                                B = A;
                            } else if (B != null && !B.equals(A)) {
                                double numA = Double.parseDouble(A);
                                double numB = Double.parseDouble(B);
                                double result = 0;

                                switch (operator) {
                                    case "+": result = numA + numB; break;
                                    case "-": result = numA - numB; break;
                                    case "*": result = numA * numB; break;
                                    case "/": result = numA / numB; break;
                                }

                                displayLabel.setText(removeZeroDecimal(result));
                                A = displayLabel.getText();
                                operator = buttonValue;
                                B = A;
                            } else {
                                operator = buttonValue;
                            }
                        }
                    } 
                    else {
                        // Digits or decimal
                        String text = displayLabel.getText();

                        if (operator != null && B != null && B.equals(A)) {
                            if (buttonValue.equals(".")) {
                                displayLabel.setText("0.");
                            } else {
                                displayLabel.setText(buttonValue);
                            }
                        }
                        else if (text.equals("0") && !buttonValue.equals(".")) {
                            displayLabel.setText(buttonValue);
                        } 
                        else if (buttonValue.equals(".") && text.contains(".")) {
                            return;
                        } 
                        else {
                            displayLabel.setText(text + buttonValue);
                        }

                        if (operator != null) {
                            B = displayLabel.getText();
                        } else {
                            A = displayLabel.getText();
                        }
                    }
                }
            });

            buttonsPanel.add(button);
        }

        frame.setVisible(true);
    }

    private void clearAll() {
        operator = null;
        A = "0";
        B = null;
        displayLabel.setText("0");
    }

    String removeZeroDecimal(double num) {
        if (num % 1 == 0) {
            return Integer.toString((int) num);
        }
        return Double.toString(num);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Kalkulator());
    }
}
