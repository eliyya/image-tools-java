package com.img;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;

public class HistogramPanel extends JPanel {

    private static final Color BG = new Color(43, 43, 43);
    private static final Color FG = new Color(160, 160, 160);
    private static final Color GRID = new Color(70, 70, 70);
    private static final Color BORDER = new Color(55, 55, 55);

    private int[] redHist;
    private int[] greenHist;
    private int[] blueHist;
    private int maxCount = 1;

    public HistogramPanel() {
        setPreferredSize(new Dimension(600, 200));
        setBackground(BG);
    }

    public void setImage(BufferedImage image) {
        if (image == null) {
            redHist = null;
            greenHist = null;
            blueHist = null;
            repaint();
            return;
        }

        redHist = new int[256];
        greenHist = new int[256];
        blueHist = new int[256];

        for (var y = 0; y < image.getHeight(); y++) {
            for (var x = 0; x < image.getWidth(); x++) {
                var rgb = image.getRGB(x, y);
                redHist[(rgb >> 16) & 0xFF]++;
                greenHist[(rgb >> 8) & 0xFF]++;
                blueHist[rgb & 0xFF]++;
            }
        }

        maxCount = 1;
        for (var i = 0; i < 256; i++) {
            if (redHist[i] > maxCount) maxCount = redHist[i];
            if (greenHist[i] > maxCount) maxCount = greenHist[i];
            if (blueHist[i] > maxCount) maxCount = blueHist[i];
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        var w = getWidth();
        var h = getHeight();
        var marginL = 60;
        var marginR = 20;
        var marginT = 20;
        var marginB = 30;
        var chartW = w - marginL - marginR;
        var chartH = h - marginT - marginB;
        var baseY = marginT + chartH;

        g2.setColor(BG);
        g2.fillRect(0, 0, w, h);

        g2.setColor(BORDER);
        g2.drawRect(0, 0, w - 1, h - 1);

        if (redHist == null) {
            g2.setColor(FG);
            g2.drawString("Abre una imagen para ver el histograma RGB", 20, h / 2);
            g2.dispose();
            return;
        }

        g2.setColor(GRID);
        g2.setStroke(new BasicStroke(1f));

        var xTicks = new int[]{0, 50, 100, 150, 200, 255};
        for (var tick : xTicks) {
            var x = marginL + (int) ((double) tick / 255 * chartW);
            g2.drawLine(x, baseY, x, baseY + 5);
            g2.drawString(String.valueOf(tick), x - 10, baseY + 18);
        }

        var yTickCount = 4;
        for (var i = 0; i <= yTickCount; i++) {
            var y = marginT + chartH - (int) ((double) i / yTickCount * chartH);
            g2.drawLine(marginL - 5, y, marginL, y);
            var val = (int) ((double) i / yTickCount * maxCount);
            var label = val >= 1000 ? (val / 1000) + "K" : String.valueOf(val);
            g2.drawString(label, marginL - 50, y + 4);
        }

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(80, 80, 80));
        g2.drawLine(marginL, marginT, marginL, baseY);
        g2.drawLine(marginL, baseY, marginL + chartW, baseY);

        g2.setStroke(new BasicStroke(2f));
        drawCurve(g2, redHist, new Color(255, 80, 80), marginL, chartW, chartH, marginT);
        drawCurve(g2, greenHist, new Color(80, 200, 80), marginL, chartW, chartH, marginT);
        drawCurve(g2, blueHist, new Color(80, 130, 255), marginL, chartW, chartH, marginT);

        g2.setColor(FG);
        g2.drawString("R", marginL + 5, marginT + 15);
        g2.drawString("G", marginL + 25, marginT + 15);
        g2.drawString("B", marginL + 45, marginT + 15);

        g2.dispose();
    }

    private void drawCurve(Graphics2D g2, int[] hist, Color color, int marginL, int chartW, int chartH, int marginT) {
        var step = (double) chartW / 255;
        var baseY = marginT + chartH;

        var fill = new GeneralPath();
        fill.moveTo(marginL, baseY);

        var line = new GeneralPath();
        line.moveTo(marginL, baseY - (double) hist[0] / maxCount * chartH);

        for (var i = 1; i < 256; i++) {
            var x = marginL + i * step;
            var y = baseY - (double) hist[i] / maxCount * chartH;
            line.lineTo(x, y);
            fill.lineTo(x, y);
        }

        fill.lineTo(marginL + chartW, baseY);
        fill.closePath();

        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
        g2.fill(fill);

        g2.setColor(color);
        g2.draw(line);
    }
}
