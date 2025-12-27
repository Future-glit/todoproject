import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class TodoApp extends JFrame {
    private JTextField taskInput;
    private JList<String> taskList;
    private DefaultListModel<String> listModel;
    private ArrayList<Task> tasks;
    private final String DATA_FILE = "tasks.txt";
    
    private JLabel totalTasksLabel;
    private JLabel completedTasksLabel;
    private JLabel pendingTasksLabel;
    
    private JPanel topPanel;
    private JPanel mainPanel;
    private JPanel chartPanel;
    
    private static final Color PRIMARY_COLOR = new Color(88, 86, 214);
    private static final Color PRIMARY_DARK = new Color(68, 65, 184);
    private static final Color ACCENT_COLOR = new Color(255, 107, 107);
    private static final Color SUCCESS_COLOR = new Color(75, 192, 192);
    private static final Color SUCCESS_DARK = new Color(54, 162, 162);
    private static final Color WARNING_COLOR = new Color(255, 159, 64);
    private static final Color WARNING_DARK = new Color(230, 124, 0);
    private static final Color DANGER_COLOR = new Color(255, 99, 132);
    private static final Color DANGER_DARK = new Color(220, 53, 69);
    private static final Color INFO_COLOR = new Color(54, 162, 235);
    private static final Color INFO_DARK = new Color(13, 110, 253);
    private static final Color BACKGROUND_COLOR = new Color(255, 255, 255);
    private static final Color CARD_BG = new Color(248, 248, 255);
    private static final Color TEXT_COLOR = new Color(33, 33, 33);
    
    public TodoApp() {
        setTitle("📋 To-Do List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        tasks = loadTasks();
        listModel = new DefaultListModel<>();
        
        totalTasksLabel = new JLabel("0");
        completedTasksLabel = new JLabel("0");
        pendingTasksLabel = new JLabel("0");
        
        // Initialize task input field (will be added to topPanel dynamically)
        taskInput = new JTextField();
        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        taskInput.setBackground(new Color(255, 255, 255));
        taskInput.setForeground(TEXT_COLOR);
        taskInput.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(80, 80, 90), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        taskInput.setCaretColor(new Color(100, 200, 255));
        taskInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    addTask();
                }
            }
        });
        
        // Main panel
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Top panel that will switch between add button and + button
        topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Task input will be managed in updateTopPanel - only shown when tasks exist
        
        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBackground(BACKGROUND_COLOR);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        // Create labels with labels
        JPanel totalCard = new JPanel();
        totalCard.setBackground(BACKGROUND_COLOR);
        totalCard.setLayout(new BoxLayout(totalCard, BoxLayout.Y_AXIS));
        JLabel totalLabelTitle = new JLabel("Total Tasks");
        totalLabelTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        totalLabelTitle.setForeground(new Color(100, 100, 100));
        totalLabelTitle.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        totalTasksLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalTasksLabel.setForeground(PRIMARY_COLOR);
        totalTasksLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        totalCard.add(totalLabelTitle);
        totalCard.add(totalTasksLabel);
        
        JPanel completedCard = new JPanel();
        completedCard.setBackground(BACKGROUND_COLOR);
        completedCard.setLayout(new BoxLayout(completedCard, BoxLayout.Y_AXIS));
        JLabel completedLabelTitle = new JLabel("Completed");
        completedLabelTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        completedLabelTitle.setForeground(new Color(100, 100, 100));
        completedLabelTitle.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        completedTasksLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        completedTasksLabel.setForeground(SUCCESS_COLOR);
        completedTasksLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        completedCard.add(completedLabelTitle);
        completedCard.add(completedTasksLabel);
        
        JPanel pendingCard = new JPanel();
        pendingCard.setBackground(BACKGROUND_COLOR);
        pendingCard.setLayout(new BoxLayout(pendingCard, BoxLayout.Y_AXIS));
        JLabel pendingLabelTitle = new JLabel("Pending");
        pendingLabelTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pendingLabelTitle.setForeground(new Color(100, 100, 100));
        pendingLabelTitle.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        pendingTasksLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        pendingTasksLabel.setForeground(WARNING_COLOR);
        pendingTasksLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        pendingCard.add(pendingLabelTitle);
        pendingCard.add(pendingTasksLabel);
        
        statsPanel.add(totalCard);
        statsPanel.add(completedCard);
        statsPanel.add(pendingCard);
        
        mainPanel.add(statsPanel, BorderLayout.AFTER_LINE_ENDS);
        
        // Pie chart panel
        chartPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int total = tasks.size();
                if (total == 0) return;
                
                int completed = (int) tasks.stream().filter(Task::isCompleted).count();
                int pending = total - completed;
                
                int centerX = 50;
                int centerY = getHeight() / 2;
                int radius = 25;
                
                double completedAngle = (completed * 360.0) / total;
                
                // Draw completed arc (teal)
                g2d.setColor(SUCCESS_COLOR);
                g2d.fillArc(centerX - radius, centerY - radius, radius * 2, radius * 2, 0, (int) completedAngle);
                
                // Draw pending arc (orange)
                g2d.setColor(WARNING_COLOR);
                g2d.fillArc(centerX - radius, centerY - radius, radius * 2, radius * 2, (int) completedAngle, (int)(360 - completedAngle));
                
                // Draw border
                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
                
                // Draw legend
                int legendX = centerX + 60;
                int legendY = centerY - 20;
                
                g2d.setColor(SUCCESS_COLOR);
                g2d.fillRect(legendX, legendY, 8, 8);
                g2d.setColor(TEXT_COLOR);
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2d.drawString("Completed: " + completed, legendX + 12, legendY + 7);
                
                g2d.setColor(WARNING_COLOR);
                g2d.fillRect(legendX, legendY + 15, 8, 8);
                g2d.setColor(TEXT_COLOR);
                g2d.drawString("Pending: " + pending, legendX + 12, legendY + 22);
            }
        };
        chartPanel.setBackground(BACKGROUND_COLOR);
        chartPanel.setPreferredSize(new Dimension(300, 60));
        
        // Container for chart and list
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(BACKGROUND_COLOR);
        centerPanel.add(chartPanel, BorderLayout.NORTH);
        
        // List panel
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(CARD_BG);
        listPanel.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(15, CARD_BG),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        taskList = new JList<>(listModel);
        taskList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        taskList.setBackground(CARD_BG);
        taskList.setForeground(TEXT_COLOR);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setSelectionBackground(PRIMARY_COLOR);
        taskList.setSelectionForeground(Color.WHITE);
        taskList.setFixedCellHeight(40);
        taskList.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Custom renderer: checkbox + label, with strikethrough when completed
        taskList.setCellRenderer(new ListCellRenderer<String>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends String> list, String value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                if (value != null && value.equals("Click here to add a task...")) {
                    JLabel label = new JLabel(value);
                    label.setHorizontalAlignment(JLabel.CENTER);
                    label.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                    label.setForeground(new Color(150, 150, 160));
                    label.setOpaque(true);
                    label.setBackground(CARD_BG);
                    return label;
                }

                JPanel panel = new JPanel(new BorderLayout(8, 0));
                panel.setOpaque(true);
                panel.setBackground(CARD_BG);

                JCheckBox cb = new JCheckBox();
                cb.setOpaque(false);
                cb.setFocusable(false);
                cb.setEnabled(false);
                cb.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

                String text = value != null ? value : "";
                String labelText = text;
                boolean completed = false;
                if (index >= 0 && index < tasks.size()) {
                    completed = tasks.get(index).isCompleted();
                    cb.setSelected(completed);
                    if (completed) {
                        labelText = "<html><strike>" + escapeHtml(text) + "</strike></html>";
                    } else {
                        labelText = escapeHtml(text);
                    }
                }

                JLabel label = new JLabel(labelText);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                label.setForeground(TEXT_COLOR);
                label.setOpaque(false);

                panel.add(cb, BorderLayout.WEST);
                panel.add(label, BorderLayout.CENTER);

                if (isSelected) {
                    panel.setBackground(PRIMARY_COLOR);
                    label.setForeground(Color.WHITE);
                }

                return panel;
            }
        });
        
        // Click listener: toggle completion only when clicking the checkbox; add task when clicking empty list
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = taskList.locationToIndex(e.getPoint());
                if (tasks.isEmpty()) {
                    // Allow adding task by clicking on empty list area
                    String task = JOptionPane.showInputDialog(TodoApp.this, "Enter a new task:", "");
                    if (task != null && !task.trim().isEmpty()) {
                        tasks.add(new Task(task.trim(), false));
                        saveTasks();
                        refreshList();
                    }
                } else if (idx >= 0 && idx < tasks.size()) {
                    // Get cell bounds and check if click is in checkbox area (left ~40 pixels)
                    Rectangle cellBounds = taskList.getCellBounds(idx, idx);
                    if (cellBounds != null && e.getX() < 50) {
                        Task t = tasks.get(idx);
                        t.setCompleted(!t.isCompleted());
                        saveTasks();
                        refreshList();
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        scrollPane.getViewport().setBackground(CARD_BG);
        listPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(listPanel, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JButton deleteBtn = createTransparentButton("🗑 Delete", DANGER_COLOR);
        deleteBtn.addActionListener(e -> deleteTask());
        deleteBtn.setPreferredSize(new Dimension(150, 45));

        // 'Select All' now presents two bulk actions: mark all completed, or delete all
        JButton selectAllBtn = createTransparentButton("☑ Select All", PRIMARY_COLOR);
        selectAllBtn.addActionListener(e -> {
            if (tasks.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No tasks available.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] options = {"Mark all as completed", "Delete all", "Cancel"};
            int choice = JOptionPane.showOptionDialog(this,
                    "Choose an action to perform on all tasks:",
                    "Bulk Actions",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == 0) { // mark all completed
                for (Task t : tasks) {
                    t.setCompleted(true);
                }
                saveTasks();
                refreshList();
            } else if (choice == 1) { // delete all
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete ALL tasks?",
                        "Confirm Delete All",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    tasks.clear();
                    saveTasks();
                    refreshList();
                }
            }
        });
        selectAllBtn.setPreferredSize(new Dimension(150, 45));
        
        buttonPanel.add(deleteBtn);
        buttonPanel.add(selectAllBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        refreshList();
        setVisible(true);
    }

    // small helper to escape HTML special chars for safe HTML label rendering
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
    
    private JPanel createStatCard(String label, JLabel valueLabel, Color bgColor, Color accentColor) {
        JPanel card = new GradientPanel(bgColor, accentColor);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, bgColor),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelText.setForeground(Color.WHITE);
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(JLabel.CENTER);
        
        card.add(labelText, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JButton createColoredButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // draw subtle shadow
                g2.setColor(new Color(0,0,0,50));
                g2.fillRoundRect(2, 3, getWidth()-4, getHeight()-3, 10, 10);

                GradientPaint gp = new GradientPaint(0, 0, bgColor, 0, getHeight(), new Color(Math.max(bgColor.getRed()-30, 0), Math.max(bgColor.getGreen()-30, 0), Math.max(bgColor.getBlue()-30, 0)));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight()-3, 10, 10);
                
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setPreferredSize(new Dimension(140, 42));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private JButton createGradientButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // shadow
                g2.setColor(new Color(0,0,0,60));
                g2.fillRoundRect(2, 3, getWidth()-4, getHeight()-3, 12, 12);

                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight()-3, 12, 12);
                
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(255, 255, 255));
            }
        });
        
        return button;
    }
    private JButton createTransparentButton(String text, Color fgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // base shadow
                g2.setColor(new Color(0,0,0,60));
                g2.fillRoundRect(2, 3, getWidth()-4, getHeight()-3, 12, 12);

                // hover highlight (subtle dark on light backgrounds)
                if (getModel().isRollover()) {
                    g2.setColor(new Color(0, 0, 0, 18));
                    g2.fillRoundRect(0, 0, getWidth()-4, getHeight()-4, 12, 12);
                }

                super.paintComponent(g);
            }
        };
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setForeground(fgColor != null ? fgColor : TEXT_COLOR);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return button;
    }
    
    private void addTask() {
        String taskText = taskInput.getText().trim();
        if (!taskText.isEmpty()) {
            tasks.add(new Task(taskText, false));
            taskInput.setText("");
            saveTasks();
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Please enter a task!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void deleteTask() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex >= 0) {
            tasks.remove(selectedIndex);
            saveTasks();
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a task to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void completeTask() {
        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex >= 0) {
            Task task = tasks.get(selectedIndex);
            task.setCompleted(!task.isCompleted());
            saveTasks();
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a task!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private void selectAllTasks() {
        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks to select!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        taskList.setSelectionInterval(0, tasks.size() - 1);
    }
    
    private void clearAll() {
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to clear all tasks?", 
            "Confirm", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            tasks.clear();
            saveTasks();
            refreshList();
        }
    }
    
    private void refreshList() {
        listModel.clear();
        if (tasks.isEmpty()) {
            listModel.addElement("Click here to add a task...");
        } else {
            for (Task task : tasks) {
                listModel.addElement(task.getTask());
            }
        }
        updateStats();
        updateTopPanel();
        chartPanel.repaint();
    }
    
    private void updateTopPanel() {
        topPanel.removeAll();
        topPanel.setLayout(new BorderLayout(10, 0));
        
        // Create date panel for top left
        JPanel datePanel = new JPanel();
        datePanel.setLayout(new BoxLayout(datePanel, BoxLayout.Y_AXIS));
        datePanel.setBackground(BACKGROUND_COLOR);
        datePanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE");
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy");
        String day = dayFormat.format(new Date());
        String date = dateFormat.format(new Date());
        
        JLabel dayLabel = new JLabel(day);
        dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        dayLabel.setForeground(TEXT_COLOR);
        dayLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        
        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(100, 100, 110));
        dateLabel.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        
        datePanel.add(dayLabel);
        datePanel.add(dateLabel);
        
        // Add date panel on the left
        topPanel.add(datePanel, BorderLayout.WEST);
        
        // Show small + button when there are tasks
        if (!tasks.isEmpty()) {
            JButton addBtn = createTransparentButton("+", SUCCESS_COLOR);
            addBtn.setFont(new Font("Segoe UI", Font.BOLD, 22));
            addBtn.setPreferredSize(new Dimension(50, 50));
            addBtn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            addBtn.addActionListener(e -> {
                String task = JOptionPane.showInputDialog(this, "Enter a new task:", "");
                if (task != null && !task.trim().isEmpty()) {
                    tasks.add(new Task(task.trim(), false));
                    saveTasks();
                    refreshList();
                }
            });
            
            JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
            addPanel.setBackground(BACKGROUND_COLOR);
            addPanel.add(addBtn);
            topPanel.add(addPanel, BorderLayout.EAST);
        }
        
        topPanel.revalidate();
        topPanel.repaint();
    }
    
    private void updateStats() {
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(Task::isCompleted).count();
        int pending = total - completed;
        
        totalTasksLabel.setText(String.valueOf(total));
        completedTasksLabel.setText(String.valueOf(completed));
        pendingTasksLabel.setText(String.valueOf(pending));
    }
    
    private void saveTasks() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (Task task : tasks) {
                writer.println(task.isCompleted() + "|" + task.getTask());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private ArrayList<Task> loadTasks() {
        ArrayList<Task> loadedTasks = new ArrayList<>();
        File file = new File(DATA_FILE);
        
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|", 2);
                    if (parts.length == 2) {
                        boolean completed = Boolean.parseBoolean(parts[0]);
                        String taskText = parts[1];
                        loadedTasks.add(new Task(taskText, completed));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        return loadedTasks;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TodoApp());
    }
}

class Task {
    private String task;
    private boolean completed;
    
    public Task(String task, boolean completed) {
        this.task = task;
        this.completed = completed;
    }
    
    public String getTask() {
        return task;
    }
    
    public void setTask(String task) {
        this.task = task;
    }
    
    public boolean isCompleted() {
        return completed;
    }
    
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}

class RoundedBorder extends AbstractBorder {
    private int radius;
    private Color color;

    public RoundedBorder(int radius, Color color) {
        this.radius = radius;
        this.color = color;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(color);
        g2d.fillRoundRect(x, y, width - 1, height - 1, radius, radius);
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(0, 0, 0, 0);
    }
}

class GradientPanel extends JPanel {
    private Color color1;
    private Color color2;

    public GradientPanel(Color color1, Color color2) {
        this.color1 = color1;
        this.color2 = color2;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
}

class LineBorder extends AbstractBorder {
    private Color color;
    private int thickness;
    private boolean rounded;

    public LineBorder(Color color, int thickness, boolean rounded) {
        this.color = color;
        this.thickness = thickness;
        this.rounded = rounded;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(thickness));
        if (rounded) {
            g2d.drawRoundRect(x, y, width - 1, height - 1, 5, 5);
        } else {
            g2d.drawRect(x, y, width - 1, height - 1);
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(thickness, thickness, thickness, thickness);
    }
}

