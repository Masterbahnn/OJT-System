package jobstarter.gui;

import jobstarter.model.Job;
import jobstarter.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CoverLetterBuilderDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    // ── Template styles ───────────────────────────────────────────────────────
    private enum Template { PROFESSIONAL, ENTHUSIASTIC, CONCISE }

    private final User student;
    private final Job job;

    private JTextArea letterArea;
    private JLabel wordCountLabel;
    private String result = null;   // null = cancelled

    public CoverLetterBuilderDialog(Frame owner, User student, Job job) {
        super(owner, "Cover Letter Builder", true);
        this.student = student;
        this.job = job;
        initComponents();
        applyTemplate(Template.PROFESSIONAL);   // pre-fill on open
        setResizable(true);
        setMinimumSize(new Dimension(680, 580));
        pack();
        setLocationRelativeTo(owner);
    }

    // ── Result accessor ───────────────────────────────────────────────────────
    public String getCoverLetter() { return result; }

    // ── UI ────────────────────────────────────────────────────────────────────
    private void initComponents() {
        getContentPane().setBackground(MainFrame.BG);
        setLayout(new BorderLayout(0, 0));

        // Header
        JPanel header = new JPanel(new BorderLayout(10, 4));
        header.setBackground(MainFrame.MAROON);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Cover Letter Builder");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(MainFrame.GOLD);

        JLabel sub = new JLabel("Applying for: " + job.getTitle() + "  ·  " + job.getCompanyName());
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(240, 210, 210));

        JPanel hText = new JPanel();
        hText.setOpaque(false);
        hText.setLayout(new BoxLayout(hText, BoxLayout.Y_AXIS));
        hText.add(title);
        hText.add(Box.createVerticalStrut(3));
        hText.add(sub);
        header.add(hText, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Template selector bar
        JPanel templateBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        templateBar.setBackground(new Color(255, 248, 230));
        templateBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 195, 130)),
                new EmptyBorder(2, 8, 2, 8)));

        JLabel templateLbl = new JLabel("Template:");
        templateLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        templateLbl.setForeground(MainFrame.MAROON);
        templateBar.add(templateLbl);

        JButton profBtn = templateBtn("Professional");
        JButton enthBtn = templateBtn("Enthusiastic");
        JButton concBtn = templateBtn("Concise");

        profBtn.addActionListener(e -> applyTemplate(Template.PROFESSIONAL));
        enthBtn.addActionListener(e -> applyTemplate(Template.ENTHUSIASTIC));
        concBtn.addActionListener(e -> applyTemplate(Template.CONCISE));

        templateBar.add(profBtn);
        templateBar.add(enthBtn);
        templateBar.add(concBtn);

        JLabel hint = new JLabel("  Click a style to generate, then edit as needed.");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(130, 90, 30));
        templateBar.add(hint);

        // Letter text area
        letterArea = new JTextArea();
        letterArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        letterArea.setLineWrap(true);
        letterArea.setWrapStyleWord(true);
        letterArea.setMargin(new Insets(14, 16, 14, 16));
        letterArea.setBackground(new Color(255, 253, 248));
        letterArea.setCaretColor(MainFrame.MAROON);

        JScrollPane scroll = new JScrollPane(letterArea);
        scroll.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER));

        // Word count
        wordCountLabel = new JLabel("0 words");
        wordCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        wordCountLabel.setForeground(new Color(150, 100, 50));
        letterArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { updateWordCount(); }
            public void removeUpdate(DocumentEvent e)  { updateWordCount(); }
            public void changedUpdate(DocumentEvent e) { updateWordCount(); }
        });

        JPanel wordCountBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        wordCountBar.setOpaque(false);
        wordCountBar.add(wordCountLabel);

        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(0, 14, 0, 14));
        center.add(templateBar, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        center.add(wordCountBar, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // Action buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnRow.setBackground(MainFrame.BG);
        btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, MainFrame.BORDER));

        JButton clearBtn = outlineButton("Clear");
        clearBtn.addActionListener(e -> letterArea.setText(""));

        JButton skipBtn = outlineButton("Apply Without Letter");
        skipBtn.addActionListener(e -> { result = ""; dispose(); });

        JButton useBtn = goldButton("Use This Letter & Apply");
        useBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        useBtn.addActionListener(e -> {
            String text = letterArea.getText().trim();
            if (text.isEmpty()) {
                int choice = JOptionPane.showConfirmDialog(this,
                        "Your cover letter is empty.\nSubmit without a cover letter?",
                        "Empty Letter", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) return;
            }
            result = text;
            dispose();
        });

        btnRow.add(clearBtn);
        btnRow.add(skipBtn);
        btnRow.add(useBtn);
        add(btnRow, BorderLayout.SOUTH);
    }

    // ── Template generation ───────────────────────────────────────────────────
    private void applyTemplate(Template style) {
        String name       = student.getName();
        String profession = student.getProfession() != null ? student.getProfession() : "my field";
        String skills     = student.getSkills()     != null ? student.getSkills()     : "relevant technical skills";
        String location   = student.getLocation()   != null ? student.getLocation()   : "";
        String email      = student.getEmail();

        String jobTitle   = job.getTitle();
        String company    = job.getCompanyName();
        String jobSkills  = job.getRequiredSkills() != null ? job.getRequiredSkills() : "";
        String date       = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy"));

        String highlight = pickMatchingSkill(skills, jobSkills);

        String letter = switch (style) {
            case PROFESSIONAL -> buildProfessional(name, profession, skills, highlight, location, email, jobTitle, company, date);
            case ENTHUSIASTIC -> buildEnthusiastic(name, profession, skills, highlight, email, jobTitle, company, date);
            case CONCISE      -> buildConcise(name, profession, highlight, email, jobTitle, company, date);
        };

        letterArea.setText(letter);
        letterArea.setCaretPosition(0);
    }

    private String buildProfessional(String name, String profession, String skills,
            String highlight, String location, String email,
            String jobTitle, String company, String date) {
        return date + "\n\n" +
               "Hiring Manager\n" +
               company + "\n\n" +
               "Dear Hiring Manager,\n\n" +
               "I am writing to express my sincere interest in the " + jobTitle +
               " position at " + company + ". As a " + profession +
               " student seeking On-the-Job Training (OJT) opportunities, I am eager " +
               "to apply my academic knowledge in a professional setting and contribute " +
               "meaningfully to your organization.\n\n" +
               "Throughout my studies, I have developed proficiency in " + skills +
               ". In particular, my experience with " + highlight +
               " has prepared me to handle the responsibilities associated with this role. " +
               "I am a detail-oriented and self-motivated individual who thrives in " +
               "collaborative environments and consistently meets deadlines.\n\n" +
               "I am confident that my background and enthusiasm for learning will allow me " +
               "to make a valuable contribution to " + company + ". I am eager to further " +
               "develop my skills while supporting your team’s goals.\n\n" +
               "I would welcome the opportunity to discuss how my qualifications align with " +
               "your needs. Please feel free to contact me at " + email +
               (location != null && !location.isBlank() ? " or meet me in " + location : "") + ".\n\n" +
               "Thank you for considering my application.\n\n" +
               "Sincerely,\n" +
               name + "\n" +
               profession + " Student";
    }

               
               private String buildEnthusiastic(String name, String profession, String skills,
                       String highlight, String email,
                       String jobTitle, String company, String date) {
                   return date + "\n\n" +
                          "Dear " + company + " Team,\n\n" +
                          "I am thrilled to apply for the " + jobTitle + " OJT position at " + company +
                          "! Your company's reputation for innovation and excellence makes this " +
                          "opportunity especially exciting for me as a " + profession + " student.\n\n" +
                          "I bring a strong foundation in " + skills +
                          " and a genuine passion for putting these skills into practice. " +
                          "I am particularly excited about contributing through " + highlight +
                          ", where I believe I can make a real impact from day one. " +
                          "I learn quickly, embrace challenges, and am always looking for ways to " +
                          "go beyond what is expected.\n\n" +
                          "Joining " + company +
                          " for my OJT would be a dream opportunity — I am ready to give my best, " +
                          "absorb as much as I can, and grow alongside your team. " +
                          "I would love to connect and talk more about what I can bring to the role. " +
                          "You can reach me at " + email + ".\n\n" +
                          "Thank you so much for this opportunity!\n\n" +
                          "With enthusiasm,\n" +
                          name + "\n" +
                          profession + " Student";
               }

               private String buildConcise(String name, String profession, String highlight,
                       String email, String jobTitle, String company, String date) {
                   return date + "\n\n" +
                          "Dear Hiring Manager,\n\n" +
                          "I am a " + profession + " student applying for the " + jobTitle +
                          " OJT position at " + company + ".\n\n" +
                          "Key strengths I offer:\n" +
                          "  • Solid background in " + profession + "\n" +
                          "  • Hands-on experience with " + highlight + "\n" +
                          "  • Fast learner, team player, and deadline-driven\n\n" +
                          "I am available immediately and look forward to contributing to your team. " +
                          "Please contact me at " + email + ".\n\n" +
                          "Thank you,\n" +
                          name;
               }

               // ── Utilities ─────────────────────────────────────────────────────────────
               private String pickMatchingSkill(String studentSkills, String jobSkills) {
                   if (studentSkills == null || studentSkills.isBlank()) return "relevant technologies";
                   String[] sArr = studentSkills.split(",");
                   if (jobSkills != null && !jobSkills.isBlank()) {
                       String jobLower = jobSkills.toLowerCase();
                       for (String s : sArr) {
                           if (jobLower.contains(s.trim().toLowerCase())) return s.trim();
                       }
                   }
                   return sArr[0].trim();
               }

               private void updateWordCount() {
                   String text = letterArea.getText().trim();
                   int count = text.isEmpty() ? 0 : text.split("\\s+").length;
                   wordCountLabel.setText(count + " word" + (count == 1 ? "" : "s"));
                   wordCountLabel.setForeground(count > 400 ? new Color(180, 60, 0) : new Color(150, 100, 50));
               }

               private static JButton templateBtn(String text) {
                   JButton b = new JButton(text);
                   b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                   b.setBackground(Color.WHITE);
                   b.setForeground(MainFrame.MAROON);
                   b.setFocusPainted(false);
                   b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                   b.setBorder(BorderFactory.createCompoundBorder(
                         BorderFactory.createLineBorder(new Color(200, 170, 100)),
                         new EmptyBorder(4, 10, 4, 10)));
                   return b;
               }

               // Custom button styles (instead of JobBoardPanel)
               private static JButton outlineButton(String text) {
                   JButton b = new JButton(text);
                   b.setBackground(Color.WHITE);
                   b.setForeground(MainFrame.MAROON);
                   b.setFocusPainted(false);
                   b.setBorder(BorderFactory.createLineBorder(MainFrame.MAROON));
                   return b;
               }

               private static JButton goldButton(String text) {
                   JButton b = new JButton(text);
                   b.setBackground(MainFrame.GOLD);
                   b.setForeground(Color.BLACK);
                   b.setFocusPainted(false);
                   return b;
               }
           }
