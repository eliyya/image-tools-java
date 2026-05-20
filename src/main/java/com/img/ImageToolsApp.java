package com.img;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import java.awt.Color;
import java.awt.FileDialog;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class ImageToolsApp {

    private BufferedImage originalImage;
    private BufferedImage bufferImage;
    private JFrame frame;
    private ImagePanel leftPanel;
    private ImagePanel rightPanel;
    private HistogramPanel leftHist;
    private HistogramPanel rightHist;
    private JMenuItem bwItem;
    private JMenuItem invertItem;
    private JMenuItem resetItem;
    private JMenuItem swapItem;
    private JMenuItem saveItem;
    private JMenuItem binaryItem;
    private String currentFileName;
    private String lastDirectory;

    private static final Color BG_DARK = new Color(43, 43, 43);
    private static final Color BG_MID = new Color(60, 63, 65);
    private static final Color FG_LIGHT = new Color(187, 187, 187);

    public void start() {
        buildUI();
        frame.setVisible(true);
    }

    private void buildUI() {
        frame = new JFrame("Image Tools");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG_DARK);

        leftPanel = new ImagePanel("Original");
        rightPanel = new ImagePanel("Buffer");

        var imageSplit = makeSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);

        leftHist = new HistogramPanel();
        rightHist = new HistogramPanel();
        var leftHistScroll = new JScrollPane(leftHist);
        var rightHistScroll = new JScrollPane(rightHist);
        styleScrollPane(leftHistScroll);
        styleScrollPane(rightHistScroll);

        var histSplit = makeSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftHistScroll, rightHistScroll);

        var verticalSplit = makeSplitPane(JSplitPane.VERTICAL_SPLIT, imageSplit, histSplit);
        verticalSplit.setResizeWeight(0.7);
        frame.add(verticalSplit);

        buildMenuItems();

        var menuBar = new JMenuBar();
        menuBar.setBackground(BG_MID);
        menuBar.setForeground(FG_LIGHT);
        menuBar.setBorderPainted(false);

        var fileMenu = makeMenu("File");
        fileMenu.add(openItem());
        fileMenu.add(saveItem);

        var toolsMenu = makeMenu("Tools");
        toolsMenu.add(bwItem);
        toolsMenu.add(invertItem);
        toolsMenu.add(binaryItem);
        toolsMenu.addSeparator();
        toolsMenu.add(resetItem);
        toolsMenu.add(swapItem);

        var aboutMenu = makeMenu("About");
        var aboutItem = new JMenuItem("Acerca de");
        aboutItem.setBackground(BG_MID);
        aboutItem.setForeground(FG_LIGHT);
        aboutItem.addActionListener(e ->
            JOptionPane.showMessageDialog(frame,
                "Image Tools v1.0\n\nCreado con Java Swing\n© 2026 - Image Tools",
                "Acerca de",
                JOptionPane.INFORMATION_MESSAGE)
        );
        aboutMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        menuBar.add(aboutMenu);
        frame.setJMenuBar(menuBar);
    }

    private JSplitPane makeSplitPane(int orientation, java.awt.Component left, java.awt.Component right) {
        var split = new JSplitPane(orientation, left, right);
        split.setBackground(BG_DARK);
        split.setForeground(FG_LIGHT);
        split.setDividerSize(5);
        split.setResizeWeight(0.5);
        return split;
    }

    private JMenu makeMenu(String title) {
        var menu = new JMenu(title);
        menu.setBackground(BG_MID);
        menu.setForeground(FG_LIGHT);
        return menu;
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.getViewport().setBackground(BG_DARK);
        sp.setBackground(BG_DARK);
    }

    private void buildMenuItems() {
        bwItem = new JMenuItem("Blanco y negro");
        bwItem.setBackground(BG_MID);
        bwItem.setForeground(FG_LIGHT);
        bwItem.setEnabled(false);
        bwItem.addActionListener(e -> {
            bufferImage = toGrayscale(originalImage);
            rightPanel.setImage(bufferImage);
            rightHist.setImage(bufferImage);
        });

        invertItem = new JMenuItem("Invertir colores");
        invertItem.setBackground(BG_MID);
        invertItem.setForeground(FG_LIGHT);
        invertItem.setEnabled(false);
        invertItem.addActionListener(e -> {
            bufferImage = toInverted(originalImage);
            rightPanel.setImage(bufferImage);
            rightHist.setImage(bufferImage);
        });

        binaryItem = new JMenuItem("Binarizar");
        binaryItem.setBackground(BG_MID);
        binaryItem.setForeground(FG_LIGHT);
        binaryItem.setEnabled(false);
        binaryItem.addActionListener(e -> {
            try {
                var threshold = 128;
                bufferImage = toBinary(originalImage, threshold);
                rightPanel.setImage(bufferImage);
                rightHist.setImage(bufferImage);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Valor inválido", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        resetItem = new JMenuItem("Restaurar original");
        resetItem.setBackground(BG_MID);
        resetItem.setForeground(FG_LIGHT);
        resetItem.setEnabled(false);
        resetItem.addActionListener(e -> {
            bufferImage = deepCopy(originalImage);
            rightPanel.setImage(bufferImage);
            rightHist.setImage(bufferImage);
        });

        swapItem = new JMenuItem("Swap buffer/original");
        swapItem.setBackground(BG_MID);
        swapItem.setForeground(FG_LIGHT);
        swapItem.setEnabled(false);
        swapItem.addActionListener(e -> {
            var temp = deepCopy(originalImage);
            originalImage = deepCopy(bufferImage);
            bufferImage = temp;
            leftPanel.setImage(originalImage);
            rightPanel.setImage(bufferImage);
            leftHist.setImage(originalImage);
            rightHist.setImage(bufferImage);
        });

        saveItem = new JMenuItem("Guardar imagen");
        saveItem.setBackground(BG_MID);
        saveItem.setForeground(FG_LIGHT);
        saveItem.setEnabled(false);
        saveItem.addActionListener(e -> {
            if (bufferImage == null) return;
            var now = java.time.LocalDateTime.now();
            var dateStr = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm"));
            var suggestedName = (currentFileName != null ? currentFileName : "imagen") + "_editada_" + dateStr + ".png";
            var dialog = new FileDialog(frame, "Guardar imagen", FileDialog.SAVE);
            if (lastDirectory != null) dialog.setDirectory(lastDirectory);
            dialog.setFile(suggestedName);
            dialog.setVisible(true);
            if (dialog.getFile() != null) {
                try {
                    var file = new java.io.File(dialog.getDirectory(), dialog.getFile());
                    if (!ImageIO.write(bufferImage, "png", file)) {
                        JOptionPane.showMessageDialog(frame, "No se pudo guardar la imagen", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private JMenuItem openItem() {
        var item = new JMenuItem("Abrir imagen");
        item.setBackground(BG_MID);
        item.setForeground(FG_LIGHT);
        item.addActionListener(e -> {
            var dialog = new FileDialog(frame, "Abrir imagen", FileDialog.LOAD);
            dialog.setFile("*.jpg;*.jpeg;*.png;*.gif;*.bmp");
            if (lastDirectory != null) dialog.setDirectory(lastDirectory);
            dialog.setVisible(true);
            if (dialog.getFile() != null) {
                try {
                    lastDirectory = dialog.getDirectory();
                    var file = new java.io.File(dialog.getDirectory(), dialog.getFile());
                    originalImage = ImageIO.read(file);
                    bufferImage = ImageIO.read(file);
                    currentFileName = file.getName();
                    if (currentFileName.contains(".")) {
                        currentFileName = currentFileName.substring(0, currentFileName.lastIndexOf('.'));
                    }

                    leftPanel.setImage(originalImage);
                    rightPanel.setImage(bufferImage);

                    leftHist.setImage(originalImage);
                    rightHist.setImage(bufferImage);

                    bwItem.setEnabled(true);
                    invertItem.setEnabled(true);
                    binaryItem.setEnabled(true);
                    resetItem.setEnabled(true);
                    swapItem.setEnabled(true);
                    saveItem.setEnabled(true);
                    frame.setTitle("Image Tools - " + file.getName());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Error al abrir la imagen", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        return item;
    }

    private BufferedImage toGrayscale(BufferedImage src) {
        var dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (var y = 0; y < src.getHeight(); y++) {
            for (var x = 0; x < src.getWidth(); x++) {
                var rgb = src.getRGB(x, y);
                var r = (rgb >> 16) & 0xFF;
                var g = (rgb >> 8) & 0xFF;
                var b = rgb & 0xFF;
                var gray = (int) (0.299 * r + 0.587 * g + 0.114 * b);
                var grayRgb = new Color(gray, gray, gray).getRGB();
                dest.setRGB(x, y, grayRgb);
            }
        }
        return dest;
    }

    private BufferedImage toBinary(BufferedImage src, int threshold) {
        var dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (var y = 0; y < src.getHeight(); y++) {
            for (var x = 0; x < src.getWidth(); x++) {
                var rgb = src.getRGB(x, y);
                var r = (rgb >> 16) & 0xFF;
                var g = (rgb >> 8) & 0xFF;
                var b = rgb & 0xFF;
                var gray = (int) (0.299 * r + 0.587 * g + 0.114 * b);
                var binary = gray < threshold ? 0 : 255;
                dest.setRGB(x, y, new Color(binary, binary, binary).getRGB());
            }
        }
        return dest;
    }

    private BufferedImage toInverted(BufferedImage src) {
        var dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (var y = 0; y < src.getHeight(); y++) {
            for (var x = 0; x < src.getWidth(); x++) {
                var rgb = src.getRGB(x, y);
                var r = 255 - ((rgb >> 16) & 0xFF);
                var g = 255 - ((rgb >> 8) & 0xFF);
                var b = 255 - (rgb & 0xFF);
                dest.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        return dest;
    }

    private BufferedImage deepCopy(BufferedImage src) {
        var copy = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (var y = 0; y < src.getHeight(); y++) {
            for (var x = 0; x < src.getWidth(); x++) {
                copy.setRGB(x, y, src.getRGB(x, y));
            }
        }
        return copy;
    }
}
