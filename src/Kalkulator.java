import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

public class Kalkulator {

    // Custom Colors
    Color customBlack = new Color(28, 28, 28);
    Color customOrange = new Color(255, 149, 0);

    // Button Values and Symbols
    String[] buttonValues = {
        "AC", "+/-", "%", "/",
        "7", "8", "9", "*",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "0", ".", "="
    };
    
    String[] rightSymbols = {"/", "*", "-", "+", "="};
    String[] topSymbols = {"AC", "+/-", "%"};

    // GUI Components
    JFrame frame;
    JLabel displayLabel;
    JPanel displayPanel;
    JPanel buttonsPanel;

    // Calculator Logic Variables
    String operator = null; // Diubah ke null untuk penanganan awal
    String A = "0"; // Angka pertama
    String B = null; // Angka kedua
    
    // Constructor
    public Kalkulator() {
        // ... (Frame, Panel, dan Display setup tetap SAMA)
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
        
        buttonsPanel = new JPanel(new GridLayout(5, 4, 1, 1));
        buttonsPanel.setBackground(Color.BLACK);

        frame.add(displayPanel, BorderLayout.NORTH);
        frame.add(buttonsPanel, BorderLayout.CENTER);
        
        // Create buttons and add to panel
        for (int i = 0; i < buttonValues.length; i++) {
            JButton button = new JButton(buttonValues[i]);
            String buttonValue = buttonValues[i];

            button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 30));
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createLineBorder(customBlack, 1));
            button.setPreferredSize(new Dimension(60, 60));

            // Determine button color (tetap SAMA)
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

            // Button Action Listener - LOGIKA INI YANG DIPERBAIKI
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String buttonValue = ((JButton) e.getSource()).getText();
                    
                    if (Arrays.asList(topSymbols).contains(buttonValue)) {
                        // AC, +/-, % (Logika tetap SAMA)
                        if (buttonValue.equals("AC")) {
                            clearAll();
                        } else if (buttonValue.equals("+/-")) {
                            double numDisplay = Double.parseDouble(displayLabel.getText());
                            numDisplay *= -1;
                            displayLabel.setText(removeZeroDecimal(numDisplay));
                        } else if (buttonValue.equals("%")) {
                            double numDisplay = Double.parseDouble(displayLabel.getText());
                            numDisplay /= 100;
                            displayLabel.setText(removeZeroDecimal(numDisplay));
                        }
                    } else if (Arrays.asList(rightSymbols).contains(buttonValue)) {
                        // Operator buttons (+, -, *, /) or "="
                        
                        if (buttonValue.equals("=")) {
                            // Perform calculation
                            if (operator != null && B != null) {
                                double numA = Double.parseDouble(A);
                                double numB = Double.parseDouble(B);
                                double result = 0;

                                // Perhitungan
                                if (operator.equals("+")) result = numA + numB;
                                else if (operator.equals("-")) result = numA - numB;
                                else if (operator.equals("*")) result = numA * numB;
                                else if (operator.equals("/")) {
                                    if (numB != 0) { result = numA / numB; } 
                                    else { displayLabel.setText("Error"); clearAll(); return; }
                                }
                                
                                displayLabel.setText(removeZeroDecimal(result));
                                A = displayLabel.getText(); 
                                B = null;
                                operator = null; // Calculation finished
                            }
                        } else { 
                            // Operator (+, -, *, /)
                            
                            if (operator == null) {
                                // Kasus 1: Operator baru
                                A = displayLabel.getText();
                                operator = buttonValue;
                                B = A; // Set B = A sebagai penanda input angka selanjutnya
                            } else if (B != null && !B.equals(A)) {
                                // Kasus 2: Logika Chaining (A, Op Lama, B sudah ada). Hitung dulu.
                                
                                double numA = Double.parseDouble(A);
                                double numB = Double.parseDouble(B);
                                double result = 0;
                                
                                // Perform the *previous* operation
                                if (operator.equals("+")) result = numA + numB;
                                else if (operator.equals("-")) result = numA - numB;
                                else if (operator.equals("*")) result = numA * numB;
                                else if (operator.equals("/")) result = numA / numB; 
                                
                                displayLabel.setText(removeZeroDecimal(result));
                                A = displayLabel.getText(); // Hasil menjadi A baru
                                operator = buttonValue; // Set operator baru
                                B = A; // Reset penanda B
                            } else {
                                // Kasus 3: Jika operator sudah disetel, tapi belum ada input B, ganti operator saja
                                operator = buttonValue;
                            }
                        }
                        
                    } else {
                        // Digits (0-9) or Decimal Point (.)
                        String currentText = displayLabel.getText();
                        
                        // PERBAIKAN: Jika operator aktif, angka pertama yang ditekan harus menggantikan display
                        // daripada ditambahkan. Ini yang menyelesaikan bug "5 + hilang".
                        if (operator != null && B != null && B.equals(A)) {
                            if (buttonValue.equals(".")) {
                                displayLabel.setText("0.");
                            } else {
                                displayLabel.setText(buttonValue);
                            }
                        }
                        // Logika normal input digit
                        else if (currentText.equals("0") && !buttonValue.equals(".")) {
                            displayLabel.setText(buttonValue);
                        } else if (buttonValue.equals(".") && currentText.contains(".")) {
                            // Do nothing
                        } else {
                            displayLabel.setText(currentText + buttonValue);
                        }
                        
                        // Update B value: B selalu mencerminkan apa yang ada di display saat digit ditekan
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
    
    // Helper function to reset all variables
    private void clearAll() {
        operator = null;
        A = "0";
        B = null;
        displayLabel.setText("0");
    }

    // Helper function to remove .0 from Doubles if they are integers
    String removeZeroDecimal(double numDisplay) {
        if (numDisplay % 1 == 0) {
            return Integer.toString((int) numDisplay);
        }
        return Double.toString(numDisplay);
    }

    // Main method (tetap SAMA)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Kalkulator());
    }
}