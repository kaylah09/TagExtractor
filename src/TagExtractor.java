import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class TagExtractor extends JFrame {

    private JTextArea displayTA;
    private JLabel fileLabel;
    private File documentFile;
    private File stopWordsFile;
    private Set<String> stopWords = new TreeSet<>();
    private Map<String, Integer> tagMap = new TreeMap<>();

    public TagExtractor() {
        setTitle("Tag Extractor");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // control panel with buttons
        JPanel controlPnl = new JPanel(new GridLayout(1, 4));
        JButton slctDocBtn = new JButton("Select Document");
        JButton slctStopBtn = new JButton("Select Stop Words");
        JButton extractBtn = new JButton("Extract Tags");
        JButton saveBtn = new JButton("Save Tags");

        controlPnl.add(slctDocBtn);
        controlPnl.add(slctStopBtn);
        controlPnl.add(extractBtn);
        controlPnl.add(saveBtn);
        add(controlPnl, BorderLayout.NORTH);

        // Display area
        displayTA = new JTextArea();
        displayTA.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayTA);
        add(scrollPane, BorderLayout.CENTER);

        // File label at bottom
        fileLabel = new JLabel("No document selected");
        add(fileLabel, BorderLayout.SOUTH);

        // Button actions
        slctDocBtn.addActionListener(e -> chooseDocumentFile());
        slctStopBtn.addActionListener(e -> chooseStopWordsFile());
        extractBtn.addActionListener(e -> extractTags());
        saveBtn.addActionListener(e -> saveTagsToFile());
    }

    private void chooseDocumentFile() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            documentFile = fileChooser.getSelectedFile();
            fileLabel.setText("Document: " + documentFile.getName());
            System.out.println("Selected document file: " + documentFile.getAbsolutePath());
        }
    }

    private void chooseStopWordsFile() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            stopWordsFile = fileChooser.getSelectedFile();
            System.out.println("Selected stop words file: " + stopWordsFile.getAbsolutePath());
            scanStopWords();
        }
    }

    private void scanStopWords() {
        stopWords.clear();

        if (stopWordsFile == null || !stopWordsFile.exists()) {
            JOptionPane.showMessageDialog(this, "Stop words file not selected or doesn't exist.");
            return;
        }

        try (Scanner scanner = new Scanner(stopWordsFile)) {
            System.out.println("Scanning stop words...");
            while (scanner.hasNextLine()) {
                String word = scanner.nextLine().trim().toLowerCase();
                if (!word.isEmpty()) {
                    stopWords.add(word);
                    System.out.println("Loaded stop word: " + word);
                }
            }
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Stop words file not found.");
        }
    }

    private void extractTags() {
        if (documentFile == null || stopWords.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select both a document and a stop words file.");
            return;
        }

        tagMap.clear();

        try (Scanner scanner = new Scanner(documentFile)) {
            System.out.println("Scanning document: " + documentFile.getAbsolutePath());

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] words = line.split("\\W+"); // Split on non-word characters

                for (String rawWord : words) {
                    String word = rawWord.toLowerCase().trim();
                    if (word.isEmpty()) continue;
                    if (stopWords.contains(word)) continue;

                    tagMap.put(word, tagMap.getOrDefault(word, 0) + 1);
                    System.out.println("Tag added: " + word);
                }
            }
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Document file not found.");
            return;
        }

        // Display results
        displayTA.setText(""); // Make sure you're using outputArea, not displayTA
        if (tagMap.isEmpty()) {
            displayTA.setText("No tags found.");
        } else {
            for (String word : tagMap.keySet()) {
                displayTA.append(word + ": " + tagMap.get(word) + "\n");
            }
        }
        }

    private void saveTagsToFile() {
        if (tagMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tags to save.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File saveFile = fileChooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(saveFile)) {
                for (String word : tagMap.keySet()) {
                    writer.println(word + ": " + tagMap.get(word));
                }
                JOptionPane.showMessageDialog(this, "Tags saved successfully.");
            } catch (FileNotFoundException e) {
                JOptionPane.showMessageDialog(this, "Error saving file.");
            }
        }
    }

    public static void main(String[] args) {
    new TagExtractor().setVisible(true);
    }
}