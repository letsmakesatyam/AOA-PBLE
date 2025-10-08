import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class TopKFromFileSwing extends JFrame {

    private JTextField kInput;
    private JButton findButton;
    private JTable topKTable;
    private JLabel timeLabel;

    private List<Student> allStudents = new ArrayList<>();

    public TopKFromFileSwing() {
        setTitle("Top K Students Finder");
        setSize(700, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        loadStudentData("students.csv");
    }

    private void initComponents() {
        // Top Panel for input
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Enter K:"));
        kInput = new JTextField(5);
        inputPanel.add(kInput);
        findButton = new JButton("Find Top K");
        inputPanel.add(findButton);

        // Time display label
        timeLabel = new JLabel("Execution Time: ");
        inputPanel.add(timeLabel);

        // Table to show results
        topKTable = new JTable(new DefaultTableModel(new Object[]{"Roll No", "Name", "Marks"}, 0));
        JScrollPane tableScroll = new JScrollPane(topKTable);

        // Layout setup
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(inputPanel, BorderLayout.NORTH);
        getContentPane().add(tableScroll, BorderLayout.CENTER);

        // Button action
        findButton.addActionListener(e -> onFindTopK());
    }

    private void loadStudentData(String fileName) {
        allStudents.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String rollNo = parts[0];
                    String name = parts[1];
                    double marks = Double.parseDouble(parts[2]);
                    allStudents.add(new Student(rollNo, name, marks));
                }
            }
            System.out.println("Loaded " + allStudents.size() + " students.");
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error loading file: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onFindTopK() {
        try {
            int k = Integer.parseInt(kInput.getText().trim());
            if (k <= 0 || k > allStudents.size()) {
                showError("K must be between 1 and " + allStudents.size());
                return;
            }

            // Sorting + Heap Approach
            long startHeap = System.nanoTime();
            List<Student> topKHeap = findTopKHeap(new ArrayList<>(allStudents), k);
            long endHeap = System.nanoTime();

            // Quick Select Approach
            long startQuick = System.nanoTime();
            List<Student> topKQuick = findTopKQuickSelect(new ArrayList<>(allStudents), k);
            long endQuick = System.nanoTime();

            // Display Top K using heap (default)
            DefaultTableModel model = (DefaultTableModel) topKTable.getModel();
            model.setRowCount(0); // clear previous
            for (Student s : topKHeap) {
                model.addRow(new Object[]{s.rollNo, s.name, String.format("%.2f", s.marks)});
            }

            // Show execution times and complexities
            timeLabel.setText(String.format(
                    "<html>Heap/Sorting: %.3f ms (O(N log K))<br>Quick Select: %.3f ms (O(N) average, O(N^2) worst)</html>",
                    (endHeap - startHeap) / 1e6, (endQuick - startQuick) / 1e6
            ));

        } catch (NumberFormatException e) {
            showError("Please enter a valid integer for K.");
        }
    }

    // Heap Approach (O(N log K))
    private List<Student> findTopKHeap(List<Student> students, int k) {
        PriorityQueue<Student> minHeap = new PriorityQueue<>(Comparator.comparingDouble(s -> s.marks));
        for (Student s : students) {
            minHeap.offer(s);
            if (minHeap.size() > k) minHeap.poll();
        }
        List<Student> result = new ArrayList<>(minHeap);
        result.sort((a, b) -> Double.compare(b.marks, a.marks));
        return result;
    }

    // Quick Select Approach (Average O(N))
    private List<Student> findTopKQuickSelect(List<Student> students, int k) {
        quickSelect(students, 0, students.size() - 1, students.size() - k);
        List<Student> result = students.subList(students.size() - k, students.size());
        result.sort((a, b) -> Double.compare(b.marks, a.marks));
        return new ArrayList<>(result);
    }

    private void quickSelect(List<Student> arr, int left, int right, int kSmallest) {
        if (left >= right) return;
        int pivotIndex = partition(arr, left, right);
        if (kSmallest == pivotIndex) return;
        else if (kSmallest < pivotIndex) quickSelect(arr, left, pivotIndex - 1, kSmallest);
        else quickSelect(arr, pivotIndex + 1, right, kSmallest);
    }

    private int partition(List<Student> arr, int left, int right) {
        Student pivot = arr.get(right);
        int i = left;
        for (int j = left; j < right; j++) {
            if (arr.get(j).marks <= pivot.marks) {
                Collections.swap(arr, i, j);
                i++;
            }
        }
        Collections.swap(arr, i, right);
        return i;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    // Student class
    static class Student {
        String rollNo, name;
        double marks;

        public Student(String rollNo, String name, double marks) {
            this.rollNo = rollNo;
            this.name = name;
            this.marks = marks;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TopKFromFileSwing app = new TopKFromFileSwing();
            app.setVisible(true);
        });
    }
}
