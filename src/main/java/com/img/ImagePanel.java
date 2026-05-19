package com.img;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class ImagePanel extends JPanel {

    private static final Color BG = new Color(43, 43, 43);
    private static final Color FG = new Color(140, 140, 140);

    private BufferedImage image;
    private String placeholder;

    public ImagePanel(String placeholder) {
        this.placeholder = placeholder;
        setBackground(BG);
    }

    public void setImage(BufferedImage image) {
        this.image = image;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (image != null) {
            return new Dimension(image.getWidth(), image.getHeight());
        }
        return super.getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        var pw = getWidth();
        var ph = getHeight();

        g2.setColor(BG);
        g2.fillRect(0, 0, pw, ph);

        if (image == null) {
            g2.setColor(FG);
            var fm = g2.getFontMetrics();
            var textX = (pw - fm.stringWidth(placeholder)) / 2;
            var textY = (ph - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, textX, textY);
            g2.dispose();
            return;
        }

        var iw = image.getWidth();
        var ih = image.getHeight();
        var scale = Math.min((double) pw / iw, (double) ph / ih);
        var dw = (int) (iw * scale);
        var dh = (int) (ih * scale);
        var dx = (pw - dw) / 2;
        var dy = (ph - dh) / 2;

        g2.drawImage(image, dx, dy, dw, dh, null);
        g2.dispose();
    }
}
