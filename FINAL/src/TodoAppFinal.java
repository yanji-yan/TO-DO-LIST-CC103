import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class TodoAppFinal {
    
    // INSTANCE VARIABLES 
    private JFrame frame;           // The main window
    private JPanel taskPanel;       // Panel that holds all tasks
    private ArrayList<TaskItem> tasks;  // List that stores all task objects
    private JLabel progressLabel;   // Shows progress text
    private JProgressBar progressBar;   // Shows progress bar visually
    
    // INNER CLASS - Represents a single task
    class TaskItem {
        
        // INSTANCE VARIABLES of TaskItem
        JPanel panel;       // Panel for this task
        JLabel label;       // Label showing task number and text
        JButton toggleBtn;  // Button to mark done/undo
        String text;        // The task description
        boolean isDone;     // Whether task is completed
        
        // CONSTRUCTOR of TaskItem 
        TaskItem(String text, int number) {  
            this.text = text;
            this.isDone = false;
            createPanel(number);  // Calls method to build the visual
        }
        
        // METHOD - Creates the visual appearance of a task
        void createPanel(int number) {
            panel = new JPanel(new BorderLayout());
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            panel.setBackground(Color.PINK);  // Incomplete tasks
            panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            
            label = new JLabel(number + ". " + text);
            label.setFont(new Font("Arial", Font.PLAIN, 16));
            label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            toggleBtn = new JButton("Done");
            JButton renameBtn = new JButton("Rename");
            
            toggleBtn.addActionListener(e -> toggleComplete()); 
            renameBtn.addActionListener(e -> renameTask());
            
            JPanel btns = new JPanel();
            btns.setOpaque(false);
            btns.add(toggleBtn);
            btns.add(renameBtn);
            panel.add(label, BorderLayout.CENTER);
            panel.add(btns, BorderLayout.EAST);
        }
        
        // METHOD - Toggles task between completed and not completed
        void toggleComplete() {
            isDone = !isDone;
            // COLORS FOR DONE AND UNDONE TASKS
            panel.setBackground(isDone ? new Color(180, 230, 180) : Color.PINK);
            toggleBtn.setText(isDone ? "Undo" : "Done");
            updateProgress();  // Calls method from outer class
        }
        
        // METHOD - Allows user to rename the task
        void renameTask() {
            String newText = JOptionPane.showInputDialog(frame, "Rename task:", text);
            if (newText != null && !newText.trim().isEmpty()) {
                text = newText.trim();
                updateNumber(getTaskNumber());
            }
        }
        
        // METHOD - Updates the label with new number
        void updateNumber(int number) {
            label.setText(number + ". " + text);
        }
        
        // METHOD - Extracts task number from label text
        int getTaskNumber() {
            return Integer.parseInt(label.getText().split("\\.")[0]);
        }
    }
    
    // CONSTRUCTOR 
    public TodoAppFinal() {
        tasks = new ArrayList<>();  // Initialize empty task list
        
        setupFrame();       // METHOD CALL - Creates main window
        setupTopPanel();    // METHOD CALL - Creates title and progress area
        setupTaskList();    // METHOD CALL - Creates scrollable task area
        setupBottomPanel(); // METHOD CALL - Creates input field and buttons
        
        loadTasks();        // METHOD CALL - Loads saved tasks from file
        frame.setVisible(true);  // Makes window appear on screen
    }
    
    // METHOD - Creates and configures the main window
    private void setupFrame() {
        frame = new JFrame("To Do List");
        frame.setSize(400, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(Color.WHITE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { saveTasks(); }
        });
    }
    
    // METHOD - Creates title label, progress label, and progress bar
    private void setupTopPanel() {
        JLabel title = new JLabel("To Do List", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setOpaque(true);
        title.setBackground(new Color(135, 206, 235)); // Chane color for title background
        
        progressLabel = new JLabel("Progress: 0 / 0 (0%)", JLabel.CENTER);
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(title, BorderLayout.NORTH);
        top.add(progressLabel, BorderLayout.CENTER);
        top.add(progressBar, BorderLayout.SOUTH);
        
        frame.add(top, BorderLayout.NORTH);
    }
    
    // METHOD - Creates scrollable panel that holds all tasks WITH HORIZONTAL SCROLL
    private void setupTaskList() {
        taskPanel = new JPanel();
        taskPanel.setLayout(new BoxLayout(taskPanel, BoxLayout.Y_AXIS));
        taskPanel.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(taskPanel);
        scrollPane.setBackground(Color.WHITE);
        
        // Enable horizontal scroll bar when needed
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        // Set scroll speeds for both vertical and horizontal
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(20);
        
        frame.add(scrollPane, BorderLayout.CENTER);
    }
    
    // METHOD - Creates text input field, Add Task button, Clear Finished button
    private void setupBottomPanel() {
        JTextField input = new JTextField();
        JButton addBtn = new JButton("Add Task");
        JButton clearBtn = new JButton("Clear Finished");
        
        addBtn.addActionListener(e -> {
            if (!input.getText().isEmpty()) {
                addTask(input.getText());
                input.setText("");
            }
        });
        
        input.addActionListener(e -> {
            if (!input.getText().isEmpty()) {
                addTask(input.getText());
                input.setText("");
            }
        });
        
        clearBtn.addActionListener(e -> clearFinishedTasks());
        
        JPanel buttons = new JPanel();
        buttons.setBackground(Color.WHITE);
        buttons.add(addBtn);
        buttons.add(clearBtn);
        
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);
        bottom.add(input, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        
        frame.add(bottom, BorderLayout.SOUTH);
    }
    
    // METHOD - Adds a new task to the list
    private void addTask(String text) {
        TaskItem task = new TaskItem(text, tasks.size() + 1);
        tasks.add(task);
        
        if (tasks.size() > 1) taskPanel.add(Box.createVerticalStrut(10));
        taskPanel.add(task.panel);
        
        refresh();
        updateProgress();
    }
    
    // METHOD - Removes all completed tasks
    private void clearFinishedTasks() {
        tasks.removeIf(task -> task.isDone);
        renumberTasks();
        refresh();
        updateProgress();
    }
    
    // METHOD - Renumbers all tasks starting from 1
    private void renumberTasks() {
        taskPanel.removeAll();
        for (int i = 0; i < tasks.size(); i++) {
            tasks.get(i).updateNumber(i + 1);
            if (i > 0) taskPanel.add(Box.createVerticalStrut(10));
            taskPanel.add(tasks.get(i).panel);
        }
        refresh();
    }
    
    // METHOD - Updates progress label and progress bar
    private void updateProgress() {
        int completed = (int) tasks.stream().filter(t -> t.isDone).count();
        int total = tasks.size();
        int percent = total == 0 ? 0 : completed * 100 / total;
        progressLabel.setText("Progress: " + completed + " / " + total + " (" + percent + "%)");
        progressBar.setValue(percent);
    }
    
    // METHOD - Saves all tasks to a file
    private void saveTasks() {
        ArrayList<String> taskTexts = new ArrayList<>();
        ArrayList<Boolean> taskStatus = new ArrayList<>();
        for (TaskItem task : tasks) {
            taskTexts.add(task.text);
            taskStatus.add(task.isDone);
        }
        TaskFileHandler.save(taskTexts, taskStatus);
    }
    
    // METHOD - Loads tasks from a file
    private void loadTasks() {
        for (String[] item : TaskFileHandler.load()) {
            addTask(item[0]);
            if (Boolean.parseBoolean(item[1])) {
                tasks.get(tasks.size() - 1).toggleComplete();
            }
        }
    }
    
    // METHOD - Refreshes the task panel display
    private void refresh() { 
        taskPanel.revalidate(); 
        taskPanel.repaint(); 
    }
    
    // MAIN METHOD 
    public static void main(String[] args) { 
        new TodoAppFinal();  
    }
}