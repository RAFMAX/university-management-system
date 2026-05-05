import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import ui.panels.*;

public class Main extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton[] navButtons;

    private static final String[] PAGE_NAMES = {
        "Etudiants", "Enseignants", "Modules", "Notes", "Diplomes"
    };

    private static final Color BG_SIDEBAR   = new Color(000000);
    private static final Color BG_ACTIVE    = Color.LIGHT_GRAY;
    private static final Color TEXT_NAV     = Color.LIGHT_GRAY;
    private static final Color TEXT_ACTIVE  = Color.WHITE;
    private static final Color BG_CONTENT   = new Color(245, 247, 252);

    public Main() {
        setTitle("Gestion Uni");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 900);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);

        selectPage(0);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Gestion Uni");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 0));
        sidebar.add(title);


        navButtons = new JButton[PAGE_NAMES.length];
        for (int i = 0; i < PAGE_NAMES.length; i++) {
            final int index = i;
            JButton btn = new JButton(PAGE_NAMES[i]);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 32));
            btn.setForeground(TEXT_NAV);
            btn.setBackground(BG_SIDEBAR);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(true);  
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);

            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);

            btn.addActionListener(e -> selectPage(index));

            navButtons[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());

        try {
            java.net.URL imgURL = getClass().getResource("logo_usthb.png");
            
            if (imgURL != null) {
                ImageIcon originalIcon = new ImageIcon(imgURL);
                
                Image img = originalIcon.getImage();
                Image scaledImg = img.getScaledInstance(180, -1, Image.SCALE_SMOOTH);
                
                JLabel logoLabel = new JLabel(new ImageIcon(scaledImg));
                logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 0)); 
                
                sidebar.add(logoLabel);
            } else {
                System.err.println("Error: logo_usthb.png nest pas trouvé");
            }
        } catch (Exception ex) {
            System.err.println("erreur: " + ex.getMessage());
        }

        return sidebar;
    }
    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_CONTENT);

        contentPanel.add(new EtudiantPanel(),   "Etudiants");
        contentPanel.add(new EnseignantPanel(), "Enseignants");
        contentPanel.add(new ModulePanel(),     "Modules");
        contentPanel.add(new NotesPanel(),      "Notes");
        contentPanel.add(new DiplomesPanel(),   "Diplomes");

        return contentPanel;
    }

    private void selectPage(int index) {
        for (int i = 0; i < navButtons.length; i++) {
            if (i == index) {
                navButtons[i].setBackground(BG_ACTIVE);
                navButtons[i].setForeground(TEXT_ACTIVE);
                navButtons[i].setFont(new Font("SansSerif", Font.BOLD, 24));
            } else {
                navButtons[i].setBackground(BG_SIDEBAR);
                navButtons[i].setForeground(TEXT_NAV);
                navButtons[i].setFont(new Font("SansSerif", Font.PLAIN, 24));
            }
        }
        cardLayout.show(contentPanel, PAGE_NAMES[index]);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}