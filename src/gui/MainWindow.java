package gui;

import model.SearchResult;
import model.Sentence;
import model.Token;
import nlp.NLPProcessor;
import scraper.Scraper;
import search.SearchEngine;
import xml.XMLExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;

public class MainWindow extends JFrame {

    private final NLPProcessor  nlp      = new NLPProcessor();
    private final Scraper       scraper  = new Scraper();
    private final SearchEngine  engine   = new SearchEngine();
    private final XMLExporter   exporter = new XMLExporter();

    private JTextField    fileField, urlField, queryField;
    private JComboBox<String> searchTypeBox;
    private JCheckBox     caseSensitiveBox;
    private JSpinner      leftSpinner, rightSpinner;
    private JTextArea     resultsArea;
    private JLabel        statusLabel;

    public MainWindow() {
        setTitle("DSA II Corpus Search — Group 6");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        add(buildTopPanel(),    BorderLayout.NORTH);
        add(buildResultsPanel(),BorderLayout.CENTER);
        add(buildStatusBar(),   BorderLayout.SOUTH);
    }

    // ── panels ───────────────────────────────────────────────────────────────

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(8, 8, 4, 8));
        panel.add(buildFileRow());
        panel.add(Box.createVerticalStrut(4));
        panel.add(buildURLRow());
        panel.add(Box.createVerticalStrut(4));
        panel.add(buildSearchRow());
        return panel;
    }

    private JPanel buildFileRow() {
        fileField = new JTextField();
        JButton browseBtn   = new JButton("Browse…");
        JButton loadFileBtn = new JButton("Load File");
        browseBtn.addActionListener(e -> browseFile());
        loadFileBtn.addActionListener(e -> loadFromFile());

        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.add(new JLabel("File:  "), BorderLayout.WEST);
        row.add(fileField, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btns.add(browseBtn);
        btns.add(loadFileBtn);
        row.add(btns, BorderLayout.EAST);
        return row;
    }

    private JPanel buildURLRow() {
        urlField = new JTextField();
        JButton loadUrlBtn = new JButton("Load URL");
        loadUrlBtn.addActionListener(e -> loadFromURL());

        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.add(new JLabel("URL:   "), BorderLayout.WEST);
        row.add(urlField, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btns.add(loadUrlBtn);
        row.add(btns, BorderLayout.EAST);
        return row;
    }

    private JPanel buildSearchRow() {
        queryField      = new JTextField(18);
        searchTypeBox   = new JComboBox<>(new String[]{"word", "lemma", "pos"});
        caseSensitiveBox= new JCheckBox("Case sensitive");
        leftSpinner     = new JSpinner(new SpinnerNumberModel(2, 0, 20, 1));
        rightSpinner    = new JSpinner(new SpinnerNumberModel(2, 0, 20, 1));
        leftSpinner.setPreferredSize(new Dimension(52, 24));
        rightSpinner.setPreferredSize(new Dimension(52, 24));
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> performSearch());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.add(new JLabel("Query:"));
        row.add(queryField);
        row.add(new JLabel("Type:"));
        row.add(searchTypeBox);
        row.add(caseSensitiveBox);
        row.add(new JLabel("Left ctx:"));
        row.add(leftSpinner);
        row.add(new JLabel("Right ctx:"));
        row.add(rightSpinner);
        row.add(searchBtn);
        return row;
    }

    private JScrollPane buildResultsPanel() {
        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultsArea.setMargin(new Insets(6, 8, 6, 8));
        return new JScrollPane(resultsArea);
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(2, 8, 6, 8));
        statusLabel = new JLabel("Ready.");
        JButton exportBtn = new JButton("Export XML…");
        exportBtn.addActionListener(e -> exportXML());
        bar.add(statusLabel, BorderLayout.CENTER);
        bar.add(exportBtn, BorderLayout.EAST);
        return bar;
    }

    // ── actions ──────────────────────────────────────────────────────────────

    private void browseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            fileField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void loadFromFile() {
        String path = fileField.getText().trim();
        if (path.isEmpty()) { status("Enter a file path first."); return; }
        status("Loading file…");
        new SwingWorker<List<Sentence>, Void>() {
            protected List<Sentence> doInBackground() {
                return nlp.process(scraper.readFile(path));
            }
            protected void done() {
                try {
                    List<Sentence> s = get();
                    engine.loadCorpus(s);
                    status("Loaded " + s.size() + " sentences from file.");
                } catch (Exception ex) { status("Error: " + ex.getMessage()); }
            }
        }.execute();
    }

    private void loadFromURL() {
        String url = urlField.getText().trim();
        if (url.isEmpty()) { status("Enter a Wikipedia URL first."); return; }
        status("Scraping URL…");
        new SwingWorker<List<Sentence>, Void>() {
            protected List<Sentence> doInBackground() {
                return nlp.process(scraper.scrapeURL(url));
            }
            protected void done() {
                try {
                    List<Sentence> s = get();
                    engine.loadCorpus(s);
                    status("Loaded " + s.size() + " sentences from URL.");
                } catch (Exception ex) { status("Error: " + ex.getMessage()); }
            }
        }.execute();
    }

    private void performSearch() {
        String query = queryField.getText().trim();
        if (query.isEmpty()) { status("Enter a search query."); return; }

        String  type          = (String) searchTypeBox.getSelectedItem();
        boolean caseSensitive = caseSensitiveBox.isSelected();
        int     left          = (int) leftSpinner.getValue();
        int     right         = (int) rightSpinner.getValue();

        List<SearchResult> results = engine.search(query, type, caseSensitive, left, right);
        displayResults(results, query);
        status("Found " + results.size() + " result(s) for \"" + query + "\".");
    }

    private void displayResults(List<SearchResult> results, String query) {
        StringBuilder sb = new StringBuilder();
        for (SearchResult r : results) {
            sb.append(String.format("[%d]  Sentence %d%n", r.resultIndex + 1, r.sentence.index + 1));
            sb.append("     ");
            for (Token t : r.leftContext)  sb.append(t.word).append(" ");
            Token match = r.sentence.tokens.get(r.tokenIndex);
            sb.append("[").append(match.word).append("] ");
            for (Token t : r.rightContext) sb.append(t.word).append(" ");
            sb.append(String.format("%n     word=%-15s lemma=%-15s pos=%s%n%n",
                    match.word, match.lemma, match.pos));
        }
        if (results.isEmpty()) sb.append("No results found.");
        resultsArea.setText(sb.toString());
        resultsArea.setCaretPosition(0);
    }

    private void exportXML() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("results.xml"));
        chooser.setFileFilter(new FileNameExtensionFilter("XML files (*.xml)", "xml"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            exporter.export(engine.getAllResults(), path);
            status("Exported " + engine.getAllResults().size() + " results to " + path);
        }
    }

    private void status(String msg) {
        statusLabel.setText(msg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
