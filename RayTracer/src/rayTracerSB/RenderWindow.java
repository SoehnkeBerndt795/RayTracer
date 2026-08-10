package rayTracerSB;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RenderWindow extends JPanel {

    private static final long serialVersionUID = 1L;
	private BufferedImage renderedImage;
    private final int imageWidth;
    private final int imageHeight;

    public RenderWindow(int imageWidth, int imageHeight, String windowTitle) {
        this.imageWidth  = imageWidth;
        this.imageHeight = imageHeight;
        this.renderedImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
        
        
        JFrame window = new JFrame(windowTitle);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.add(this);
        window.pack();
        window.setLocationRelativeTo(null); // Fenster zentrieren
        window.setVisible(true);
    }

    /** Setzt einen einzelnen Pixel (Farbe als Vec3, Werte 0.0 - 1.0) */
    public void setPixel(int pixelX, int pixelY, Vector3 rgbColor) {
    	int red   = (int) Math.min(Math.max(rgbColor.x * 255.0, 0), 255);
    	int green = (int) Math.min(Math.max(rgbColor.y * 255.0, 0), 255);
    	int blue  = (int) Math.min(Math.max(rgbColor.z * 255.0, 0), 255);

        int packedRgb = (red << 16) | (green << 8) | blue;
        renderedImage.setRGB(pixelX, pixelY, packedRgb);
    }

    /** Aktualisiert das sichtbare Bild — nach jeder Zeile aufrufen */
    public void refresh() {
        repaint();
    }

    /** Gibt das fertige Bild zurück (z.B. zum Speichern) */
    public BufferedImage getRenderedImage() {
        return renderedImage;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(imageWidth, imageHeight);
    }

    @Override
    protected void paintComponent(Graphics graphicsContext) {
        super.paintComponent(graphicsContext);
        graphicsContext.drawImage(renderedImage, 0, 0, null);
    }
}