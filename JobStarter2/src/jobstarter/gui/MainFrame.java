package jobstarter.gui;

import java.awt.*;

import java.time.LocalDateTime;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import jobstarter.model.*;
import jobstarter.repository.*;
import jobstarter.service.*;
import java.awt.event.ActionListener;
import java.awt.event.FocusListener;
import java.awt.event.ActionEvent;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;


public class MainFrame extends JFrame {

    // ========== COLORS ==========
    public static final Color MAROON = new Color(128, 0, 0);
    public static final Color MAROON_DARK = new Color(100, 0, 0);
    public static final Color GOLD = new Color(218, 165, 32);
    public static final Color BG_LIGHT = new Color(245, 245, 245);
    public static final Color BG = new Color(250, 250, 250);   // light background
    public static final Color BORDER = new Color(200, 200, 200); // gray border


    // ========== REPOSITORIES ==========
    private UserRepository userRepository;
    private JobRepository jobRepository;
    private ApplicationRepository applicationRepository;

    // ========== SERVICES ==========
    private UserService userService;
    private JobService jobService;
    private ApplicationService applicationService;

    // ========== LAYOUT ==========
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private User currentUser = LoginFrame.loggedUser;

    // ========== TABS ==========
    private JPanel dashboardPanel, jobsPanel, matchingPanel,
            applicationsPanel, historyPanel, employerPanel, profilePanel;
    

    public MainFrame() {
        initRepositories();
        initServices();
        
        if(!applicationRepository.loadApplications() || !jobRepository.loadJobs() || !userRepository.loadUsers()) {
			JOptionPane.showMessageDialog(this, "Failed to load data from the database. Please check your connection.", "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}
        
        currentUser = userService.login("maria@student.edu", "password123");
        
        
        if (currentUser == null) {
            JOptionPane.showMessageDialog(profilePanel, "Please login first.");
            LoginFrame.main(null); // Show login frame
            dispose(); // Close main frame
            return; // Exit constructor to prevent showing main frame without login
        }

        initComponents();
        
        setTitle("JobStarter — Student OJT Employment System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initRepositories() {
        userRepository = new UserRepository();
        jobRepository = new JobRepository();
        applicationRepository = new ApplicationRepository();
    }

    private void initServices() {
        userService = new UserService(userRepository);
        jobService = new JobService(jobRepository);
        applicationService = new ApplicationService(
                applicationRepository,
                jobRepository,
                userRepository);
    }

    // ========== MAIN GUI SETUP ==========
    private void initComponents() {
        JPanel header = createHeader();
        JPanel sideBar = createSideBar();

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        dashboardPanel = createDashboardPanel();
        jobsPanel = createJobsPanel();
        matchingPanel = createMatchingPanel();
        applicationsPanel = createApplicationsPanel();
        historyPanel = createHistoryPanel();
        employerPanel = createEmployerPanel();
        profilePanel = createProfilePanel();

        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(jobsPanel, "JOBS");
        contentPanel.add(matchingPanel, "MATCHING");
        contentPanel.add(applicationsPanel, "APPLICATIONS");
        contentPanel.add(historyPanel, "HISTORY");
        contentPanel.add(employerPanel, "EMPLOYER");
        contentPanel.add(profilePanel, "PROFILE");

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(sideBar, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        getContentPane().add(mainPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "DASHBOARD");
    }

    // ========== HEADER ==========
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MAROON);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel titleLbl = new JLabel("JobStarter");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLbl.setForeground(Color.WHITE);

        JLabel subLbl = new JLabel("Student OJT Employment System");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(new Color(200, 200, 200));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(titleLbl);
        titleBlock.add(Box.createVerticalStrut(2));
        titleBlock.add(subLbl);

        String userName = (currentUser != null) ? currentUser.getName() : "Guest";
        JLabel userLbl = new JLabel("Logged in as: " + userName);
        userLbl.setForeground(Color.WHITE);

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));

        JPanel rightBlock = new JPanel(new BorderLayout());
        rightBlock.setOpaque(false);
        rightBlock.add(userLbl, BorderLayout.CENTER);
        rightBlock.add(exitButton, BorderLayout.SOUTH);

        header.add(titleBlock, BorderLayout.WEST);
        header.add(rightBlock, BorderLayout.EAST);

        return header;
    }

    // ========== SIDEBAR ==========
    private JPanel createSideBar() {
        JPanel sideBar = new JPanel();
        sideBar.setLayout(new BoxLayout(sideBar, BoxLayout.Y_AXIS));
        sideBar.setBackground(MAROON_DARK);
        sideBar.setBorder(new EmptyBorder(10, 10, 10, 10));
        sideBar.setPreferredSize(new Dimension(200, 0));

        JLabel menuTitle = new JLabel("MENU");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        menuTitle.setForeground(GOLD);
        menuTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sideBar.add(menuTitle);
        sideBar.add(Box.createVerticalStrut(20));

        addMenuButton(sideBar, "Dashboard", "DASHBOARD");
        addMenuButton(sideBar, "Browse Jobs", "JOBS");
        addMenuButton(sideBar, "Job Matching", "MATCHING");
        addMenuButton(sideBar, "My Applications", "APPLICATIONS");
        addMenuButton(sideBar, "Job History", "HISTORY");
        addMenuButton(sideBar, "Employer Portal", "EMPLOYER");
        addMenuButton(sideBar, "My Profile", "PROFILE");

        sideBar.add(Box.createVerticalGlue());

        JButton helpBtn = new JButton("Help");
        helpBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        helpBtn.setMaximumSize(new Dimension(180, 35));
        helpBtn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "JobStarter v1.0\nStudent OJT Employment System"));
        sideBar.add(helpBtn);

        return sideBar;
    }

    private void addMenuButton(JPanel parent, String text, String panelName) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.addActionListener(e -> cardLayout.show(contentPanel, panelName));
        parent.add(btn);
        parent.add(Box.createVerticalStrut(5));
    }

 // ===== DASHBOARD PANEL =====
    private DefaultTableModel recentApplicationsModel;
    private JTable recentApplicationsTable;
    private JPanel statsPanel;

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        JLabel title = new JLabel("DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(MAROON);
        panel.add(title, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel();
        centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
        centerWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerWrapper.setBorder(new EmptyBorder(15, 20, 15, 20));

        // === Profile Summary Box ===
        JPanel profileSummary = new JPanel(new BorderLayout());
        profileSummary.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(MAROON, 2, true), "My Profile"));
        profileSummary.setBackground(Color.WHITE);
        profileSummary.setMaximumSize(new Dimension(800, 150));

        JLabel photo = new JLabel();
        photo.setPreferredSize(new Dimension(100, 120));
        photo.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        try {
            java.net.URL imgURL = getClass().getResource("/profile.jpg");
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image img = icon.getImage().getScaledInstance(100, 120, Image.SCALE_SMOOTH);
                photo.setIcon(new ImageIcon(img));
            } else {
                photo.setText("NO PHOTO");
                photo.setHorizontalAlignment(SwingConstants.CENTER);
                photo.setForeground(Color.GRAY);
            }
        } catch (Exception ex) {
            photo.setText("NO PHOTO");
            photo.setHorizontalAlignment(SwingConstants.CENTER);
            photo.setForeground(Color.GRAY);
        }
        profileSummary.add(photo, BorderLayout.WEST);

        // Profile Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(10, 10, 10, 10));

        String userName = currentUser != null ? currentUser.getName() : "Guest";
        String userEmail = currentUser != null ? currentUser.getEmail() : "N/A";
        String userProf = currentUser != null ? currentUser.getProfession() : "N/A";
        String userSkills = currentUser != null ? currentUser.getSkills() : "N/A";
        String userLoc = currentUser != null ? currentUser.getLocation() : "N/A";
        UserRole userStatus = (currentUser != null) ? currentUser.getRole() : null;

        info.add(createProfileRow("Name: ", userName));
        info.add(createProfileRow("Email: ", userEmail));
        info.add(createProfileRow("Profession: ", userProf));
        info.add(createProfileRow("Skills: ", userSkills));
        info.add(createProfileRow("Location: ", userLoc));
        info.add(createProfileRow("Status: ", String.valueOf(userStatus)));

        profileSummary.add(info, BorderLayout.CENTER);

        centerWrapper.add(profileSummary);
        centerWrapper.add(Box.createVerticalStrut(20));

        // === Refresh Button ===
        JButton refreshBtn = new JButton("🔄 Refresh Dashboard");
        refreshBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        refreshBtn.setBackground(MAROON);
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.setMaximumSize(new Dimension(200, 35));
        
        refreshBtn.addActionListener(e -> {
            refreshDashboard();
        });
        
        centerWrapper.add(refreshBtn);
        centerWrapper.add(Box.createVerticalStrut(15));

        // === Recent Applications Panel ===
        JPanel recentPanel = new JPanel(new BorderLayout());
        recentPanel.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(MAROON, 2, true), "My Applications"));
        recentPanel.setBackground(Color.WHITE);
        recentPanel.setMaximumSize(new Dimension(800, 200));

        String[] columns = {"Job Title", "Company", "Status", "Applied Date"};
        recentApplicationsModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        recentApplicationsTable = new JTable(recentApplicationsModel);
        recentApplicationsTable.setRowHeight(22);
        recentApplicationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recentApplicationsTable.getTableHeader().setBackground(MAROON);
        recentApplicationsTable.getTableHeader().setForeground(Color.WHITE);
        recentApplicationsTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Status color renderer
        recentApplicationsTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                String status = value != null ? value.toString() : "";
                switch (status) {
                    case "Pending": setBackground(Color.ORANGE); break;
                    case "Accepted": setBackground(new Color(144, 238, 144)); break;
                    case "Rejected": setBackground(new Color(255, 182, 193)); break;
                    case "Withdrawn": setBackground(Color.LIGHT_GRAY); break;
                    default: setBackground(Color.WHITE); break;
                }
                setForeground(Color.BLACK);
                setHorizontalAlignment(CENTER);
                return c;
            }
        });

        recentPanel.add(new JScrollPane(recentApplicationsTable), BorderLayout.CENTER);
        centerWrapper.add(recentPanel);
        centerWrapper.add(Box.createVerticalStrut(20));

        // === Stats Panel ===
        statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setMaximumSize(new Dimension(800, 120));
        statsPanel.setOpaque(false);
        centerWrapper.add(statsPanel);

        panel.add(centerWrapper, BorderLayout.CENTER);

        // Initial load
        refreshDashboard();

        return panel;
    }

    // === Helper: Create Profile Row ===
    private JPanel createProfileRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(5, 0));
        row.setOpaque(false);
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelLbl.setForeground(MAROON);
        JLabel valueLbl = new JLabel(value != null ? value : "N/A");
        valueLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        row.add(labelLbl, BorderLayout.WEST);
        row.add(valueLbl, BorderLayout.CENTER);
        return row;
    }

    // === Helper method for stat cards ===
    private JPanel createStatCard(String title, String value, String desc) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(GOLD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(MAROON, 1),
                new EmptyBorder(15, 15, 15, 15)));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(MAROON);

        JLabel valueLbl = new JLabel(value, SwingConstants.CENTER);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLbl.setForeground(new Color(80, 0, 0));

        JLabel descLbl = new JLabel(desc, SwingConstants.CENTER);
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        descLbl.setForeground(new Color(80, 0, 0));

        textPanel.add(titleLbl);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(valueLbl);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(descLbl);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    // === Refresh Dashboard ===
    private void refreshDashboard() {
        // Refresh Recent Applications
        recentApplicationsModel.setRowCount(0);
        if (currentUser != null) {
            try {
                List<Application> applications = applicationRepository.findByUserId(currentUser.getId());
                if (applications != null) {
                    applications.stream()
                        .filter(app -> app.getAppliedAt() != null)
                        .sorted((a, b) -> b.getAppliedAt().compareTo(a.getAppliedAt()))
                        .limit(5)
                        .forEach(app -> {
                            Job job = null;
                            try {
                                job = jobRepository.findById(app.getJobId());
                            } catch (Exception ex) { job = null; }
                            
                            String jobTitle = (job != null) ? job.getTitle() : "Unknown";
                            String company = (job != null) ? job.getCompanyName() : "Unknown";
                            String dateStr = "";
                            try {
                                dateStr = (app.getAppliedAt() != null)
                                        ? app.getAppliedAt().toString().substring(0, 10) : "";
                            } catch (Exception ex) { dateStr = ""; }

                            String statusLabel = app.getStatusLabel();

                            recentApplicationsModel.addRow(new Object[]{
                                jobTitle, company, statusLabel, dateStr
                            });
                        });
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Refresh Stats
        statsPanel.removeAll();

        // Total Jobs (OPEN only)
        int totalJobs = 0;
        try {
            totalJobs = (int) jobRepository.findAll().stream()
                    .filter(j -> "OPEN".equalsIgnoreCase(j.getStatus()))
                    .count();
        } catch (Exception ex) { totalJobs = 0; }

        int myApps = 0;
        int pendingCount = 0;
        int acceptedCount = 0;
        int rejectedCount = 0;
        int withdrawnCount = 0;

        if (currentUser != null) {
            try {
                List<Application> myApplications = applicationRepository.findByUserId(currentUser.getId());
                if (myApplications != null) {
                    myApps = myApplications.size();
                    
                    pendingCount = (int) myApplications.stream()
                            .filter(app -> "PENDING".equalsIgnoreCase(app.getStatus()))
                            .count();

                    acceptedCount = (int) myApplications.stream()
                            .filter(app -> "ACCEPTED".equalsIgnoreCase(app.getStatus()))
                            .count();

                    rejectedCount = (int) myApplications.stream()
                            .filter(app -> "REJECTED".equalsIgnoreCase(app.getStatus()))
                            .count();

                    withdrawnCount = (int) myApplications.stream()
                            .filter(app -> "WITHDRAWN".equalsIgnoreCase(app.getStatus()))
                            .count();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Match Count
        int matchCount = 0;
        if (currentUser != null) {
            try {
                String profession = currentUser.getProfession();
                String skills = currentUser.getSkills();
                if (profession != null && !profession.isEmpty()) {
                    matchCount = (int) jobRepository.findAll().stream()
                        .filter(job -> {
                            try {
                                return job.matchesProfile(profession, skills);
                            } catch (Exception ex) { return false; }
                        })
                        .count();
                }
            } catch (Exception ex) {
                matchCount = 0;
            }
        }

        // ✅ Stats with "My Applications" instead of "My Apps"
        statsPanel.add(createStatCard("Total Jobs", String.valueOf(totalJobs), "Open jobs"));
        statsPanel.add(createStatCard("My Applications", String.valueOf(myApps), "Applied"));
        statsPanel.add(createStatCard("Pending", String.valueOf(pendingCount), "Awaiting"));
        statsPanel.add(createStatCard("Withdrawn", String.valueOf(withdrawnCount), "Withdrawn"));

        statsPanel.revalidate();
        statsPanel.repaint();
    }


 // ========== BROWSE JOBS PANEL ==========
    private JPanel createJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        JLabel title = new JLabel("BROWSE JOBS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MAROON);
        panel.add(title, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel();
        centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
        centerWrapper.setBorder(new EmptyBorder(10, 15, 10, 15));

        // === Job Count Label ===
        JLabel jobCountLabel = new JLabel("Showing: 0 jobs");
        jobCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        jobCountLabel.setForeground(MAROON);

        // === Filter & Search Panel ===
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        topPanel.setMaximumSize(new Dimension(850, 45));
        topPanel.setOpaque(false);

        // Filter options
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setOpaque(false);

        // Type filter
        String[] typeOptions = {"All Types", "FULL-TIME", "PART-TIME", "OJT", "INTERNSHIP"};
        JComboBox<String> typeFilter = new JComboBox<>(typeOptions);
        typeFilter.setSelectedItem("All Types");

        // Location filter - DYNAMIC
        List<String> locationList = new java.util.ArrayList<>();
        locationList.add("All Locations");
        for (Job j : jobRepository.findAll()) {
            if (j.getLocation() != null && !locationList.contains(j.getLocation())) {
                locationList.add(j.getLocation());
            }
        }
        String[] locationOptions = locationList.toArray(new String[0]);
        JComboBox<String> locationFilter = new JComboBox<>(locationOptions);
        locationFilter.setSelectedItem("All Locations");

        // Status filter - CHANGED TO OPEN/CLOSED
        String[] statusOptions = {"All Status", "OPEN", "CLOSED"};
        JComboBox<String> statusFilter = new JComboBox<>(statusOptions);
        statusFilter.setSelectedItem("All Status");

        filterPanel.add(new JLabel("Type:"));
        filterPanel.add(typeFilter);
        filterPanel.add(new JLabel("Location:"));
        filterPanel.add(locationFilter);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilter);

        // Search field
        JTextField searchField = new JTextField("Search jobs...", 18);
        searchField.setForeground(Color.GRAY);
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search jobs...")) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search jobs...");
                    searchField.setForeground(Color.GRAY);
                }
            }
        });

        topPanel.add(filterPanel, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.EAST);
        centerWrapper.add(topPanel);
        centerWrapper.add(Box.createVerticalStrut(10));

        // === Jobs table ===
        String[] columns = {"ID", "Title", "Company", "Location", "Type", "Slots", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0 || c == 5) return Integer.class;
                return super.getColumnClass(c);
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(MAROON);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Status color renderer - UPDATED FOR OPEN/CLOSED
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (value != null) {
                    String status = value.toString().toUpperCase();
                    switch (status) {
                        case "OPEN": setBackground(new Color(144, 238, 144)); break;
                        case "CLOSED": setBackground(new Color(255, 182, 193)); break;
                        default: setBackground(Color.WHITE); break;
                    }
                }
                setForeground(Color.BLACK);
                setHorizontalAlignment(CENTER);
                return c;
            }
        });

        // Load jobs method
        Runnable loadJobs = () -> {
            tableModel.setRowCount(0);
            String typeFilterVal = (String) typeFilter.getSelectedItem();
            String locationFilterVal = (String) locationFilter.getSelectedItem();
            String statusFilterVal = (String) statusFilter.getSelectedItem();
            String searchVal = searchField.getText();

            for (Job job : jobRepository.findAll()) {
                // Type filter
                boolean matchesType = typeFilterVal.equals("All Types") || 
                    (job.getType() != null && job.getType().equalsIgnoreCase(typeFilterVal));
                
                // Location filter
                boolean matchesLocation = locationFilterVal.equals("All Locations") || 
                    (job.getLocation() != null && job.getLocation().equalsIgnoreCase(locationFilterVal));
                
                // Status filter
                boolean matchesStatus = statusFilterVal.equals("All Status") || 
                    (job.getStatus() != null && job.getStatus().equalsIgnoreCase(statusFilterVal));
                
                // Search filter
                boolean matchesSearch = true;
                if (searchVal != null && !searchVal.isEmpty() && !searchVal.equals("Search jobs...")) {
                    String searchLower = searchVal.toLowerCase();
                    matchesSearch = (job.getTitle() != null && job.getTitle().toLowerCase().contains(searchLower)) ||
                               (job.getCompanyName() != null && job.getCompanyName().toLowerCase().contains(searchLower)) ||
                               (job.getLocation() != null && job.getLocation().toLowerCase().contains(searchLower));
                }

                if (matchesType && matchesLocation && matchesStatus && matchesSearch) {
                    tableModel.addRow(new Object[]{
                        job.getId(), job.getTitle(), job.getCompanyName(),
                        job.getLocation(), job.getType(), job.getSlots(), job.getStatus()
                    });
                }
            }
            jobCountLabel.setText("Showing: " + tableModel.getRowCount() + " jobs");
        };
        loadJobs.run();

        // Filter listeners
        typeFilter.addActionListener(e -> loadJobs.run());
        locationFilter.addActionListener(e -> loadJobs.run());
        statusFilter.addActionListener(e -> loadJobs.run());
        searchField.addActionListener(e -> loadJobs.run());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setMaximumSize(new Dimension(850, 350));
        centerWrapper.add(scrollPane);

        // === Job Details box ===
        JTextArea detailsArea = new JTextArea("Select a job to see details...");
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailsArea.setBorder(BorderFactory.createTitledBorder(
                new LineBorder(MAROON, 1), "Job Details"));
        detailsArea.setPreferredSize(new Dimension(850, 130));
        centerWrapper.add(Box.createVerticalStrut(10));
        centerWrapper.add(detailsArea);

        // === Selection listener for details ===
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    int jobId = (int) tableModel.getValueAt(row, 0);
                    Job job = jobRepository.findById(jobId);
                    if (job != null) {
                        detailsArea.setText(
                            "Title: " + job.getTitle() + "\n" +
                            "Company: " + job.getCompanyName() + "\n" +
                            "Location: " + job.getLocation() + "\n" +
                            "Type: " + job.getType() + "\n" +
                            "Slots Available: " + job.getSlots() + "\n" +
                            "Status: " + job.getStatus() + "\n\n" +
                            "Industry: " + (job.getIndustry() != null ? job.getIndustry() : "N/A") + "\n" +
                            "Requirements: " + (job.getRequiredSkills() != null ? job.getRequiredSkills() : "N/A") + "\n\n" +
                            "Description:\n" + (job.getDescription() != null ? job.getDescription() : "No description available")
            );
            }
            }
            }
        });

        centerWrapper.add(Box.createVerticalStrut(10));

        // === Buttons row ===
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JButton applyBtn = new JButton("Apply Now");
        JButton refreshBtn = new JButton("Refresh");
        JButton clearBtn = new JButton("Clear Filters");

        applyBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int jobId = (int) tableModel.getValueAt(row, 0);
                Job job = jobRepository.findById(jobId);

                if (job != null && currentUser != null) {
                    // === Open Cover Letter Builder ===
                    CoverLetterBuilderDialog dialog = new CoverLetterBuilderDialog(this, currentUser, job);
                    dialog.setVisible(true);

                    String coverLetterText = dialog.getCoverLetter();
                    if (coverLetterText != null) {  // null = cancelled
                        Application app = new Application();
                        app.setUserId(currentUser.getId());
                        app.setJobId(jobId);
                        app.setStatus("PENDING");
                        app.setAppliedAt(java.time.LocalDateTime.now());
                        app.setCoverLetter(coverLetterText);   // ✅ save cover letter

                        applicationRepository.save(app);

                        JOptionPane.showMessageDialog(this,
                            "Application submitted!\n\nJob: " + job.getTitle() +
                            "\nCompany: " + job.getCompanyName(),
                            "Application Sent",
                            JOptionPane.INFORMATION_MESSAGE);

                        // Refresh dashboard so it shows the new application
                        refreshDashboard();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a job to apply for.");
            }
        });


        refreshBtn.addActionListener(e -> loadJobs.run());

        clearBtn.addActionListener(e -> {
            typeFilter.setSelectedItem("All Types");
            locationFilter.setSelectedItem("All Locations");
            statusFilter.setSelectedItem("All Status");
            searchField.setText("Search jobs...");
            searchField.setForeground(Color.GRAY);
            loadJobs.run();
        });

        btnPanel.add(applyBtn);
        btnPanel.add(refreshBtn);
        btnPanel.add(clearBtn);
        centerWrapper.add(btnPanel);

        // === Job Count Label ===
        jobCountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerWrapper.add(jobCountLabel);

        centerWrapper.add(Box.createVerticalStrut(10));

        // === Visual Stats ===
        JPanel statsChart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                long fullTime = jobRepository.findAll().stream()
                        .filter(j -> "FULL-TIME".equalsIgnoreCase(j.getType())).count();
                long partTime = jobRepository.findAll().stream()
                        .filter(j -> "PART-TIME".equalsIgnoreCase(j.getType())).count();
                long ojt = jobRepository.findAll().stream()
                        .filter(j -> "OJT".equalsIgnoreCase(j.getType())).count();
                long internship = jobRepository.findAll().stream()
                        .filter(j -> "INTERNSHIP".equalsIgnoreCase(j.getType())).count();

                g.setColor(MAROON);
                g.fillRect(50, 40, (int) fullTime * 20, 20);
                g.setColor(GOLD);
                g.fillRect(200, 40, (int) partTime * 20, 20);
                g.setColor(new Color(34, 139, 34));
                g.fillRect(350, 40, (int) ojt * 20, 20);
                g.setColor(Color.GRAY);
                g.fillRect(500, 40, (int) internship * 20, 20);

                g.setColor(Color.BLACK);
                g.drawString("Full-time: " + fullTime, 50, 35);
                g.drawString("Part-time: " + partTime, 200, 35);
                g.drawString("OJT: " + ojt, 350, 35);
                g.drawString("Internship: " + internship, 500, 35);
            }
        };

        statsChart.setPreferredSize(new Dimension(850, 80));
        statsChart.setBorder(BorderFactory.createTitledBorder("Job Type Statistics"));
        centerWrapper.add(statsChart);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

 // ========== JOB MATCHING PANEL ==========
    private JPanel createMatchingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        JLabel title = new JLabel("JOB MATCHING", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MAROON);
        panel.add(title, BorderLayout.NORTH);

        // Wrapper with padding
        JPanel centerWrapper = new JPanel(new BorderLayout(15, 15));
        centerWrapper.setBorder(new EmptyBorder(15, 15, 15, 15));

        // === Profile info at top ===
        JPanel profilePanel = new JPanel(new GridLayout(2, 2, 10, 10));
        profilePanel.setBorder(BorderFactory.createTitledBorder("Your Profile"));
        profilePanel.setBackground(Color.WHITE);
        profilePanel.add(new JLabel("Profession: " + (currentUser != null ? currentUser.getProfession() : "N/A")));
        profilePanel.add(new JLabel("Skills: " + (currentUser != null ? currentUser.getSkills() : "N/A")));
        profilePanel.add(new JLabel("Location: " + (currentUser != null ? currentUser.getLocation() : "N/A")));
        profilePanel.add(new JLabel("Experience: " + (currentUser != null ? currentUser.getExperience() : "N/A")));
        centerWrapper.add(profilePanel, BorderLayout.NORTH);

        // === Main split: job list (left) + preview (right) ===
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        // Job list with match score
        DefaultListModel<Job> listModel = new DefaultListModel<>();
        if (currentUser != null) {
            for (Job job : jobRepository.findAll()) {
                if (job.matchesProfile(currentUser.getProfession(), currentUser.getSkills())) {
                    listModel.addElement(job);
                }
            }
        }
        if (listModel.isEmpty()) {
            Job dummy = new Job();
            dummy.setTitle("No matching jobs found.");
            listModel.addElement(dummy);
        }

        JList<Job> matchList = new JList<>(listModel);
        matchList.setCellRenderer(new ListCellRenderer<Job>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends Job> list, Job job, int index, boolean isSelected, boolean cellHasFocus) {
                JPanel card = new JPanel(new BorderLayout());
                card.setBorder(new EmptyBorder(5, 5, 5, 5));
                card.setBackground(isSelected ? new Color(220, 220, 220) : Color.WHITE);
                
                int score = 0;
                try {
                    if (currentUser != null) {
                        score = job.calculateMatchScore(currentUser);
                    }
                } catch (Exception ex) { score = 0; }
                
                JLabel lbl = new JLabel(job.getTitle() + " - Match: " + score + "%");
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                card.add(lbl, BorderLayout.CENTER);
                
                return card;
            }
        });
        JScrollPane listScroll = new JScrollPane(matchList);
        splitPane.setLeftComponent(listScroll);

        // Job preview on right
        JTextArea jobPreview = new JTextArea("Select a job to see details...");
        jobPreview.setEditable(false);
        jobPreview.setLineWrap(true);
        jobPreview.setWrapStyleWord(true);
        jobPreview.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JScrollPane previewScroll = new JScrollPane(jobPreview);
        splitPane.setRightComponent(previewScroll);

        matchList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Job job = matchList.getSelectedValue();
                if (job != null && job.getId() != 0) {
                    jobPreview.setText(
                        "Title: " + job.getTitle() + "\n" +
                        "Company: " + job.getCompanyName() + "\n" +
                        "Location: " + job.getLocation() + "\n" +
                        "Type: " + job.getType() + "\n\n" +
                        "=== Description ===\n" + job.getDescription() + "\n\n" +
                        "=== Requirements ===\n" + job.getRequiredSkills()
                    );
                }
            }
        });

        centerWrapper.add(splitPane, BorderLayout.CENTER);

        // === Bottom row: Apply button + stats chart ===
        JPanel bottomPanel = new JPanel(new BorderLayout());

        JButton applyBtn = new JButton("Apply Now");
        applyBtn.setBackground(MAROON);
        applyBtn.setForeground(Color.WHITE);
        applyBtn.setFocusPainted(false);
        applyBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Apply button action - WITH COVER LETTER
        applyBtn.addActionListener(e -> {
            Job job = matchList.getSelectedValue();
            if (job == null || job.getId() == 0) {
                JOptionPane.showMessageDialog(panel, "Please select a valid job.");
                return;
            }
            

            // Check if already applied
            boolean alreadyApplied = false;
            List<Application> existingApps = applicationRepository.findByUserId(currentUser.getId());
            if (existingApps != null) {
                for (Application app : existingApps) {
                    if (app.getJobId() == job.getId()) {
                        alreadyApplied = true;
                        break;
                    }
                }
            }
            
            if (alreadyApplied) {
                JOptionPane.showMessageDialog(panel, "You have already applied to this job.");
                return;
            }

            // Show cover letter dialog
            String coverLetter = showCoverLetterDialog(job);
            
            if (coverLetter != null && !coverLetter.isEmpty()) {
                // Save application with cover letter
                Application app = new Application();
                app.setUserId(currentUser.getId());
                app.setJobId(job.getId());
                app.setCoverLetter(coverLetter);
                app.setStatus("PENDING");
                app.setAppliedAt(java.time.LocalDateTime.now());

                applicationRepository.save(app);

                JOptionPane.showMessageDialog(panel,
                    "Application submitted!\n\nJob: " + job.getTitle() + "\nCompany: " + job.getCompanyName(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

                // Refresh dashboard
                refreshDashboard();
            }
        });
        bottomPanel.add(applyBtn, BorderLayout.WEST);

        // Stats chart
        JPanel statsChart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int skillMatches = 0;
                int totalJobs = 0;
                try {
                    if (currentUser != null) {
                        skillMatches = (int) jobRepository.findAll().stream()
                            .filter(job -> job.matchesProfile(currentUser.getProfession(), currentUser.getSkills()))
                            .count();
                    }
                    totalJobs = jobRepository.findAll().size();
                } catch (Exception ex) {}

                g.setColor(MAROON);
                g.fillRect(30, 40, Math.min(skillMatches * 15, 350), 20);
                g.setColor(GOLD);
                g.fillRect(30, 80, Math.min(totalJobs * 15, 350), 20);

                g.setColor(Color.BLACK);
                g.drawString("Skill Matches: " + skillMatches, 30, 35);
                g.drawString("Total Jobs: " + totalJobs, 30, 75);
            }
        };
        statsChart.setPreferredSize(new Dimension(400, 120));
        statsChart.setBorder(BorderFactory.createTitledBorder("Match Statistics"));
        bottomPanel.add(statsChart, BorderLayout.CENTER);

        centerWrapper.add(bottomPanel, BorderLayout.SOUTH);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    // ========== COVER LETTER DIALOG ==========
    private String showCoverLetterDialog(Job job) {
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setPreferredSize(new Dimension(500, 350));
        
        JLabel header = new JLabel("Applying for: " + job.getTitle() + " at " + job.getCompanyName());
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBorder(new EmptyBorder(10, 10, 10, 10));
        inputPanel.add(header, BorderLayout.NORTH);

        // Cover letter text area
        JTextArea coverLetterArea = new JTextArea(10, 40);
        coverLetterArea.setLineWrap(true);
        coverLetterArea.setWrapStyleWord(true);
        coverLetterArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Default template
        String template = "Dear Hiring Manager,\n\n" +
            "I am writing to express my interest in the " + job.getTitle() + " position at " + job.getCompanyName() + ".\n\n" +
            "I believe my skills and experience make me a strong candidate for this role.\n\n" +
            "Sincerely,\n" + (currentUser != null ? currentUser.getName() : "Applicant");
        coverLetterArea.setText(template);

        JScrollPane scrollPane = new JScrollPane(coverLetterArea);
        inputPanel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton submitBtn = new JButton("Submit Application");
        JButton cancelBtn = new JButton("Cancel");

        submitBtn.setBackground(new Color(34, 139, 34));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);

        cancelBtn.setBackground(Color.RED);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        final String[] result = {null};

        submitBtn.addActionListener(e -> {
            result[0] = coverLetterArea.getText();
            JOptionPane.getFrameForComponent(inputPanel).dispose();
        });

        cancelBtn.addActionListener(e -> {
            result[0] = null;
            JOptionPane.getFrameForComponent(inputPanel).dispose();
        });

        btnPanel.add(submitBtn);
        btnPanel.add(cancelBtn);
        inputPanel.add(btnPanel, BorderLayout.SOUTH);

        // Show dialog
        JOptionPane.showOptionDialog(this, inputPanel, "Cover Letter", 
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, null, null);

        return result[0];
    }

    // ========== REFRESH DASHBOARD ==========
    private void refreshDashboard1() {
        // Refresh the dashboard panel if it exists
        // This will update the stats and recent applications
        try {
            // Call dashboard refresh if you have access to it
            // Otherwise just show confirmationa
        	
        } catch (Exception ex) {
            // Ignore
        }
    }


		// ========== MY APPLICATIONS PANEL ==========
		private JPanel createApplicationsPanel() {
		    JPanel panel = new JPanel(new BorderLayout());
		    panel.setBackground(BG_LIGHT);

		    JLabel title = new JLabel("MY APPLICATIONS", SwingConstants.CENTER);
		    title.setFont(new Font("Segoe UI", Font.BOLD, 20));
		    title.setForeground(MAROON);
		    panel.add(title, BorderLayout.NORTH);

		    JPanel centerWrapper = new JPanel();
		    centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
		    centerWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

		    // === Filter & Search Panel ===
		    JPanel topPanel = new JPanel(new BorderLayout(10, 5));
		    topPanel.setMaximumSize(new Dimension(800, 50));
		    topPanel.setOpaque(false);

		    // Filter combo box
		    String[] filterOptions = {"All", "Pending", "Interview", "Accepted", "Rejected", "Withdrawn"};
		    JComboBox<String> filterCombo = new JComboBox<>(filterOptions);
		    filterCombo.setSelectedItem("All");
		    
		    JLabel filterLabel = new JLabel("Filter by Status:");
		    filterLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		    
		    JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		    filterPanel.setOpaque(false);
		    filterPanel.add(filterLabel);
		    filterPanel.add(filterCombo);

		    // Search field
		    JTextField searchField = new JTextField("Search by job title...", 20);
		    searchField.setForeground(Color.GRAY);
		    searchField.addFocusListener(new FocusListener() {
		        public void focusGained(FocusEvent e) {
		            if (searchField.getText().equals("Search by job title...")) {
		                searchField.setText("");
		                searchField.setForeground(Color.BLACK);
		            }
		        }
		        public void focusLost(FocusEvent e) {
		            if (searchField.getText().isEmpty()) {
		                searchField.setText("Search by job title...");
		                searchField.setForeground(Color.GRAY);
		            }
		        }
		    });

		    topPanel.add(filterPanel, BorderLayout.WEST);
		    topPanel.add(searchField, BorderLayout.EAST);
		    centerWrapper.add(topPanel);
		    centerWrapper.add(Box.createVerticalStrut(10));

		    // === Stats Summary ===
		    JPanel statsPanel = new JPanel(new GridLayout(1, 5, 10, 10));
		    statsPanel.setMaximumSize(new Dimension(800, 60));
		    statsPanel.setOpaque(false);

		    int totalApps = 0, pendingCount = 0, interviewCount = 0, acceptedCount = 0, rejectedCount = 0;

		    if (currentUser != null) {
		        List<Application> applications = applicationRepository.findByUserId(currentUser.getId());
		        totalApps = applications.size();
		        pendingCount = (int) applications.stream().filter(a -> "PENDING".equals(a.getStatus())).count();
		        interviewCount = (int) applications.stream().filter(a -> "INTERVIEW".equals(a.getStatus())).count();
		        acceptedCount = (int) applications.stream().filter(a -> "ACCEPTED".equals(a.getStatus())).count();
		        rejectedCount = (int) applications.stream().filter(a -> "REJECTED".equals(a.getStatus())).count();
		    }

		    statsPanel.add(createStatMini("Total", totalApps, MAROON));
		    statsPanel.add(createStatMini("Pending", pendingCount, Color.ORANGE));
		    statsPanel.add(createStatMini("Interview", interviewCount, GOLD));
		    statsPanel.add(createStatMini("Accepted", acceptedCount, new Color(34, 139, 34)));
		    statsPanel.add(createStatMini("Rejected", rejectedCount, Color.RED));

		    centerWrapper.add(statsPanel);
		    centerWrapper.add(Box.createVerticalStrut(10));

		    // === Applications table ===
		    String[] columns = {"App ID", "Job Title", "Company", "Status", "Applied Date"};
		    DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
		        @Override
		        public boolean isCellEditable(int row, int col) { return false; }
		        @Override
		        public Class<?> getColumnClass(int columnIndex) {
		            if (columnIndex == 0) return Integer.class;
		            return super.getColumnClass(columnIndex);
		        }
		    };

		    JTable table = new JTable(tableModel);
		    table.setRowHeight(25);
		    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		    table.getTableHeader().setBackground(MAROON);
		    table.getTableHeader().setForeground(Color.WHITE);
		    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		    
		    // Color renderer for status column
		    table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
		        @Override
		        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
		            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
		            String status = (String) value;
		            if (status != null) {
		                switch (status) {
		                    case "Pending": setBackground(Color.ORANGE); break;
		                    case "Interview": setBackground(GOLD); break;
		                    case "Accepted": setBackground(new Color(144, 238, 144)); break;
		                    case "Rejected": setBackground(new Color(255, 182, 193)); break;
		                    case "Withdrawn": setBackground(Color.LIGHT_GRAY); break;
		                    default: setBackground(Color.WHITE); break;
		                }
		            }
		            setForeground(Color.BLACK);
		            setHorizontalAlignment(CENTER);
		            return c;
		        }
		    });

		    loadApplications(tableModel, "All", "");

		    JScrollPane scrollPane = new JScrollPane(table);
		    scrollPane.setMaximumSize(new Dimension(800, 350));
		    centerWrapper.add(scrollPane);

		    // === Buttons row ===
		    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
		    JButton viewBtn = new JButton("View Details");
		    JButton withdrawBtn = new JButton("Withdraw");
		    JButton refreshBtn = new JButton("Refresh");

		    // ✅ Style buttons
		    viewBtn.setBackground(MAROON);
		    viewBtn.setForeground(Color.WHITE);
		    viewBtn.setFocusPainted(false);
		    
		    withdrawBtn.setBackground(Color.RED);
		    withdrawBtn.setForeground(Color.WHITE);
		    withdrawBtn.setFocusPainted(false);
		    
		    refreshBtn.setBackground(GOLD);
		    refreshBtn.setForeground(Color.BLACK);
		    refreshBtn.setFocusPainted(false);

		    // ✅ View button shows job info + cover letter
		    viewBtn.addActionListener(e -> viewApplicationDetails(table, tableModel));

		    // Withdraw button logic
		    withdrawBtn.addActionListener(e -> {
		        int row = table.getSelectedRow();
		        if (row >= 0) {
		            int appId = (int) tableModel.getValueAt(row, 0);
		            Application app = applicationRepository.findById(appId);
		            if (app != null && !"WITHDRAWN".equals(app.getStatus())) {
		                int confirm = JOptionPane.showConfirmDialog(this,
		                        "Are you sure you want to withdraw this application?", 
		                        "Confirm Withdrawal",
		                        JOptionPane.YES_NO_OPTION);
		                if (confirm == JOptionPane.YES_OPTION) {
		                    app.setStatus(ApplicationStatus.WITHDRAWN);
		                    applicationRepository.update(app);
		                    JOptionPane.showMessageDialog(this, "Application withdrawn successfully!");
		                    refreshApplicationsPanel();
		                }
		           }
		            else {
		                JOptionPane.showMessageDialog(this, "This application is already withdrawn.");
		        }
		        } else {
		            JOptionPane.showMessageDialog(this, "Please select an application to withdraw.");
		        }
		    });

		   
		    refreshBtn.addActionListener(e -> {
		        loadApplications(tableModel, (String) filterCombo.getSelectedItem(), searchField.getText());
		        updateStatsPanel(statsPanel);
		    });

		    
		    filterCombo.addActionListener(e -> {
		        String filter = (String) filterCombo.getSelectedItem();
		        String search = searchField.getText();
		        if (search.equals("Search by job title...")) search = "";
		        loadApplications(tableModel, filter, search);
		    });

		
		    searchField.addActionListener(e -> {
		        String filter = (String) filterCombo.getSelectedItem();
		        String search = searchField.getText();
		        if (search.equals("Search by job title...")) search = "";
		        loadApplications(tableModel, filter, search);
		    });

		   
		    table.addMouseListener(new MouseAdapter() {
		        public void mouseClicked(MouseEvent e) {
		            if (e.getClickCount() == 2) {
		                viewApplicationDetails(table, tableModel);
		        }
		        }
		    });

		    btnPanel.add(viewBtn);
		    btnPanel.add(withdrawBtn);
		    btnPanel.add(refreshBtn);
		    centerWrapper.add(Box.createVerticalStrut(15));
		    centerWrapper.add(btnPanel);

		    panel.add(centerWrapper, BorderLayout.CENTER);
		    return panel;
		}

		// === Helper: Load Applications ===
		private void loadApplications(DefaultTableModel tableModel, String filter, String search) {
		    tableModel.setRowCount(0);
		    if (currentUser == null) return;

		    List<Application> applications = applicationRepository.findByUserId(currentUser.getId());
		    
		    for (Application app : applications) {
		        // Apply status filter
		        boolean matchesFilter = filter.equals("All") || app.getStatusLabel().equals(filter);
		        
		        // Apply search filter
		        boolean matchesSearch = true;
		        if (search != null && !search.isEmpty()) {
		            Job job = jobRepository.findById(app.getJobId());
		            String jobTitle = (job != null) ? job.getTitle().toLowerCase() : "";
		            matchesSearch = jobTitle.contains(search.toLowerCase());
		        }

		        if (matchesFilter && matchesSearch) {
		            Job job = jobRepository.findById(app.getJobId());
		            String jobTitle = (job != null) ? job.getTitle() : "Unknown";
		            String company = (job != null) ? job.getCompanyName() : "Unknown";
		            String dateStr = (app.getAppliedAt() != null) ? app.getAppliedAt().toString().substring(0, 10) : "";
		            tableModel.addRow(new Object[]{app.getId(), jobTitle, company, app.getStatusLabel(), dateStr});
		 }
      }
		}

		// === Helper: View Application Details ===
		private void viewApplicationDetails(JTable table, DefaultTableModel tableModel) {
		    int row = table.getSelectedRow();
		    if (row >= 0) {
		        int appId = (int) tableModel.getValueAt(row, 0);
		        Application app = applicationRepository.findById(appId);
		        if (app != null) {
		            Job job = jobRepository.findById(app.getJobId());
		            String jobTitle = (job != null) ? job.getTitle() : "Unknown";
		            String company = (job != null) ? job.getCompanyName() : "Unknown";
		            String location = (job != null) ? job.getLocation() : "Unknown";
		            String jobType = (job != null) ? job.getType() : "Unknown";
		            String status = app.getStatusLabel();
		            String date = (app.getAppliedAt() != null) ? app.getAppliedAt().toString().substring(0, 10) : "";
		            String coverLetter = (app.getCoverLetter() != null && !app.getCoverLetter().isBlank())
		                    ? app.getCoverLetter()
		                    : "(No cover letter submitted)";

		            // Create detailed view dialog
		            JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
		            detailsPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

		            JPanel infoPanel = new JPanel(new GridLayout(6, 2, 10, 10));
		            infoPanel.add(new JLabel("Job Title:"));
		            infoPanel.add(new JLabel(jobTitle));
		            infoPanel.add(new JLabel("Company:"));
		            infoPanel.add(new JLabel(company));
		            infoPanel.add(new JLabel("Location:"));
		            infoPanel.add(new JLabel(location));
		            infoPanel.add(new JLabel("Job Type:"));
		            infoPanel.add(new JLabel(jobType));
		            infoPanel.add(new JLabel("Status:"));
		            infoPanel.add(new JLabel(status));
		            infoPanel.add(new JLabel("Applied Date:"));
		            infoPanel.add(new JLabel(date));

		            detailsPanel.add(infoPanel, BorderLayout.NORTH);

		            JTextArea coverArea = new JTextArea(coverLetter);
		            coverArea.setEditable(false);
		            coverArea.setLineWrap(true);
		            coverArea.setWrapStyleWord(true);
		            coverArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));

		            JScrollPane coverScroll = new JScrollPane(coverArea);
		            coverScroll.setPreferredSize(new Dimension(450, 150));
		            coverScroll.setBorder(BorderFactory.createTitledBorder("Cover Letter"));

		            detailsPanel.add(coverScroll, BorderLayout.CENTER);

		            // Status color indicator
		            JPanel statusPanel = new JPanel();
		            String statusColor = switch (status) {
		                case "Pending" -> "orange";
		                case "Interview" -> "gold";
		                case "Accepted" -> "green";
		                case "Rejected" -> "red";
		                default -> "gray";
		            };
		            JLabel statusLabel = new JLabel("● " + status);
		            statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
		            statusPanel.add(statusLabel);
		            detailsPanel.add(statusPanel, BorderLayout.SOUTH);

		            JOptionPane.showMessageDialog(this, detailsPanel,
		                    "Application Details", JOptionPane.INFORMATION_MESSAGE);
		        }
		    } else {
		        JOptionPane.showMessageDialog(this, "Please select an application to view.");
		    }
		}

		// === Helper: Create Mini Stat Card ===
		private JPanel createStatMini(String title, int value, Color color) {
		    JPanel card = new JPanel(new BorderLayout());
		    card.setBackground(color);
		    card.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
		    card.setPreferredSize(new Dimension(100, 40));

		    JLabel valueLabel = new JLabel(String.valueOf(value), SwingConstants.CENTER);
		    valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
		    valueLabel.setForeground(Color.WHITE);

		    JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
		    titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
		    titleLabel.setForeground(Color.WHITE);

		    JPanel textPanel = new JPanel(new GridLayout(2, 1));
		    textPanel.setOpaque(false);
		    textPanel.add(valueLabel);
		    textPanel.add(titleLabel);

		    card.add(textPanel, BorderLayout.CENTER);
		    return card;
		}

		// === Helper: Update Stats Panel ===
		private void updateStatsPanel(JPanel statsPanel) {
		    statsPanel.removeAll();
		    
		    int totalApps = 0, pendingCount = 0, interviewCount = 0, acceptedCount = 0, rejectedCount = 0;

		    if (currentUser != null) {
		        List<Application> applications = applicationRepository.findByUserId(currentUser.getId());
		        totalApps = applications.size();
		        pendingCount = (int) applications.stream().filter(a -> "PENDING".equals(a.getStatus())).count();
		        interviewCount = (int) applications.stream().filter(a -> "INTERVIEW".equals(a.getStatus())).count();
		        acceptedCount = (int) applications.stream().filter(a -> "ACCEPTED".equals(a.getStatus())).count();
		        rejectedCount = (int) applications.stream().filter(a -> "REJECTED".equals(a.getStatus())).count();
		    }

		    statsPanel.add(createStatMini("Total", totalApps, MAROON));
		    statsPanel.add(createStatMini("Pending", pendingCount, Color.ORANGE));
		    statsPanel.add(createStatMini("Interview", interviewCount, GOLD));
		    statsPanel.add(createStatMini("Accepted", acceptedCount, new Color(34, 139, 34)));
		    statsPanel.add(createStatMini("Rejected", rejectedCount, Color.RED));
		    
		    statsPanel.revalidate();
		    statsPanel.repaint();
		}

		// === Refresh Applications Panel (Fixed) ===
		private void refreshApplicationsPanel() {
		    contentPanel.remove(applicationsPanel);
		    applicationsPanel = createApplicationsPanel();
		    contentPanel.add(applicationsPanel, "APPLICATIONS");
		    cardLayout.show(contentPanel, "APPLICATIONS");
		    contentPanel.revalidate();
		    contentPanel.repaint();
		}
		// ========== JOB HISTORY PANEL ==========
		private JPanel createHistoryPanel() {
		    JPanel panel = new JPanel(new BorderLayout());
		    panel.setBackground(BG_LIGHT);

		    JLabel title = new JLabel("JOB HISTORY", SwingConstants.CENTER);
		    title.setFont(new Font("Segoe UI", Font.BOLD, 20));
		    title.setForeground(MAROON);
		    panel.add(title, BorderLayout.NORTH);

		    // === Table of applications ===
		    String[] cols = {"Job Title", "Company", "Status", "Applied Date"};
		    DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
		        @Override public boolean isCellEditable(int r, int c) { return false; }
		    };

		    JTable table = new JTable(tableModel);
		    table.setRowHeight(24);
		    table.getTableHeader().setBackground(MAROON);
		    table.getTableHeader().setForeground(Color.WHITE);
		    table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

		    // === Load applications ===
		    Runnable loadHistory = () -> {
		        tableModel.setRowCount(0);
		        if (currentUser != null) {
		            List<Application> applications = applicationRepository.findByUserId(currentUser.getId());
		            for (Application app : applications) {
		                Job job = jobRepository.findById(app.getJobId());
		                String jobTitle = (job != null) ? job.getTitle() : "Unknown";
		                String company  = (job != null) ? job.getCompanyName() : "—";
		                String dateStr  = (app.getAppliedAt() != null) ? app.getAppliedAt().toString().substring(0, 10) : "";
		                tableModel.addRow(new Object[]{jobTitle, company, app.getStatusLabel(), dateStr});
		            }
		        }
		    };
		    loadHistory.run();

		    JScrollPane scrollPane = new JScrollPane(table);
		    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 225)));

		    // === Summary bar ===
		    JPanel summaryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
		    summaryBar.setOpaque(false);
		    JLabel totalLbl = new JLabel();
		    JLabel interviewLbl = new JLabel();
		    JLabel acceptedLbl = new JLabel();
		    JLabel rejectedLbl = new JLabel();

		    summaryBar.add(totalLbl);
		    summaryBar.add(interviewLbl);
		    summaryBar.add(acceptedLbl);
		    summaryBar.add(rejectedLbl);

		    Runnable updateSummary = () -> {
		        int total = tableModel.getRowCount();
		        int interviews = (int) applicationRepository.findByUserId(currentUser.getId())
		                .stream().filter(app -> ApplicationStatus.fromString(app.getStatus()) == ApplicationStatus.INTERVIEW_SCHEDULED).count();
		        int accepted = (int) applicationRepository.findByUserId(currentUser.getId())
		                .stream().filter(app -> ApplicationStatus.fromString(app.getStatus()) == ApplicationStatus.ACCEPTED).count();
		        int rejected = (int) applicationRepository.findByUserId(currentUser.getId())
		                .stream().filter(app -> ApplicationStatus.fromString(app.getStatus()) == ApplicationStatus.REJECTED).count();

		        totalLbl.setText("Total: " + total);
		        interviewLbl.setText("Interviews: " + interviews);
		        acceptedLbl.setText("Accepted: " + accepted);
		        rejectedLbl.setText("Rejected: " + rejected);
		    };
		    updateSummary.run();

		    // === Row double-click for details ===
		    table.addMouseListener(new java.awt.event.MouseAdapter() {
		        @Override
		        public void mouseClicked(java.awt.event.MouseEvent e) {
		            if (e.getClickCount() == 2) {
		                int row = table.getSelectedRow();
		                if (row >= 0) {
		                    String jobTitle = (String) tableModel.getValueAt(row, 0);
		                    String company = (String) tableModel.getValueAt(row, 1);
		                    String status = (String) tableModel.getValueAt(row, 2);
		                    String date = (String) tableModel.getValueAt(row, 3);

		                    JOptionPane.showMessageDialog(panel,
		                        "Job Title: " + jobTitle + "\n" +
		                        "Company: " + company + "\n" +
		                        "Status: " + status + "\n" +
		                        "Applied Date: " + date,
		                        "Application Details",
		                        JOptionPane.INFORMATION_MESSAGE);
		                }
		            }
		        }
		    });

		    // === Buttons row ===
		    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		    JButton refreshBtn = new JButton("Refresh");
		    JButton exportBtn = new JButton("Export History");

		    refreshBtn.addActionListener(e -> {
		        loadHistory.run();
		        updateSummary.run();
		    });

		    exportBtn.addActionListener(e -> {
		        try {
		            // Save to user's home directory
		            String filePath = System.getProperty("user.home") + "/job_history.txt";

		            try (java.io.FileWriter writer = new java.io.FileWriter(filePath)) {
		                for (int i = 0; i < tableModel.getRowCount(); i++) {
		                    writer.write(
		                        tableModel.getValueAt(i, 0) + " - " +   // Job Title
		                        tableModel.getValueAt(i, 1) + " - " +   // Company
		                        tableModel.getValueAt(i, 2) + " (" +    // Status
		                        tableModel.getValueAt(i, 3) + ")\n"     // Date
		                    );
		                }
		            }

		            JOptionPane.showMessageDialog(panel,
		                "History exported successfully!\nSaved at:\n" + filePath,
		                "Export Complete",
		                JOptionPane.INFORMATION_MESSAGE);

		        } catch (Exception ex) {
		            JOptionPane.showMessageDialog(panel,
		                "Error exporting history:\n" + ex.getMessage(),
		                "Export Failed",
		                JOptionPane.ERROR_MESSAGE);
		        }
		    });

		    btnPanel.add(refreshBtn);
		    btnPanel.add(exportBtn);

		    // === Layout wrapper ===
		    JPanel centerWrapper = new JPanel(new BorderLayout(0, 10));
		    centerWrapper.setOpaque(false);
		    centerWrapper.add(summaryBar, BorderLayout.NORTH);
		    centerWrapper.add(scrollPane, BorderLayout.CENTER);
		    centerWrapper.add(btnPanel, BorderLayout.SOUTH);

		    panel.add(centerWrapper, BorderLayout.CENTER);
		    return panel;
		}
		
		

		// ========== EMPLOYER PORTAL PANEL ==========
		private JPanel createEmployerPanel() {
		    JPanel panel = new JPanel(new BorderLayout());
		    panel.setBackground(BG_LIGHT);

		    JLabel title = new JLabel("EMPLOYER PORTAL", SwingConstants.CENTER);
		    title.setFont(new Font("Segoe UI", Font.BOLD, 20));
		    title.setForeground(MAROON);
		    panel.add(title, BorderLayout.NORTH);

		    JPanel centerWrapper = new JPanel();
		    centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
		    centerWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

		    // Employer info
		    JPanel infoPanel = new JPanel(new GridLayout(3, 2, 10, 10));
		    infoPanel.setMaximumSize(new Dimension(600, 120));
		    infoPanel.setBorder(BorderFactory.createTitledBorder("Employer Information"));

		    JTextField companyField = new JTextField("Tech Solutions Inc.");
		    JTextField contactField = new JTextField("hr@techsolutions.com");
		    JTextField locationField = new JTextField("Manila");

		    infoPanel.add(new JLabel("Company Name:"));
		    infoPanel.add(companyField);
		    infoPanel.add(new JLabel("Contact Email:"));
		    infoPanel.add(contactField);
		    infoPanel.add(new JLabel("Location:"));
		    infoPanel.add(locationField);

		    centerWrapper.add(infoPanel);
		    centerWrapper.add(Box.createVerticalStrut(15));

		    // Job postings table
		    String[] cols = {"ID", "Title", "Location", "Type", "Slots", "Status"};
		    DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
		        @Override public boolean isCellEditable(int r, int c) { return false; }
		        @Override public Class<?> getColumnClass(int c) {
		            if (c == 0 || c == 4) return Integer.class;
		            return super.getColumnClass(c);
		        }
		    };

		    Runnable loadJobs = () -> {
		        tableModel.setRowCount(0);
		        for (Job job : jobRepository.findAll()) {
		            tableModel.addRow(new Object[]{
		                job.getId(), job.getTitle(), job.getLocation(),
		                job.getType(), job.getSlots(), job.getStatus()
		            });
		        }
		    };
		    loadJobs.run();

		    JTable postingsTable = new JTable(tableModel);
		    postingsTable.setRowHeight(22);
		    postingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		    postingsTable.getTableHeader().setBackground(MAROON);
		    postingsTable.getTableHeader().setForeground(Color.WHITE);

		    JScrollPane postingsScroll = new JScrollPane(postingsTable);
		    postingsScroll.setMaximumSize(new Dimension(650, 200));
		    postingsScroll.setBorder(BorderFactory.createTitledBorder("My Job Postings"));
		    centerWrapper.add(postingsScroll);

		    // Buttons row
		    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
		    JButton postJobBtn = new JButton("Post New Job");
		    JButton refreshBtn = new JButton("Refresh");
		    JButton deleteBtn = new JButton("Delete Posting");

		    postJobBtn.setBackground(MAROON);
		    postJobBtn.setForeground(Color.WHITE);
		    postJobBtn.setFocusPainted(false);

		    refreshBtn.setBackground(GOLD);
		    refreshBtn.setForeground(Color.BLACK);
		    refreshBtn.setFocusPainted(false);

		    deleteBtn.setBackground(Color.RED);
		    deleteBtn.setForeground(Color.WHITE);
		    deleteBtn.setFocusPainted(false);

		    // === Post New Job WITH REQUIRED SKILLS ===
		    postJobBtn.addActionListener(e -> {
		        JTextField titleField = new JTextField();
		        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"FULL-TIME", "PART-TIME", "OJT", "INTERNSHIP"});
		        JSpinner slotsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
		        JTextField locationField2 = new JTextField();
		        JTextField skillsField = new JTextField();
		        JTextArea descArea = new JTextArea(5, 20);

		        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
		        form.add(new JLabel("Job Title:"));
		        form.add(titleField);
		        form.add(new JLabel("Job Type:"));
		        form.add(typeCombo);
		        form.add(new JLabel("Location:"));
		        form.add(locationField2);
		        form.add(new JLabel("Slots:"));
		        form.add(slotsSpinner);
		        form.add(new JLabel("Required Skills:"));
		        form.add(skillsField);
		        form.add(new JLabel("Description:"));
		        form.add(new JScrollPane(descArea));

		        int result = JOptionPane.showConfirmDialog(panel, form,
		                "Post New Job", JOptionPane.OK_CANCEL_OPTION);

		        if (result == JOptionPane.OK_OPTION) {
		            String jobTitle = titleField.getText().trim();
		            String skills = skillsField.getText().trim();
		            
		            if (jobTitle.isEmpty()) {
		                JOptionPane.showMessageDialog(panel, "Please enter a job title.");
		                return;
		            }
		            
		            try {
		                Job newJob = new Job();
		                newJob.setTitle(jobTitle);
		                newJob.setCompanyName(companyField.getText());
		                newJob.setLocation(locationField2.getText().isEmpty() ? locationField.getText() : locationField2.getText());
		                newJob.setType((String) typeCombo.getSelectedItem());
		                newJob.setSlots((Integer) slotsSpinner.getValue());
		                newJob.setRequiredSkills(skills.isEmpty() ? "None specified" : skills);
		                newJob.setStatus("OPEN");
		                newJob.setDescription(descArea.getText());

		                jobRepository.save(newJob);
		                loadJobs.run();
		                JOptionPane.showMessageDialog(panel, "Job posted successfully!");
		            } catch (Exception ex) {
		                JOptionPane.showMessageDialog(panel, "Error posting job: " + ex.getMessage());
		            }
		        }
		    });

		    refreshBtn.addActionListener(e -> loadJobs.run());
		    deleteBtn.addActionListener(e -> {
		        int row = postingsTable.getSelectedRow();
		        if (row >= 0) {
		            int jobId = (int) tableModel.getValueAt(row, 0);
		            int confirm = JOptionPane.showConfirmDialog(panel,
		                "Delete this job posting?", "Confirm Delete",
		                JOptionPane.YES_NO_OPTION);
		            if (confirm == JOptionPane.YES_OPTION) {
		                jobRepository.delete(jobId);
		                loadJobs.run();
		                JOptionPane.showMessageDialog(panel, "Job deleted.");
		            }
		        } else {
		            JOptionPane.showMessageDialog(panel, "Please select a job to delete.");
		        }
		    });

		    btnPanel.add(postJobBtn);
		    btnPanel.add(refreshBtn);
		    btnPanel.add(deleteBtn);
		    centerWrapper.add(Box.createVerticalStrut(15));
		    centerWrapper.add(btnPanel);

		    // Job count label
		    JLabel countLabel = new JLabel("Total Postings: " + tableModel.getRowCount());
		    countLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
		    countLabel.setForeground(MAROON);
		    countLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		    centerWrapper.add(countLabel);

		    panel.add(centerWrapper, BorderLayout.CENTER);
		    return panel;
		}


    // ========== PROFILE PANEL ==========
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);

        JLabel title = new JLabel("MY PROFILE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(MAROON);
        panel.add(title, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel();
        centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
        centerWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Profile form
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setMaximumSize(new Dimension(600, 300));
        formPanel.setBorder(BorderFactory.createTitledBorder("Personal Information"));

        String name = currentUser != null ? currentUser.getName() : "";
        String email = currentUser != null ? currentUser.getEmail() : "";
        String phone = currentUser != null ? currentUser.getPhone() : "";
        String profession = currentUser != null ? currentUser.getProfession() : "";
        String skills = currentUser != null ? currentUser.getSkills() : "";
        String location = currentUser != null ? currentUser.getLocation() : "";

        JTextField nameField = new JTextField(name);
        JTextField emailField = new JTextField(email);
        JTextField phoneField = new JTextField(phone);
        JTextField professionField = new JTextField(profession);
        JTextField skillsField = new JTextField(skills);
        JTextField locationField = new JTextField(location);

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Profession:"));
        formPanel.add(professionField);
        formPanel.add(new JLabel("Skills:"));
        formPanel.add(skillsField);
        formPanel.add(new JLabel("Location:"));
        formPanel.add(locationField);

        centerWrapper.add(formPanel);
        centerWrapper.add(Box.createVerticalStrut(20));

        // Buttons
        JButton saveBtn = new JButton("Save Profile");
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.addActionListener(e -> {
            if (currentUser != null) {
                currentUser.setName(nameField.getText());
                currentUser.setEmail(emailField.getText());
                currentUser.setPhone(phoneField.getText());
                currentUser.setProfession(professionField.getText());
                currentUser.setSkills(skillsField.getText());
                currentUser.setLocation(locationField.getText());
                userRepository.update(currentUser);
                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
            }
        });
        
        JButton idBtn = new JButton("Generate ID Card");
        idBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        idBtn.addActionListener(e -> {
            if (currentUser != null) {
                JPanel card = new JPanel(null);
                card.setPreferredSize(new Dimension(500, 300)); // realistic card size
                card.setBorder(BorderFactory.createLineBorder(new Color(128, 0, 0), 4)); // maroon border
                card.setBackground(new Color(255, 255, 240)); // gold background

                // Header strip
                JPanel header = new JPanel();
                header.setBackground(new Color(128, 0, 0));
                header.setBounds(0, 0, 500, 40);
                JLabel idTitle = new JLabel("JOBSTARTER STUDENT OJT EMPLOYMENT SYSTEM", SwingConstants.CENTER);
                idTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
                idTitle.setForeground(Color.WHITE);
                header.add(idTitle);
                card.add(header);

                JLabel idSubtitle = new JLabel("STUDENT ID CARD", SwingConstants.CENTER);
                idSubtitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
                idSubtitle.setForeground(new Color(128, 0, 0));
                idSubtitle.setBounds(0, 45, 500, 20);
                card.add(idSubtitle);

                // Photo
                JLabel photoLabel = new JLabel();
                photoLabel.setBounds(30, 80, 150, 180); // smaller, fits card
                try {
                    java.net.URL imgURL = getClass().getResource("/profile.jpg");
                    if (imgURL != null) {
                        ImageIcon icon = new ImageIcon(imgURL);
                        Image img = icon.getImage().getScaledInstance(150, 180, Image.SCALE_SMOOTH);
                        photoLabel.setIcon(new ImageIcon(img));
                    } else {
                        photoLabel.setText("NO IMAGE");
                        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
                        photoLabel.setForeground(Color.BLACK);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    photoLabel.setText("ERROR LOADING IMAGE");
                }
                card.add(photoLabel);

                // Info (right side)
                JLabel nameLabel = new JLabel("NAME: " + currentUser.getName());
                nameLabel.setBounds(200, 80, 280, 20);
                JLabel emailLabel = new JLabel("EMAIL: " + currentUser.getEmail());
                emailLabel.setBounds(200, 105, 280, 20);
                JLabel professionLabel = new JLabel("PROFESSION: " + currentUser.getProfession());
                professionLabel.setBounds(200, 130, 280, 20);
                JLabel locationLabel = new JLabel("LOCATION: " + currentUser.getLocation());
                locationLabel.setBounds(200, 155, 280, 20);
                JLabel statusLabel = new JLabel("STATUS: ACTIVE STUDENT");
                statusLabel.setBounds(200, 180, 280, 20);

                card.add(nameLabel);
                card.add(emailLabel);
                card.add(professionLabel);
                card.add(locationLabel);
                card.add(statusLabel);

                // Signature
                JLabel signatureLabel = new JLabel("Christopher", SwingConstants.CENTER);
                signatureLabel.setFont(new Font("Segoe Script", Font.ITALIC, 14));
                signatureLabel.setBounds(200, 210, 280, 25);
                card.add(signatureLabel);

                JLabel signatureText = new JLabel("STUDENT SIGNATURE", SwingConstants.CENTER);
                signatureText.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                signatureText.setBounds(200, 235, 280, 15);
                card.add(signatureText);

                // Footer
                JLabel idNoLabel = new JLabel("ID No: JS-1001");
                idNoLabel.setBounds(30, 270, 200, 20);
                JLabel validUntilLabel = new JLabel("VALID UNTIL: 06/30/2026");
                validUntilLabel.setBounds(300, 270, 200, 20);
                card.add(idNoLabel);
                card.add(validUntilLabel);

                // Show in new frame
                JFrame idFrame = new JFrame("Student ID Card");
                idFrame.setSize(520, 340); // matches card size
                idFrame.setLocation(100, 100);
                idFrame.getContentPane().add(card);
                idFrame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "No user profile loaded.");
            }
        });



        centerWrapper.add(saveBtn);
        centerWrapper.add(Box.createVerticalStrut(10));
        centerWrapper.add(idBtn);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
        
        
    }
    public static void main(String[] args) {
        // Always run Swing apps on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainFrame());
    }

}
