import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class CollegeIDCardGenerator extends JFrame {
    private JTextField nameField;
    private JTextField rollField;
    private JTextField bloodField;
    private JTextField yearField;
    private String photoPath = "";
    private String signaturePath = "";
    private ArrayList<Student> students = new ArrayList<>();
    
    public CollegeIDCardGenerator() {
        setTitle("School ID Card Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        try {
            students = FileHandler.loadStudents();
        } catch (IOException e) {}
        add(createInputPanel(), BorderLayout.NORTH);
        add(createButtonPanel(), BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Full Name:"), gbc);
        nameField = new JTextField(20);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        panel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Roll Number:"), gbc);
        rollField = new JTextField(20);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        panel.add(rollField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Blood Group:"), gbc);
        bloodField = new JTextField(20);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        panel.add(bloodField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Year of Enrollment:"), gbc);
        yearField = new JTextField(20);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        panel.add(yearField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Photo:"), gbc);
        JButton photoBtn = new JButton("Upload Photo");
        photoBtn.addActionListener(_e -> selectFile("Photo", true));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        panel.add(photoBtn, gbc);
        gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(new JLabel("Signature:"), gbc);
        JButton signatureBtn = new JButton("Upload Signature");
        signatureBtn.addActionListener(_e -> selectFile("Signature", false));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        panel.add(signatureBtn, gbc);
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        JButton generateBtn = new JButton("Generate ID Card");
        generateBtn.addActionListener(e -> { generateIDCard(); });
        panel.add(generateBtn);
        JButton exportBtn = new JButton("Export as PDF");
        exportBtn.addActionListener(e -> { exportToPDF(); });
        panel.add(exportBtn);
        JButton viewAllBtn = new JButton("View All Students");
        viewAllBtn.addActionListener(e -> { viewAllStudents(); });
        panel.add(viewAllBtn);
        return panel;
    }
    
    private void selectFile(String type, boolean isPhoto) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (isPhoto) {
                photoPath = path;
                JOptionPane.showMessageDialog(this, "Photo uploaded: " + new File(path).getName());
            } else {
                signaturePath = path;
                JOptionPane.showMessageDialog(this, "Signature uploaded: " + new File(path).getName());
            }
        }
    }
    
    private void generateIDCard() {
        try {
            String name = nameField.getText().trim();
            String roll = rollField.getText().trim();
            String blood = bloodField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            if (name.isEmpty() || roll.isEmpty() || blood.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }
            Student student = new Student(name, roll, blood, year, photoPath, signaturePath);
            students.add(student);
            FileHandler.saveStudent(student);
            showIDCard(student);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid year!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void showIDCard(Student student) {
        JFrame cardFrame = new JFrame("Generated ID Card");
        cardFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel cardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(180, 0, 0));
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRect(10, 10, 400, 250);
                g2d.setColor(new Color(200, 20, 20));
                g2d.fillRect(10, 10, 400, 40);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 20));
                g2d.drawString("STUDENT ID CARD", 130, 35);
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Arial", Font.PLAIN, 14));
                int yPos = 80;
                g2d.drawString("Name: " + student.getFullName(), 30, yPos);
                g2d.drawString("Roll No: " + student.getRollNumber(), 30, yPos + 30);
                g2d.drawString("Blood Group: " + student.getBloodGroup(), 30, yPos + 60);
                g2d.drawString("Year: " + student.getYearOfEnrollment(), 30, yPos + 90);
                g2d.setColor(new Color(220, 50, 50));
                g2d.fillRect(260, 70, 100, 120);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 12));
                g2d.drawString("Photo", 285, 135);
                g2d.setColor(new Color(220, 50, 50));
                g2d.fillRect(260, 200, 100, 40);
                g2d.setColor(Color.WHITE);
                g2d.drawString("Signature", 275, 225);
            }
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(420, 270);
            }
        };
        cardFrame.add(cardPanel);
        cardFrame.pack();
        cardFrame.setLocationRelativeTo(this);
        cardFrame.setVisible(true);
    }
    
    private void viewAllStudents() {
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No students registered yet!");
            return;
        }
        JFrame viewFrame = new JFrame("All Students Data");
        viewFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        viewFrame.setLayout(new BorderLayout());
        viewFrame.getContentPane().setBackground(Color.WHITE);
        String[] columns = {"Name", "Roll Number", "Blood Group", "Year"};
        Object[][] data = new Object[students.size()][4];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            data[i][0] = s.getFullName();
            data[i][1] = s.getRollNumber();
            data[i][2] = s.getBloodGroup();
            data[i][3] = s.getYearOfEnrollment();
        }
        JTable table = new JTable(data, columns);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setForeground(Color.BLACK);
        table.setGridColor(new Color(200, 20, 20));
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setBackground(new Color(200, 20, 20));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 20, 20), 2));
        JLabel infoLabel = new JLabel("Total Students: " + students.size());
        infoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        infoLabel.setForeground(new Color(200, 20, 20));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        infoLabel.setBackground(Color.WHITE);
        infoLabel.setOpaque(true);
        viewFrame.add(infoLabel, BorderLayout.NORTH);
        viewFrame.add(scrollPane, BorderLayout.CENTER);
        viewFrame.setSize(600, 400);
        viewFrame.setLocationRelativeTo(this);
        viewFrame.setVisible(true);
    }
    
    private void exportToPDF() {
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No ID cards generated yet!");
            return;
        }
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
            chooser.setSelectedFile(new File("IDCard.pdf"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                PrintWriter writer = new PrintWriter(file);
                writer.println("PDF Export - School ID Card");
                writer.println("==========================");
                for (Student s : students) {
                    writer.println("Name: " + s.getFullName());
                    writer.println("Roll No: " + s.getRollNumber());
                    writer.println("Blood Group: " + s.getBloodGroup());
                    writer.println("Year: " + s.getYearOfEnrollment());
                    writer.println("---");
                }
                writer.close();
                JOptionPane.showMessageDialog(this, "ID Card exported successfully!");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CollegeIDCardGenerator());
    }
}

class Student {
    private String fullName;
    private String rollNumber;
    private String bloodGroup;
    private int yearOfEnrollment;
    private String photoPath;
    private String signaturePath;
    
    public Student(String fullName, String rollNumber, String bloodGroup, int yearOfEnrollment, String photoPath, String signaturePath) {
        this.fullName = fullName;
        this.rollNumber = rollNumber;
        this.bloodGroup = bloodGroup;
        this.yearOfEnrollment = yearOfEnrollment;
        this.photoPath = photoPath;
        this.signaturePath = signaturePath;
    }
    
    public String getFullName() { return fullName; }
    public String getRollNumber() { return rollNumber; }
    public String getBloodGroup() { return bloodGroup; }
    public int getYearOfEnrollment() { return yearOfEnrollment; }
    public String getPhotoPath() { return photoPath; }
    public String getSignaturePath() { return signaturePath; }
}

class FileHandler {
    private static final String DATA_FILE = "students.dat";
    
    public static void saveStudent(Student student) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE, true))) {
            String data = student.getFullName() + "," + 
                         student.getRollNumber() + "," + 
                         student.getBloodGroup() + "," + 
                         student.getYearOfEnrollment() + "," + 
                         student.getPhotoPath() + "," + 
                         student.getSignaturePath();
            writer.write(data);
            writer.newLine();
        }
    }
    
    public static ArrayList<Student> loadStudents() throws IOException {
        ArrayList<Student> students = new ArrayList<>();
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return students;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    students.add(new Student(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]), parts[4], parts[5]));
                }
            }
        }
        return students;
    }
}