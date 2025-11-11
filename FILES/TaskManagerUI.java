import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class TaskManagerUI extends JFrame {
    private JTextField nameField, priorityField;
    private JButton addButton, deleteButton, completeButton, refreshButton;
    private JTable table;
    private DefaultTableModel model;

    public TaskManagerUI() {
        setTitle("🎯 Task Manager — Priority Tracker");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 🔹 Gradient Background Panel
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color c1 = new Color(173, 216, 230); // Light blue
                Color c2 = new Color(224, 255, 255); // Very light cyan
                GradientPaint gp = new GradientPaint(0, 0, c1, 0, getHeight(), c2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        // 🔹 Top Panel
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Task Name:"));
        nameField = new JTextField(10);
        topPanel.add(nameField);

        topPanel.add(new JLabel("Priority:"));
        priorityField = new JTextField(3);
        topPanel.add(priorityField);

        Font modernFont = new Font("Segoe UI", Font.PLAIN, 14);
        nameField.setFont(modernFont);
        priorityField.setFont(modernFont);

        addButton = styledButton("Add Task", new Color(0, 123, 255));
        topPanel.add(addButton);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 🔹 Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Priority", "Status"}, 0);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // 🔹 Bottom Panel
        JPanel bottomPanel = new JPanel();
        deleteButton = styledButton("Delete Task", new Color(220, 53, 69));
        completeButton = styledButton("Mark Complete", new Color(40, 167, 69));
        refreshButton = styledButton("Refresh", new Color(255, 193, 7));

        bottomPanel.add(deleteButton);
        bottomPanel.add(completeButton);
        bottomPanel.add(refreshButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> addTask());
        deleteButton.addActionListener(e -> deleteTask());
        completeButton.addActionListener(e -> completeTask());
        refreshButton.addActionListener(e -> loadTasks());

        loadTasks(); // Load on startup
        setVisible(true);
    }

    // ✅ Database Connection
    private Connection getConnection() {
       try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/taskdb?useSSL=false&serverTimezone=UTC", "root", "");
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Database Connection Failed!\n" + e.getMessage());
        e.printStackTrace();
        return null;
    }
    }

    // ✅ Load Tasks into Table
    private void loadTasks() {
        model.setRowCount(0);
        try (Connection con = getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM tasks");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("priority"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Add New Task
    private void addTask() {
        String name = nameField.getText().trim();
        String priority = priorityField.getText().trim();

        if (name.isEmpty() || priority.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter all fields!");
            return;
        }

        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement("INSERT INTO tasks (name, priority, status) VALUES (?, ?, 'Pending')");
            ps.setString(1, name);
            ps.setInt(2, Integer.parseInt(priority));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Task added successfully!");
            loadTasks();
            nameField.setText("");
            priorityField.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error while adding task!");
            e.printStackTrace();
        }
    }

    // ✅ Delete Selected Task
    private void deleteTask() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to delete!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM tasks WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Task deleted!");
            loadTasks();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Mark Task Complete
    private void completeTask() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a task to mark complete!");
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        try (Connection con = getConnection()) {
            PreparedStatement ps = con.prepareStatement("UPDATE tasks SET status='Completed' WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Task marked as completed!");
            loadTasks();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Button Styling
    private JButton styledButton(String text, Color baseColor) {
        JButton btn = new JButton(text);
        btn.setBackground(baseColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorderPainted(false);

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(baseColor.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(baseColor);
            }
        });
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TaskManagerUI::new);
    }
}
