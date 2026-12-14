import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.File;

public class MyGUI extends JFrame {
    private JButton buttonIn = new JButton("Select File");
    private JButton buttonOut = new JButton("Select File");
    private JButton buttonKey = new JButton("Select File");
    private JButton buttonRun = new JButton("Run");

    private JTextField TFinput = new JTextField("", 10);
    private JTextField TFouput = new JTextField("", 10);
    private JTextField TFkeyput = new JTextField("", 10);

    private JLabel labelinput = new JLabel(" Input:");
    private JLabel labelouput = new JLabel(" Output:");
    private JLabel labelkeyput = new JLabel(" Key:");
    private JRadioButton radio1 = new JRadioButton("Encrypt");
    private JRadioButton radio2 = new JRadioButton("Decrypt");

    public MyGUI() {
        super("Cipher «Kuznyechik»");
        this.setBounds(400, 200, 480, 250);
        this.setMinimumSize(new Dimension(460, 220));
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Container container = this.getContentPane();
        container.setLayout(new GridLayout(4, 3, 5, 5));

        container.add(labelinput);
        container.add(TFinput);
        buttonIn.addActionListener(e -> TFinput.setText(chooseFile()));
        container.add(buttonIn);

        container.add(labelouput);
        container.add(TFouput);
        buttonOut.addActionListener(e -> TFouput.setText(chooseFile()));
        container.add(buttonOut);

        container.add(labelkeyput);
        container.add(TFkeyput);
        buttonKey.addActionListener(e -> TFkeyput.setText(chooseFile()));
        container.add(buttonKey);

        buttonRun.addActionListener(new ButtonActionListenerRun());
        container.add(buttonRun);

        container.add(radio1);
        container.add(radio2);

        radio1.addItemListener(e -> { if(e.getStateChange() == ItemEvent.SELECTED) radio2.setSelected(false); });
        radio2.addItemListener(e -> { if(e.getStateChange() == ItemEvent.SELECTED) radio1.setSelected(false); });
    }

    class ButtonActionListenerRun implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (TFinput.getText().isEmpty() || TFouput.getText().isEmpty() || TFkeyput.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill in all the fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!radio1.isSelected() && !radio2.isSelected()) {
                JOptionPane.showMessageDialog(null, "Please select Encrypt or Decrypt.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                String operation = radio1.isSelected() ? "E" : "D";
                if (!KUZ_Algoritm.readBytesForKey(TFkeyput.getText())) {
                    return;
                }
                KUZ_Algoritm.readBytesFromFile(TFinput.getText(), TFouput.getText(), operation);
                JOptionPane.showMessageDialog(null, "Done!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String chooseFile() {
        JFileChooser fileChooser = new JFileChooser(new File("."));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile().getAbsolutePath();
        }
        return "";
    }
}
