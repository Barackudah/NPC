package npc.ui;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import npc.service.AppService;
import npc.store.CsvUserStore;

public class MainFrame extends JFrame {

    private final AppService service;

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final LoginPanel loginPanel;
    private final MainMenuPanel menuPanel;
    private final RegistrationPanel registrationPanel;

    public MainFrame() {
        service = new AppService(new CsvUserStore("C:\\NPC\\src\\npc\\Users.csv"));

        setTitle("NPC Stamp Organiser");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setResizable(false);
        setLocationRelativeTo(null);

        loginPanel = new LoginPanel(service, this);
        menuPanel = new MainMenuPanel(service, this);
        registrationPanel = new RegistrationPanel(service, this);

        root.add(loginPanel, "login");
        root.add(menuPanel, "menu");
        root.add(registrationPanel, "register");

        setContentPane(root);
        showView("login");
    }

    public void showView(String viewName) {
        if ("menu".equals(viewName)) {
            menuPanel.refresh();
        }
        cards.show(root, viewName);
    }

    public void showLogin() { showView("login"); }
    public void showMenu() { showView("menu"); }
    public void showRegister() { showView("register"); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
