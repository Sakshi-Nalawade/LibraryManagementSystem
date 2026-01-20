import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class MainFrame extends JFrame {
    // Modern color palette with primary and secondary colors
    private static final Color PRIMARY_DARK = new Color(32, 33, 36);      // Dark blue-gray
    private static final Color PRIMARY = new Color(66, 133, 244);         // Google blue
    private static final Color PRIMARY_LIGHT = new Color(232, 240, 254);  // Light blue
    private static final Color ACCENT = new Color(234, 67, 53);           // Google red
    private static final Color ACCENT_SECONDARY = new Color(251, 188, 5); // Google yellow
    private static final Color ACCENT_TERTIARY = new Color(52, 168, 83);  // Google green
    private static final Color BACKGROUND = new Color(248, 249, 250);     // Off-white
    private static final Color TEXT_PRIMARY = new Color(32, 33, 36);      // Dark gray
    private static final Color TEXT_SECONDARY = new Color(95, 99, 104);   // Medium gray
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final int SHADOW_SIZE = 10;

    private JPanel sidebarPanel;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel statusLabel;
    private Timer animationTimer;
    private int animationStep = 0;
    private JLabel totalBooksLabel;
    private JLabel booksIssuedLabel;
    private JLabel membersLabel;

    public MainFrame() {
        // Set system look and feel for better integration
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Library Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(BACKGROUND);

        // Main layout
        setLayout(new BorderLayout());
        
        // Create custom header
        JPanel headerPanel = createHeader();
        add(headerPanel, BorderLayout.NORTH);
        
        // Create sidebar and content area
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND);
        
        sidebarPanel = createSidebar();
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        
        // Add cards to content panel
        contentPanel.add(createHomePanel(), "home");
        contentPanel.add(createFeaturesPanel(), "features");
        contentPanel.add(createAddBookPanel(), "addBook");
        contentPanel.add(createSearchPanel(), "searchBook");
        contentPanel.add(createIssueBookPanel(), "issueBook");
        contentPanel.add(createReturnBookPanel(), "returnBook");
        contentPanel.add(createReportsPanel(), "reports");
        contentPanel.add(createMemberPanel(), "members");
        
        // Add sidebar and content to main panel
        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Create status bar
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);
        
        // Start animation timer
        startAnimationTimer();
        
        // After all UI setup, update the dashboard counts
        updateDashboardCounts();
        
        setVisible(true);
    }
    
    private JPanel createHeader() {
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, PRIMARY_DARK, 
                    getWidth(), 0, new Color(PRIMARY_DARK.getRed(), PRIMARY_DARK.getGreen(), PRIMARY_DARK.getBlue(), 220)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Add subtle pattern
                g2d.setColor(new Color(255, 255, 255, 10));
                for (int i = 0; i < getWidth(); i += 20) {
                    g2d.drawLine(i, 0, i, getHeight());
                }
                
                g2d.dispose();
            }
        };
        
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));
        headerPanel.setLayout(new BorderLayout());
        
        // Logo and title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        titlePanel.setOpaque(false);
        
        // Create book icon
        JLabel logoLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw stylized book icon
                g2d.setColor(ACCENT);
                g2d.fillRoundRect(5, 5, 30, 40, 5, 5);
                
                g2d.setColor(ACCENT_SECONDARY);
                g2d.fillRoundRect(10, 10, 30, 40, 5, 5);
                
                g2d.setColor(PRIMARY_LIGHT);
                g2d.fillRoundRect(15, 15, 30, 40, 5, 5);
                
                g2d.dispose();
            }
        };
        logoLabel.setPreferredSize(new Dimension(50, 50));
        
        JLabel titleLabel = new JLabel("Library Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        titlePanel.add(logoLabel);
        titlePanel.add(titleLabel);
        
        // User profile section
        JPanel profilePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        profilePanel.setOpaque(false);
        
        JLabel userLabel = new JLabel("Admin");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);
        
        JLabel avatarLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw avatar circle
                g2d.setColor(ACCENT_TERTIARY);
                g2d.fillOval(0, 0, 30, 30);
                
                // Draw user icon
                g2d.setColor(Color.WHITE);
                g2d.fillOval(10, 5, 10, 10); // head
                g2d.fillRoundRect(5, 17, 20, 10, 5, 5); // body
                
                g2d.dispose();
            }
        };
        avatarLabel.setPreferredSize(new Dimension(30, 30));
        
        profilePanel.add(userLabel);
        profilePanel.add(avatarLabel);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(profilePanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(250, 250, 250), 
                    getWidth(), getHeight(), new Color(240, 240, 240)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Add right border
                g2d.setColor(new Color(220, 220, 220));
                g2d.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
                
                g2d.dispose();
            }
        };
        
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        
        // Add menu items
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(createSidebarButton("Home", "🏠", "home"));
        sidebar.add(createSidebarButton("Features", "⚙️", "features"));
        sidebar.add(createSidebarButton("Add Book", "➕", "addBook"));
        sidebar.add(createSidebarButton("Search Books", "🔍", "searchBook"));
        sidebar.add(createSidebarButton("Issue Book", "📤", "issueBook"));
        sidebar.add(createSidebarButton("Return Book", "📥", "returnBook"));
        sidebar.add(createSidebarButton("Reports", "📊", "reports"));
        sidebar.add(createSidebarButton("Members", "👥", "members"));
        sidebar.add(Box.createVerticalGlue());
        
        // Add logout button at bottom
        JButton logoutBtn = createSidebarButton("Logout", "🚪", "");
        logoutBtn.setForeground(ACCENT);
        logoutBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                this, 
                "Are you sure you want to logout?", 
                "Logout", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            
            if (result == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(20));
        
        return sidebar;
    }
    
    private JButton createSidebarButton(String text, String icon, String cardName) {
        JButton button = new JButton(icon + "  " + text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(230, 230, 230));
                    g2d.fillRoundRect(10, 5, getWidth() - 20, getHeight() - 10, 10, 10);
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(240, 240, 240));
                    g2d.fillRoundRect(10, 5, getWidth() - 20, getHeight() - 10, 10, 10);
                    
                    // Add highlight
                    g2d.setColor(PRIMARY);
                    g2d.fillRoundRect(0, 5, 5, getHeight() - 10, 2, 2);
                }
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setForeground(TEXT_SECONDARY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(10, 20, 10, 20));
        button.setMaximumSize(new Dimension(220, 50));
        
        if (!cardName.isEmpty()) {
            button.addActionListener(e -> {
                cardLayout.show(contentPanel, cardName);
                updateStatusLabel("Viewing " + text);
            });
        }
        
        return button;
    }
    
    private JPanel createHomePanel() {
        JPanel homePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background
                g2d.setColor(BACKGROUND);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw decorative elements
                g2d.setColor(new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 15));
                g2d.fillOval(-100, -100, 400, 400);
                
                g2d.setColor(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 10));
                g2d.fillOval(getWidth() - 200, getHeight() - 200, 400, 400);
                
                g2d.dispose();
            }
        };
        
        homePanel.setLayout(new BorderLayout(20, 20));
        homePanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Welcome section
        JPanel welcomePanel = createCardPanel();
        welcomePanel.setLayout(new BorderLayout(20, 20));
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        JLabel welcomeTitle = new JLabel("Welcome to the Library Management System");
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeTitle.setForeground(PRIMARY);
        
        JTextArea welcomeText = new JTextArea(
            "Manage your library efficiently with our modern interface.\n\n" +
            "This system allows you to track books, manage loans, and generate reports " +
            "with an intuitive and user-friendly design."
        );
        welcomeText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        welcomeText.setLineWrap(true);
        welcomeText.setWrapStyleWord(true);
        welcomeText.setEditable(false);
        welcomeText.setBackground(CARD_BACKGROUND);
        welcomeText.setForeground(TEXT_SECONDARY);
        
        welcomePanel.add(welcomeTitle, BorderLayout.NORTH);
        welcomePanel.add(welcomeText, BorderLayout.CENTER);
        
        // Stats section
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        
        totalBooksLabel = new JLabel("...");
        totalBooksLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        totalBooksLabel.setForeground(ACCENT);
        statsPanel.add(createStatCard("Total Books", totalBooksLabel, ACCENT));

        booksIssuedLabel = new JLabel("...");
        booksIssuedLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        booksIssuedLabel.setForeground(ACCENT_SECONDARY);
        statsPanel.add(createStatCard("Books Issued", booksIssuedLabel, ACCENT_SECONDARY));

        membersLabel = new JLabel("...");
        membersLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        membersLabel.setForeground(ACCENT_TERTIARY);
        statsPanel.add(createStatCard("Members", membersLabel, ACCENT_TERTIARY));
        
        // Quick actions
        JPanel actionsPanel = createCardPanel();
        actionsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));
        
        JLabel actionsTitle = new JLabel("Quick Actions");
        actionsTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        actionsTitle.setForeground(TEXT_PRIMARY);
        actionsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel actionButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        actionButtonsPanel.setOpaque(false);
        
        actionButtonsPanel.add(createActionButton("Add Book", ACCENT));
        actionButtonsPanel.add(createActionButton("Issue Book", ACCENT_SECONDARY));
        actionButtonsPanel.add(createActionButton("Return Book", ACCENT_TERTIARY));
        actionButtonsPanel.add(createActionButton("Search", PRIMARY));
        
        actionsPanel.add(actionsTitle);
        actionsPanel.add(actionButtonsPanel);
        
        // Add all sections to home panel
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 20));
        centerPanel.setOpaque(false);
        centerPanel.add(welcomePanel);
        centerPanel.add(actionsPanel);
        
        homePanel.add(statsPanel, BorderLayout.NORTH);
        homePanel.add(centerPanel, BorderLayout.CENTER);
        
        return homePanel;
    }
    
    private JPanel createFeaturesPanel() {
        JPanel featuresPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background
                g2d.setColor(BACKGROUND);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        
        featuresPanel.setLayout(new GridLayout(2, 3, 20, 20));
        featuresPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Add feature cards
        featuresPanel.add(createFeatureCard("Add Book", "Add new books to your library inventory", ACCENT, "➕"));
        featuresPanel.add(createFeatureCard("Search Books", "Find books by title, author, or category", PRIMARY, "🔍"));
        featuresPanel.add(createFeatureCard("Issue Book", "Issue books to library members", ACCENT_SECONDARY, "📤"));
        featuresPanel.add(createFeatureCard("Return Book", "Process returned books", ACCENT_TERTIARY, "📥"));
        featuresPanel.add(createFeatureCard("Reports", "Generate and view library reports", PRIMARY, "📊"));
        featuresPanel.add(createFeatureCard("Settings", "Configure system settings", TEXT_SECONDARY, "⚙️"));
        
        return featuresPanel;
    }
    
    private JPanel createFeatureCard(String title, String description, Color accentColor, String icon) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw card background
                g2d.setColor(CARD_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Draw accent line at top
                g2d.setColor(accentColor);
                g2d.fillRoundRect(0, 0, getWidth(), 10, 10, 10);
                
                // Draw shadow
                for (int i = 0; i < SHADOW_SIZE; i++) {
                    g2d.setColor(new Color(0, 0, 0, 5 - i / 2));
                    g2d.drawRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 20, 20);
                }
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Icon
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 36));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Description
        JLabel descLabel = new JLabel("<html><div style='text-align: center;'>" + description + "</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Add components to card
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setOpaque(false);
        centerPanel.add(titleLabel, BorderLayout.NORTH);
        centerPanel.add(descLabel, BorderLayout.CENTER);
        
        card.add(iconLabel, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        
        // Add hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createEmptyBorder(15, 15, 25, 25));
                card.repaint();
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                card.repaint();
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                // Handle click based on title
                switch (title) {
                    case "Add Book":
                        new AddBookForm();
                        break;
                    case "Search Books":
                        String keyword = JOptionPane.showInputDialog(MainFrame.this, "Enter search keyword:");
                        if (keyword != null && !keyword.trim().isEmpty()) {
                            // Search functionality would go here
                            JOptionPane.showMessageDialog(MainFrame.this, "Searching for: " + keyword);
                        }
                        break;
                    case "Issue Book":
                        new IssueBookForm();
                        break;
                    case "Return Book":
                        new ReturnBookForm();
                        break;
                    case "Reports":
                        new ReportForm();
                        break;
                    case "Settings":
                        JOptionPane.showMessageDialog(MainFrame.this, "Settings feature coming soon!");
                        break;
                }
            }
        });
        
        return card;
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(CARD_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                for (int i = 0; i < SHADOW_SIZE; i++) {
                    g2d.setColor(new Color(0, 0, 0, 5 - i / 2));
                    g2d.drawRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 15, 15);
                }
                g2d.dispose();
            }
        };
        card.setLayout(new BorderLayout(10, 5));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        card.setPreferredSize(new Dimension(200, 100));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(TEXT_SECONDARY);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
    
    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw button background
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 200));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 230));
                } else {
                    g2d.setColor(color);
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Draw shadow when not pressed
                if (!getModel().isPressed()) {
                    for (int i = 0; i < 5; i++) {
                        g2d.setColor(new Color(0, 0, 0, 10 - i * 2));
                        g2d.drawRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 10, 10);
                    }
                }
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        return button;
    }
    
    private JPanel createCardPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw card background
                g2d.setColor(CARD_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Draw shadow
                for (int i = 0; i < SHADOW_SIZE; i++) {
                    g2d.setColor(new Color(0, 0, 0, 5 - i / 2));
                    g2d.drawRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 20, 20);
                }
                
                g2d.dispose();
            }
        };
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Draw status bar background
                g2d.setColor(new Color(245, 245, 245));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Draw top border
                g2d.setColor(new Color(220, 220, 220));
                g2d.drawLine(0, 0, getWidth(), 0);
                
                g2d.dispose();
            }
        };
        
        statusBar.setPreferredSize(new Dimension(getWidth(), 25));
        statusBar.setLayout(new BorderLayout());
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        
        JLabel timeLabel = new JLabel() {
            {
                // Update time every second
                Timer timer = new Timer(1000, e -> {
                    setText(String.format("%tT", new java.util.Date()));
                });
                timer.start();
            }
        };
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timeLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(timeLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    private void updateStatusLabel(String text) {
        statusLabel.setText(text);
    }
    
    private void startAnimationTimer() {
        animationTimer = new Timer(50, e -> {
            animationStep = (animationStep + 1) % 100;
            repaint();
        });
        animationTimer.start();
    }
    
    // Placeholder classes for forms
    class AddBookForm extends JDialog {
        private JTextField bookIdField, titleField, authorField, quantityField;
        private JComboBox<String> categoryBox;

        public AddBookForm() {
            super(MainFrame.this, "Add Book", true);
            setSize(500, 400);
            setLocationRelativeTo(MainFrame.this);
            setLayout(new BorderLayout(20, 20));
            
            JPanel formPanel = createCardPanel();
            formPanel.setLayout(new GridLayout(5, 2, 10, 15));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            bookIdField = new JTextField();
            titleField = new JTextField();
            authorField = new JTextField();
            quantityField = new JTextField();
            categoryBox = new JComboBox<>(new String[] {
                "Fiction", "Non-Fiction", "Science", "History", "Technology", "Arts"
            });
            
            formPanel.add(new JLabel("Book ID:"));
            formPanel.add(bookIdField);
            
            formPanel.add(new JLabel("Title:"));
            formPanel.add(titleField);
            
            formPanel.add(new JLabel("Author:"));
            formPanel.add(authorField);
            
            formPanel.add(new JLabel("Category:"));
            formPanel.add(categoryBox);
            
            formPanel.add(new JLabel("Quantity:"));
            formPanel.add(quantityField);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setOpaque(false);
            
            JButton cancelButton = createActionButton("Cancel", TEXT_SECONDARY);
            cancelButton.addActionListener(e -> dispose());
            
            JButton saveButton = createActionButton("Save", ACCENT_TERTIARY);
            saveButton.addActionListener(e -> {
                if (validateAndSave()) {
                    dispose();
                }
            });
            
            buttonPanel.add(cancelButton);
            buttonPanel.add(saveButton);
            
            add(new JLabel("Add New Book", SwingConstants.CENTER) {{
                setFont(new Font("Segoe UI", Font.BOLD, 20));
                setForeground(PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
            }}, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
            
            setVisible(true);
        }

        private boolean validateAndSave() {
            String bookId = bookIdField.getText().trim();
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();
            String quantityStr = quantityField.getText().trim();

            if (bookId.isEmpty() || title.isEmpty() || author.isEmpty() || quantityStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return false;
            }

            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be greater than 0!");
                    return false;
                }

                if (DatabaseConnection.addBook(bookId, title, author, category, quantity)) {
                    JOptionPane.showMessageDialog(this, "Book added successfully!");
                    return true;
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add book!");
                    return false;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid quantity format!");
                return false;
            }
        }
    }
    
    class IssueBookForm extends JDialog {
        private JTextField bookIdField, memberIdField, issueDateField, returnDateField;

        public IssueBookForm() {
            super(MainFrame.this, "Issue Book", true);
            setSize(500, 350);
            setLocationRelativeTo(MainFrame.this);
            setLayout(new BorderLayout(20, 20));
            
            JPanel formPanel = createCardPanel();
            formPanel.setLayout(new GridLayout(4, 2, 10, 15));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            bookIdField = new JTextField();
            memberIdField = new JTextField();
            issueDateField = new JTextField(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
            returnDateField = new JTextField();
            
            // Calculate return date (14 days from now)
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.add(java.util.Calendar.DAY_OF_MONTH, 14);
            returnDateField.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()));
            
            formPanel.add(new JLabel("Book ID:"));
            formPanel.add(bookIdField);
            
            formPanel.add(new JLabel("Member ID:"));
            formPanel.add(memberIdField);
            
            formPanel.add(new JLabel("Issue Date:"));
            formPanel.add(issueDateField);
            
            formPanel.add(new JLabel("Return Date:"));
            formPanel.add(returnDateField);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setOpaque(false);
            
            JButton cancelButton = createActionButton("Cancel", TEXT_SECONDARY);
            cancelButton.addActionListener(e -> dispose());
            
            JButton issueButton = createActionButton("Issue", ACCENT_SECONDARY);
            issueButton.addActionListener(e -> {
                if (validateAndIssue()) {
                    dispose();
                }
            });
            
            buttonPanel.add(cancelButton);
            buttonPanel.add(issueButton);
            
            add(new JLabel("Issue Book to Member", SwingConstants.CENTER) {{
                setFont(new Font("Segoe UI", Font.BOLD, 20));
                setForeground(PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
            }}, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
            
            setVisible(true);
        }

        private boolean validateAndIssue() {
            String bookId = bookIdField.getText().trim();
            String memberId = memberIdField.getText().trim();
            String issueDate = issueDateField.getText().trim();
            String returnDate = returnDateField.getText().trim();

            if (bookId.isEmpty() || memberId.isEmpty() || issueDate.isEmpty() || returnDate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return false;
            }

            if (DatabaseConnection.issueBook(bookId, memberId, issueDate, returnDate)) {
                JOptionPane.showMessageDialog(this, "Book issued successfully!");
                return true;
            } else {
                JOptionPane.showMessageDialog(this, "Failed to issue book!");
                return false;
            }
        }
    }
    
    class ReturnBookForm extends JDialog {
        private JTextField bookIdField, memberIdField, returnDateField;
        private JTable issuedBooksTable;
        private DefaultTableModel tableModel;

        public ReturnBookForm() {
            super(MainFrame.this, "Return Book", true);
            setSize(600, 400);
            setLocationRelativeTo(MainFrame.this);
            setLayout(new BorderLayout(20, 20));
            
            // Create main panel
            JPanel mainPanel = createCardPanel();
            mainPanel.setLayout(new BorderLayout(20, 20));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Create input panel
            JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
            inputPanel.setOpaque(false);
            
            bookIdField = new JTextField();
            memberIdField = new JTextField();
            returnDateField = new JTextField(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
            
            inputPanel.add(new JLabel("Book ID:"));
            inputPanel.add(bookIdField);
            inputPanel.add(new JLabel("Member ID:"));
            inputPanel.add(memberIdField);
            inputPanel.add(new JLabel("Return Date:"));
            inputPanel.add(returnDateField);
            
            // Create table for issued books
            String[] columnNames = {"Issue ID", "Book ID", "Member ID", "Issue Date", "Due Date", "Status"};
            tableModel = new DefaultTableModel(columnNames, 0);
            issuedBooksTable = new JTable(tableModel);
            JScrollPane scrollPane = new JScrollPane(issuedBooksTable);
            
            // Create button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setOpaque(false);
            
            JButton searchButton = createActionButton("Search", PRIMARY);
            JButton returnButton = createActionButton("Return Book", ACCENT_TERTIARY);
            JButton cancelButton = createActionButton("Cancel", TEXT_SECONDARY);
            
            buttonPanel.add(searchButton);
            buttonPanel.add(returnButton);
            buttonPanel.add(cancelButton);
            
            // Add components to main panel
            mainPanel.add(inputPanel, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            // Add main panel to dialog
            add(mainPanel);
            
            // Add functionality
            searchButton.addActionListener(e -> searchIssuedBooks());
            returnButton.addActionListener(e -> {
                if (validateAndReturn()) {
                    dispose();
                }
            });
            cancelButton.addActionListener(e -> dispose());
            
            setVisible(true);
        }
        
        private void searchIssuedBooks() {
            String bookId = bookIdField.getText().trim();
            String memberId = memberIdField.getText().trim();
            
            try {
                // Clear previous results
                tableModel.setRowCount(0);
                
                // Build search query
                String query = "SELECT i.issue_id, i.book_id, i.member_id, i.issue_date, i.return_date, i.status " +
                              "FROM issues i WHERE i.status = 'Issued'";
                
                if (!bookId.isEmpty()) {
                    query += " AND i.book_id = ?";
                }
                if (!memberId.isEmpty()) {
                    query += " AND i.member_id = ?";
                }
                
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement pst = con.prepareStatement(query);
                
                int paramIndex = 1;
                if (!bookId.isEmpty()) {
                    pst.setString(paramIndex++, bookId);
                }
                if (!memberId.isEmpty()) {
                    pst.setString(paramIndex, memberId);
                }
                
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("issue_id"),
                        rs.getString("book_id"),
                        rs.getString("member_id"),
                        rs.getDate("issue_date"),
                        rs.getDate("return_date"),
                        rs.getString("status")
                    });
                }
                
                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No issued books found matching your criteria!");
                }
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error searching issued books: " + ex.getMessage());
            }
        }

        private boolean validateAndReturn() {
            int selectedRow = issuedBooksTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a book to return!");
                return false;
            }

            String bookId = (String) tableModel.getValueAt(selectedRow, 1);
            String memberId = (String) tableModel.getValueAt(selectedRow, 2);
            String returnDate = returnDateField.getText().trim();

            if (returnDate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a return date!");
                return false;
            }

            try {
                // Calculate fine if overdue
                java.sql.Date dueDate = (java.sql.Date) tableModel.getValueAt(selectedRow, 4);
                java.sql.Date actualReturnDate = java.sql.Date.valueOf(returnDate);
                double fine = 0;
                
                if (actualReturnDate.after(dueDate)) {
                    long daysOverdue = (actualReturnDate.getTime() - dueDate.getTime()) / (1000 * 60 * 60 * 24);
                    fine = daysOverdue * 2.0; // $2 per day fine
                }

                if (fine > 0) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                        String.format("Book is overdue by %.0f days. Fine amount: $%.2f\nDo you want to proceed?", 
                        fine/2, fine),
                        "Overdue Book",
                        JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) {
                        return false;
                    }
                }

                if (DatabaseConnection.returnBook(bookId, memberId, returnDate)) {
                    JOptionPane.showMessageDialog(this, 
                        fine > 0 ? 
                        String.format("Book returned successfully! Fine amount: $%.2f", fine) :
                        "Book returned successfully!");
                    return true;
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to return book!");
                    return false;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error returning book: " + ex.getMessage());
                return false;
            }
        }
    }
    
    class ReportForm extends JDialog {
        public ReportForm() {
            super(MainFrame.this, "Reports", true);
            setSize(700, 500);
            setLocationRelativeTo(MainFrame.this);
            setLayout(new BorderLayout(20, 20));
            
            JTabbedPane tabbedPane = new JTabbedPane();
            tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            
            // Books Report Tab
            JPanel booksPanel = createCardPanel();
            booksPanel.setLayout(new BorderLayout());
            booksPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            String[] bookColumns = {"ID", "Title", "Author", "Category", "Quantity", "Available"};
            DefaultTableModel bookModel = new DefaultTableModel(bookColumns, 0);
            JTable booksTable = new JTable(bookModel);
            booksTable.setRowHeight(30);
            booksTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            booksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            // Load books data
            try {
                ResultSet rs = DatabaseConnection.getAllBooks();
                while (rs.next()) {
                    bookModel.addRow(new Object[]{
                        rs.getString("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity"),
                        rs.getInt("available")
                    });
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage());
            }
            
            JScrollPane booksScroll = new JScrollPane(booksTable);
            booksPanel.add(booksScroll, BorderLayout.CENTER);
            
            // Issues Report Tab
            JPanel issuesPanel = createCardPanel();
            issuesPanel.setLayout(new BorderLayout());
            issuesPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            String[] issueColumns = {"Issue ID", "Book ID", "Member ID", "Issue Date", "Return Date", "Status"};
            DefaultTableModel issueModel = new DefaultTableModel(issueColumns, 0);
            JTable issuesTable = new JTable(issueModel);
            issuesTable.setRowHeight(30);
            issuesTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            issuesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            // Load issues data
            try {
                ResultSet rs = DatabaseConnection.getAllIssues();
                while (rs.next()) {
                    issueModel.addRow(new Object[]{
                        rs.getInt("issue_id"),
                        rs.getString("book_id"),
                        rs.getString("member_id"),
                        rs.getDate("issue_date"),
                        rs.getDate("return_date"),
                        rs.getString("status")
                    });
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error loading issues: " + e.getMessage());
            }
            
            JScrollPane issuesScroll = new JScrollPane(issuesTable);
            issuesPanel.add(issuesScroll, BorderLayout.CENTER);
            
            // Members Report Tab
            JPanel membersPanel = createCardPanel();
            membersPanel.setLayout(new BorderLayout());
            membersPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            String[] memberColumns = {"Member ID", "Name", "Email", "Phone"};
            DefaultTableModel memberModel = new DefaultTableModel(memberColumns, 0);
            JTable membersTable = new JTable(memberModel);
            membersTable.setRowHeight(30);
            membersTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            membersTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            // Load members data
            try {
                ResultSet rs = DatabaseConnection.getAllMembers();
                while (rs.next()) {
                    memberModel.addRow(new Object[]{
                        rs.getString("member_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone")
                    });
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error loading members: " + e.getMessage());
            }
            
            JScrollPane membersScroll = new JScrollPane(membersTable);
            membersPanel.add(membersScroll, BorderLayout.CENTER);
            
            tabbedPane.addTab("Books", booksPanel);
            tabbedPane.addTab("Issues", issuesPanel);
            tabbedPane.addTab("Members", membersPanel);
            
            add(new JLabel("Library Reports", SwingConstants.CENTER) {{
                setFont(new Font("Segoe UI", Font.BOLD, 20));
                setForeground(PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
            }}, BorderLayout.NORTH);
            add(tabbedPane, BorderLayout.CENTER);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setOpaque(false);
            
            JButton printButton = createActionButton("Print", PRIMARY);
            printButton.addActionListener(e -> {
                JOptionPane.showMessageDialog(this, "Printing report...");
            });
            
            JButton closeButton = createActionButton("Close", TEXT_SECONDARY);
            closeButton.addActionListener(e -> dispose());
            
            buttonPanel.add(printButton);
            buttonPanel.add(closeButton);
            add(buttonPanel, BorderLayout.SOUTH);
            
            setVisible(true);
        }
    }
    
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(20, 20));
        searchPanel.setBackground(BACKGROUND);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search input panel
        JPanel inputPanel = createCardPanel();
        inputPanel.setLayout(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField searchField = new JTextField();
        JComboBox<String> searchTypeBox = new JComboBox<>(new String[]{"Title", "Author", "Category", "Book ID"});
        JButton searchButton = createActionButton("Search", PRIMARY);
        JButton clearButton = createActionButton("Clear", TEXT_SECONDARY);

        inputPanel.add(new JLabel("Search Type:"));
        inputPanel.add(searchTypeBox);
        inputPanel.add(new JLabel("Search Term:"));
        inputPanel.add(searchField);
        inputPanel.add(searchButton);
        inputPanel.add(clearButton);

        // Results panel
        JPanel resultsPanel = createCardPanel();
        resultsPanel.setLayout(new BorderLayout());
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columnNames = {"Book ID", "Title", "Author", "Category", "Available", "Total"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable resultsTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(resultsTable);

        resultsPanel.add(scrollPane, BorderLayout.CENTER);

        // Add search functionality
        searchButton.addActionListener(e -> {
            String searchTerm = searchField.getText().trim();
            String searchType = (String) searchTypeBox.getSelectedItem();
            
            if (searchTerm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a search term!");
                return;
            }

            try {
                // Clear previous results
                model.setRowCount(0);
                
                // Build search query
                String query = "SELECT * FROM books WHERE ";
                switch (searchType) {
                    case "Title":
                        query += "LOWER(title) LIKE LOWER(?)";
                        break;
                    case "Author":
                        query += "LOWER(author) LIKE LOWER(?)";
                        break;
                    case "Category":
                        query += "LOWER(category) LIKE LOWER(?)";
                        break;
                    case "Book ID":
                        query += "book_id = ?";
                        break;
                }
                
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, "%" + searchTerm + "%");
                
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("available"),
                        rs.getInt("quantity")
                    });
                }
                
                if (model.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No books found matching your search criteria!");
                }
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error searching books: " + ex.getMessage());
            }
        });

        clearButton.addActionListener(e -> {
            searchField.setText("");
            model.setRowCount(0);
        });

        searchPanel.add(inputPanel, BorderLayout.NORTH);
        searchPanel.add(resultsPanel, BorderLayout.CENTER);

        return searchPanel;
    }
    
    private JPanel createReportsPanel() {
        JPanel reportsPanel = new JPanel(new BorderLayout(20, 20));
        reportsPanel.setBackground(BACKGROUND);
        reportsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Report type selection
        JPanel controlPanel = createCardPanel();
        controlPanel.setLayout(new GridLayout(2, 2, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JComboBox<String> reportTypeBox = new JComboBox<>(new String[]{
            "All Books", "Issued Books", "Overdue Books", "Member Activity"
        });
        JButton generateButton = createActionButton("Generate Report", PRIMARY);
        JButton exportButton = createActionButton("Export to CSV", ACCENT_SECONDARY);

        controlPanel.add(new JLabel("Report Type:"));
        controlPanel.add(reportTypeBox);
        controlPanel.add(generateButton);
        controlPanel.add(exportButton);

        // Results panel
        JPanel resultsPanel = createCardPanel();
        resultsPanel.setLayout(new BorderLayout());
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTable resultsTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        resultsPanel.add(scrollPane, BorderLayout.CENTER);

        // Add report generation functionality
        generateButton.addActionListener(e -> {
            String reportType = (String) reportTypeBox.getSelectedItem();
            try {
                String query = "";
                String[] columnNames = {};
                
                switch (reportType) {
                    case "All Books":
                        query = "SELECT book_id, title, author, category, available, quantity FROM books ORDER BY title";
                        columnNames = new String[]{"Book ID", "Title", "Author", "Category", "Available", "Total"};
                        break;
                    case "Issued Books":
                        query = "SELECT i.issue_id, b.title, m.name, i.issue_date, i.return_date, i.status " +
                               "FROM issues i JOIN books b ON i.book_id = b.book_id " +
                               "JOIN members m ON i.member_id = m.member_id " +
                               "WHERE i.status = 'Issued' ORDER BY i.issue_date";
                        columnNames = new String[]{"Issue ID", "Book Title", "Member Name", "Issue Date", "Due Date", "Status"};
                        break;
                    case "Overdue Books":
                        query = "SELECT i.issue_id, b.title, m.name, i.issue_date, i.return_date, " +
                               "ROUND(SYSDATE - i.return_date) as days_overdue " +
                               "FROM issues i JOIN books b ON i.book_id = b.book_id " +
                               "JOIN members m ON i.member_id = m.member_id " +
                               "WHERE i.status = 'Issued' AND SYSDATE > i.return_date " +
                               "ORDER BY days_overdue DESC";
                        columnNames = new String[]{"Issue ID", "Book Title", "Member Name", "Issue Date", "Due Date", "Days Overdue"};
                        break;
                    case "Member Activity":
                        query = "SELECT m.member_id, m.name, COUNT(i.issue_id) as total_issues, " +
                               "SUM(CASE WHEN i.status = 'Issued' THEN 1 ELSE 0 END) as current_issues " +
                               "FROM members m LEFT JOIN issues i ON m.member_id = i.member_id " +
                               "GROUP BY m.member_id, m.name ORDER BY total_issues DESC";
                        columnNames = new String[]{"Member ID", "Name", "Total Issues", "Current Issues"};
                        break;
                }

                Connection con = DatabaseConnection.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(query);

                DefaultTableModel model = new DefaultTableModel(columnNames, 0);
                while (rs.next()) {
                    Object[] row = new Object[columnNames.length];
                    for (int i = 0; i < columnNames.length; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    model.addRow(row);
                }

                resultsTable.setModel(model);
                
                // Auto-resize columns
                for (int i = 0; i < resultsTable.getColumnCount(); i++) {
                    resultsTable.getColumnModel().getColumn(i).setPreferredWidth(150);
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
            }
        });

        // Add export functionality
        exportButton.addActionListener(e -> {
            if (resultsTable.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No data to export!");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Report");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    java.io.File file = fileChooser.getSelectedFile();
                    if (!file.getName().toLowerCase().endsWith(".csv")) {
                        file = new java.io.File(file.getAbsolutePath() + ".csv");
                    }

                    java.io.FileWriter writer = new java.io.FileWriter(file);
                    
                    // Write headers
                    for (int i = 0; i < resultsTable.getColumnCount(); i++) {
                        writer.write(resultsTable.getColumnName(i));
                        if (i < resultsTable.getColumnCount() - 1) {
                            writer.write(",");
                        }
                    }
                    writer.write("\n");

                    // Write data
                    for (int i = 0; i < resultsTable.getRowCount(); i++) {
                        for (int j = 0; j < resultsTable.getColumnCount(); j++) {
                            Object value = resultsTable.getValueAt(i, j);
                            writer.write(value != null ? value.toString() : "");
                            if (j < resultsTable.getColumnCount() - 1) {
                                writer.write(",");
                            }
                        }
                        writer.write("\n");
                    }

                    writer.close();
                    JOptionPane.showMessageDialog(this, "Report exported successfully!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error exporting report: " + ex.getMessage());
                }
            }
        });

        reportsPanel.add(controlPanel, BorderLayout.NORTH);
        reportsPanel.add(resultsPanel, BorderLayout.CENTER);

        return reportsPanel;
    }
    
    private JPanel createMemberPanel() {
        JPanel memberPanel = new JPanel(new BorderLayout(20, 20));
        memberPanel.setBackground(BACKGROUND);
        memberPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Control panel
        JPanel controlPanel = createCardPanel();
        controlPanel.setLayout(new GridLayout(1, 2, 10, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton addMemberButton = createActionButton("Add New Member", PRIMARY);
        JButton refreshButton = createActionButton("Refresh", ACCENT_SECONDARY);

        controlPanel.add(addMemberButton);
        controlPanel.add(refreshButton);

        // Members table
        JPanel tablePanel = createCardPanel();
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columnNames = {"Member ID", "Name", "Email", "Phone", "Total Issues", "Current Issues"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable membersTable = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(membersTable);

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Add components to main panel
        memberPanel.add(controlPanel, BorderLayout.NORTH);
        memberPanel.add(tablePanel, BorderLayout.CENTER);

        // Add functionality
        addMemberButton.addActionListener(e -> {
            new AddMemberDialog(this, model);
        });

        refreshButton.addActionListener(e -> {
            refreshMembersTable(model);
        });

        // Initial load
        refreshMembersTable(model);

        return memberPanel;
    }

    private void refreshMembersTable(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            Connection con = DatabaseConnection.getConnection();
            String query = "SELECT m.*, " +
                          "COUNT(i.issue_id) as total_issues, " +
                          "SUM(CASE WHEN i.status = 'Issued' THEN 1 ELSE 0 END) as current_issues " +
                          "FROM members m LEFT JOIN issues i ON m.member_id = i.member_id " +
                          "GROUP BY m.member_id, m.name, m.email, m.phone " +
                          "ORDER BY m.name";
            
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("member_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getInt("total_issues"),
                    rs.getInt("current_issues")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading members: " + ex.getMessage());
        }
    }

    class AddMemberDialog extends JDialog {
        private JTextField memberIdField, nameField, emailField, phoneField;
        private DefaultTableModel model;

        public AddMemberDialog(Frame parent, DefaultTableModel model) {
            super(parent, "Add New Member", true);
            this.model = model;
            
            setSize(400, 300);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout(20, 20));
            
            JPanel formPanel = createCardPanel();
            formPanel.setLayout(new GridLayout(5, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            memberIdField = new JTextField();
            nameField = new JTextField();
            emailField = new JTextField();
            phoneField = new JTextField();
            
            formPanel.add(new JLabel("Member ID:"));
            formPanel.add(memberIdField);
            formPanel.add(new JLabel("Name:"));
            formPanel.add(nameField);
            formPanel.add(new JLabel("Email:"));
            formPanel.add(emailField);
            formPanel.add(new JLabel("Phone:"));
            formPanel.add(phoneField);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setOpaque(false);
            
            JButton cancelButton = createActionButton("Cancel", TEXT_SECONDARY);
            JButton saveButton = createActionButton("Save", PRIMARY);
            
            buttonPanel.add(cancelButton);
            buttonPanel.add(saveButton);
            
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
            
            saveButton.addActionListener(e -> {
                if (validateAndSave()) {
                    dispose();
                }
            });
            
            cancelButton.addActionListener(e -> dispose());
            
            setVisible(true);
        }
        
        private boolean validateAndSave() {
            String memberId = memberIdField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            
            if (memberId.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return false;
            }
            
            // Validate email format
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address!");
                return false;
            }
            
            // Validate phone format
            if (!phone.matches("^\\d{10}$")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid 10-digit phone number!");
                return false;
            }
            
            try {
                Connection con = DatabaseConnection.getConnection();
                String query = "INSERT INTO members (member_id, name, email, phone) VALUES (?, ?, ?, ?)";
                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, memberId);
                pst.setString(2, name);
                pst.setString(3, email);
                pst.setString(4, phone);
                
                if (pst.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Member added successfully!");
                    model.addRow(new Object[]{memberId, name, email, phone, 0, 0});
                    return true;
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add member!");
                    return false;
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding member: " + ex.getMessage());
                return false;
            }
        }
    }
    
    private JPanel createAddBookPanel() {
        JPanel addBookPanel = new JPanel(new BorderLayout(20, 20));
        addBookPanel.setBackground(BACKGROUND);
        addBookPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Create form panel
        JPanel formPanel = createCardPanel();
        formPanel.setLayout(new GridLayout(5, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField bookIdField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JComboBox<String> categoryBox = new JComboBox<>(new String[] {
            "Fiction", "Non-Fiction", "Science", "History", "Technology", "Arts"
        });
        JTextField quantityField = new JTextField();

        formPanel.add(new JLabel("Book ID:"));
        formPanel.add(bookIdField);
        
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryBox);
        
        formPanel.add(new JLabel("Quantity:"));
        formPanel.add(quantityField);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        JButton clearButton = createActionButton("Clear", TEXT_SECONDARY);
        JButton saveButton = createActionButton("Save", ACCENT_TERTIARY);

        buttonPanel.add(clearButton);
        buttonPanel.add(saveButton);

        // Add functionality
        clearButton.addActionListener(e -> {
            bookIdField.setText("");
            titleField.setText("");
            authorField.setText("");
            categoryBox.setSelectedIndex(0);
            quantityField.setText("");
        });

        saveButton.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();
            String quantityStr = quantityField.getText().trim();

            if (bookId.isEmpty() || title.isEmpty() || author.isEmpty() || quantityStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be greater than 0!");
                    return;
                }

                if (DatabaseConnection.addBook(bookId, title, author, category, quantity)) {
                    JOptionPane.showMessageDialog(this, "Book added successfully!");
                    clearButton.doClick();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add book!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity format!");
            }
        });

        addBookPanel.add(formPanel, BorderLayout.CENTER);
        addBookPanel.add(buttonPanel, BorderLayout.SOUTH);

        return addBookPanel;
    }

    private JPanel createIssueBookPanel() {
        JPanel issueBookPanel = new JPanel(new BorderLayout(20, 20));
        issueBookPanel.setBackground(BACKGROUND);
        issueBookPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Create form panel
        JPanel formPanel = createCardPanel();
        formPanel.setLayout(new GridLayout(4, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField bookIdField = new JTextField();
        JTextField memberIdField = new JTextField();
        JTextField issueDateField = new JTextField(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        JTextField returnDateField = new JTextField();

        // Calculate return date (14 days from now)
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_MONTH, 14);
        returnDateField.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()));

        formPanel.add(new JLabel("Book ID:"));
        formPanel.add(bookIdField);
        formPanel.add(new JLabel("Member ID:"));
        formPanel.add(memberIdField);
        formPanel.add(new JLabel("Issue Date:"));
        formPanel.add(issueDateField);
        formPanel.add(new JLabel("Return Date:"));
        formPanel.add(returnDateField);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        JButton clearButton = createActionButton("Clear", TEXT_SECONDARY);
        JButton issueButton = createActionButton("Issue", ACCENT_SECONDARY);

        buttonPanel.add(clearButton);
        buttonPanel.add(issueButton);

        // Add functionality
        clearButton.addActionListener(e -> {
            bookIdField.setText("");
            memberIdField.setText("");
            issueDateField.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
            cal.add(java.util.Calendar.DAY_OF_MONTH, 14);
            returnDateField.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()));
        });

        issueButton.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            String memberId = memberIdField.getText().trim();
            String issueDate = issueDateField.getText().trim();
            String returnDate = returnDateField.getText().trim();

            if (bookId.isEmpty() || memberId.isEmpty() || issueDate.isEmpty() || returnDate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            if (DatabaseConnection.issueBook(bookId, memberId, issueDate, returnDate)) {
                JOptionPane.showMessageDialog(this, "Book issued successfully!");
                clearButton.doClick();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to issue book!");
            }
        });

        issueBookPanel.add(formPanel, BorderLayout.CENTER);
        issueBookPanel.add(buttonPanel, BorderLayout.SOUTH);

        return issueBookPanel;
    }

    private JPanel createReturnBookPanel() {
        JPanel returnBookPanel = new JPanel(new BorderLayout(20, 20));
        returnBookPanel.setBackground(BACKGROUND);
        returnBookPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Create input panel
        JPanel inputPanel = createCardPanel();
        inputPanel.setLayout(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField bookIdField = new JTextField();
        JTextField memberIdField = new JTextField();
        JTextField returnDateField = new JTextField(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));

        inputPanel.add(new JLabel("Book ID:"));
        inputPanel.add(bookIdField);
        inputPanel.add(new JLabel("Member ID:"));
        inputPanel.add(memberIdField);
        inputPanel.add(new JLabel("Return Date:"));
        inputPanel.add(returnDateField);

        // Create table for issued books
        String[] columnNames = {"Issue ID", "Book ID", "Member ID", "Issue Date", "Due Date", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable issuedBooksTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(issuedBooksTable);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        JButton searchButton = createActionButton("Search", PRIMARY);
        JButton returnButton = createActionButton("Return Book", ACCENT_TERTIARY);
        JButton clearButton = createActionButton("Clear", TEXT_SECONDARY);

        buttonPanel.add(clearButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(returnButton);

        // Add functionality
        searchButton.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            String memberId = memberIdField.getText().trim();
            
            try {
                // Clear previous results
                tableModel.setRowCount(0);
                
                // Build search query
                String query = "SELECT i.issue_id, i.book_id, i.member_id, i.issue_date, i.return_date, i.status " +
                              "FROM issues i WHERE i.status = 'Issued'";
                
                if (!bookId.isEmpty()) {
                    query += " AND i.book_id = ?";
                }
                if (!memberId.isEmpty()) {
                    query += " AND i.member_id = ?";
                }
                
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement pst = con.prepareStatement(query);
                
                int paramIndex = 1;
                if (!bookId.isEmpty()) {
                    pst.setString(paramIndex++, bookId);
                }
                if (!memberId.isEmpty()) {
                    pst.setString(paramIndex, memberId);
                }
                
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("issue_id"),
                        rs.getString("book_id"),
                        rs.getString("member_id"),
                        rs.getDate("issue_date"),
                        rs.getDate("return_date"),
                        rs.getString("status")
                    });
                }
                
                if (tableModel.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(this, "No issued books found matching your criteria!");
                }
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error searching issued books: " + ex.getMessage());
            }
        });

        returnButton.addActionListener(e -> {
            int selectedRow = issuedBooksTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a book to return!");
                return;
            }

            String bookId = (String) tableModel.getValueAt(selectedRow, 1);
            String memberId = (String) tableModel.getValueAt(selectedRow, 2);
            String returnDate = returnDateField.getText().trim();

            if (returnDate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a return date!");
                return;
            }

            try {
                // Calculate fine if overdue
                java.sql.Date dueDate = (java.sql.Date) tableModel.getValueAt(selectedRow, 4);
                java.sql.Date actualReturnDate = java.sql.Date.valueOf(returnDate);
                double fine = 0;
                
                if (actualReturnDate.after(dueDate)) {
                    long daysOverdue = (actualReturnDate.getTime() - dueDate.getTime()) / (1000 * 60 * 60 * 24);
                    fine = daysOverdue * 2.0; // $2 per day fine
                }

                if (fine > 0) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                        String.format("Book is overdue by %.0f days. Fine amount: $%.2f\nDo you want to proceed?", 
                        fine/2, fine),
                        "Overdue Book",
                        JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }

                if (DatabaseConnection.returnBook(bookId, memberId, returnDate)) {
                    JOptionPane.showMessageDialog(this, 
                        fine > 0 ? 
                        String.format("Book returned successfully! Fine amount: $%.2f", fine) :
                        "Book returned successfully!");
                    searchButton.doClick(); // Refresh the table
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to return book!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error returning book: " + ex.getMessage());
            }
        });

        clearButton.addActionListener(e -> {
            bookIdField.setText("");
            memberIdField.setText("");
            returnDateField.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
            tableModel.setRowCount(0);
        });

        returnBookPanel.add(inputPanel, BorderLayout.NORTH);
        returnBookPanel.add(scrollPane, BorderLayout.CENTER);
        returnBookPanel.add(buttonPanel, BorderLayout.SOUTH);

        return returnBookPanel;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame());
    }

    // Add this method to fetch and update the dashboard counts
    private void updateDashboardCounts() {
        try {
            // Total Books
            String totalBooksQuery = "SELECT COUNT(*) FROM books";
            PreparedStatement pst1 = DatabaseConnection.getConnection().prepareStatement(totalBooksQuery);
            ResultSet rs1 = pst1.executeQuery();
            if (rs1.next()) {
                totalBooksLabel.setText(String.valueOf(rs1.getInt(1)));
            }
            // Books Issued
            String booksIssuedQuery = "SELECT COUNT(*) FROM issues WHERE status = 'Issued'";
            PreparedStatement pst2 = DatabaseConnection.getConnection().prepareStatement(booksIssuedQuery);
            ResultSet rs2 = pst2.executeQuery();
            if (rs2.next()) {
                booksIssuedLabel.setText(String.valueOf(rs2.getInt(1)));
            }
            // Members
            String membersQuery = "SELECT COUNT(*) FROM members";
            PreparedStatement pst3 = DatabaseConnection.getConnection().prepareStatement(membersQuery);
            ResultSet rs3 = pst3.executeQuery();
            if (rs3.next()) {
                membersLabel.setText(String.valueOf(rs3.getInt(1)));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error updating dashboard: " + e.getMessage());
        }
    }
}