package main;

import controller.AppController;
import model.Library;
import view.MainFrame;
import view.Theme;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            Library library = new Library();
            AppController controller = new AppController(library);
            MainFrame frame = new MainFrame(controller, library);
            controller.setView(frame);
            frame.setVisible(true);
            controller.loadInBackground();
        });
    }
}
