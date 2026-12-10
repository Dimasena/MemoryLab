package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

public class CardDialog extends JDialog {
    private final JTextField questionField = new JTextField(36);
    private final JTextField answerField = new JTextField(36);
    private boolean saved;

    private CardDialog(Window owner, String title, String question, String answer) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        questionField.setText(question);
        answerField.setText(answer);

        JPanel form = new JPanel(new GridLayout(4, 1, 4, 4));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        form.add(new JLabel("Question"));
        form.add(questionField);
        form.add(new JLabel("Answer"));
        form.add(answerField);

        JButton cancel = new JButton("Cancel");
        JButton save = new JButton("Save");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> {
            saved = true;
            dispose();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(owner);
    }

    public static String[] ask(Component parent, String title, String question, String answer) {
        CardDialog dialog = new CardDialog(SwingUtilities.getWindowAncestor(parent), title, question, answer);
        dialog.setVisible(true);
        if (!dialog.saved) {
            return null;
        }
        return new String[]{dialog.questionField.getText(), dialog.answerField.getText()};
    }
}
