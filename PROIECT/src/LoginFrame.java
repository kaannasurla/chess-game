import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginFrame extends JFrame {
    private Main app;
    private ChessGUI gui;
    private JTextField emailField;
    private JPasswordField passwordField;

    // Dark Mode Color Palette
    private static final Color DARK_BG = new Color(18, 18, 18);
    private static final Color CARD_BG = new Color(28, 28, 30);
    private static final Color INPUT_BG = new Color(44, 44, 46);
    private static final Color TEXT_PRIMARY = new Color(242, 242, 247);
    private static final Color TEXT_SECONDARY = new Color(174, 174, 178);
    private static final Color ACCENT_PRIMARY = new Color(10, 132, 255);
    private static final Color ACCENT_HOVER = new Color(0, 112, 235);
    private static final Color BORDER_COLOR = new Color(58, 58, 60);
    private static final Color BUTTON_SECONDARY_BG = new Color(44, 44, 46);

    public LoginFrame(Main app, ChessGUI gui) {
        this.app = app;
        this.gui = gui;

        setTitle("Chess Game - POO 2025");
        setSize(1000, 590);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initComponents();
        setVisible(true);
    }

    private void initComponents() {

        // ================= LEFT PANEL =================

        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                int square = 80;
                for (int r = 0; r < getHeight() / square + 1; r++) {
                    for (int c = 0; c < getWidth() / square + 1; c++) {
                        g2d.setColor((r + c) % 2 == 0
                                ? new Color(60, 60, 60)
                                : new Color(30, 30, 30));
                        g2d.fillRect(c * square, r * square, square, square);
                    }
                }

                g2d.setColor(new Color(0, 0, 0, 120));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(480, 590));

        // Create panel for title and chess symbol
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel chessTitle = new JLabel("Chess Game");
        chessTitle.setFont(new Font("Segoe UI", Font.BOLD, 48));
        chessTitle.setForeground(Color.WHITE);
        chessTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel chessSymbol = new JLabel("♔");
        chessSymbol.setFont(new Font("Serif", Font.BOLD, 64));
        chessSymbol.setForeground(new Color(255, 215, 0));
        chessSymbol.setAlignmentX(Component.CENTER_ALIGNMENT);
        chessSymbol.setBorder(new EmptyBorder(10, 0, 0, 0));

        titlePanel.add(chessTitle);
        titlePanel.add(chessSymbol);

        leftPanel.add(titlePanel);


        // ================= RIGHT PANEL =================
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(DARK_BG);
        rightPanel.setBorder(new EmptyBorder(50, 60, 50, 60));

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setOpaque(false);

        // Title
        JPanel titlePanelRight = new JPanel();
        titlePanelRight.setLayout(new BoxLayout(titlePanelRight, BoxLayout.Y_AXIS));
        titlePanelRight.setOpaque(false);

        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Sign in to continue your game");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setBorder(new EmptyBorder(5, 0, 0, 0));

        titlePanelRight.add(titleLabel);
        titlePanelRight.add(subtitleLabel);
        mainPanel.add(titlePanelRight, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        JLabel emailLabel = new JLabel("Email");
        emailLabel.setForeground(TEXT_SECONDARY);

        emailField = new JTextField();
        styleInput(emailField);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(TEXT_SECONDARY);
        passwordLabel.setBorder(new EmptyBorder(15, 0, 0, 0));

        passwordField = new JPasswordField();
        styleInput(passwordField);

        formPanel.add(emailLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(emailField);
        formPanel.add(passwordLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        formPanel.add(passwordField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(new EmptyBorder(20, 0, 0, 0)); // Mai mult spatiu deasupra

        JButton loginButton = createStyledButton("Login", true);
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                if (loginButton.isEnabled()) {
                    loginButton.setBackground(ACCENT_HOVER);
                }
            }
            public void mouseExited(MouseEvent evt) {
                if (loginButton.isEnabled()) {
                    loginButton.setBackground(ACCENT_PRIMARY);
                }
            }
        });

        JButton registerButton = createStyledButton("Create Account", false);
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                register();
            }
        });

        // Add hover effect for secondary button
        registerButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                if (registerButton.isEnabled()) {
                    registerButton.setBackground(new Color(56, 142, 60));
                }
            }
            public void mouseExited(MouseEvent evt) {
                if (registerButton.isEnabled()) {
                    registerButton.setBackground(BUTTON_SECONDARY_BG);
                }
            }
        });
        buttonsPanel.add(loginButton);
        buttonsPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Mai mult spatiu intre butoane
        buttonsPanel.add(registerButton);

        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);

        rightPanel.add(mainPanel, BorderLayout.CENTER);

        // ================= ADD TO FRAME =================
        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private void styleInput(JTextField field) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48)); // Mărit de la 42 la 48
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 15, 12, 15) // Mărit padding-ul vertical
        ));
    }

    private JButton createStyledButton(String text, boolean isPrimary) {
        JButton button = new JButton(text) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(super.getMaximumSize().width, 52); // Mărit de la 44 la 52
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width, 52);
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(super.getMinimumSize().width, 52);
            }
        };

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52)); // Mărit înălțimea
        button.setFont(new Font("Segoe UI", Font.BOLD, 15)); // Font ușor mai mare
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        if (isPrimary) {
            button.setBackground(ACCENT_PRIMARY);
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createEmptyBorder());
        } else {
            button.setBackground(BUTTON_SECONDARY_BG);
            button.setForeground(TEXT_PRIMARY);
            button.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        }
        return button;
    }

    // ================ ORIGINAL FUNCTIONALITY ================
    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password!");
            return;
        }

        User user = app.login(email, password);
        if (user != null) {
            passwordField.setText("");
            gui.showMainMenu();
        } else {
            JOptionPane.showMessageDialog(this, "Login failed! Check your credentials.");
        }
    }

    private void register() {

        String emailInput = emailField.getText();
        char[] passChars = passwordField.getPassword();

        if (emailInput == null || passChars == null) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password!");
            return;
        }

        String email = emailInput.trim();
        String password = String.valueOf(passChars);

        boolean invalidInput = email.length() == 0 || password.length() == 0;
        if (invalidInput) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password!");
            return;
        }

        JPasswordField confirmPasswordField = new JPasswordField(15);
        Object[] dialogContent = new Object[2];
        dialogContent[0] = "Confirm Password:";
        dialogContent[1] = confirmPasswordField;

        int dialogResult = JOptionPane.showConfirmDialog(
                this,
                dialogContent,
                "Confirm Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (dialogResult != JOptionPane.OK_OPTION) {
            return;
        }

        String confirmation = String.valueOf(confirmPasswordField.getPassword());

        User createdUser = app.newAccount(email, password, confirmation);

        if (createdUser == null) {
            JOptionPane.showMessageDialog(this, "Account creation failed!");
            return;
        }

        passwordField.setText("");
        gui.showMainMenu();
    }

}