package java_src;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class ImageUtils {
    // Load food image from public/images/food, crop to center, and scale to card dimensions
    public static ImageIcon loadScaledImage(String filename, int targetWidth, int targetHeight) {
        try {
            // Locate image file inside your public/images/food folder
            File file = new File("./public/images/food/" + filename);
            if (!file.exists()) {
                // Create a simple placeholder image with the product name
                BufferedImage placeholder = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = placeholder.createGraphics();
                // Fill background with a light neutral color
                g.setColor(new Color(200, 200, 200, 255));
                g.fillRect(0, 0, targetWidth, targetHeight);
                // Draw the filename (without extension) centered
                g.setColor(Color.DARK_GRAY);
                g.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, targetHeight / 10)));
                String text = filename.replaceAll("\\.[^.]+$", "");
                FontMetrics fm = g.getFontMetrics();
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getAscent();
                int x = (targetWidth - textWidth) / 2;
                int y = (targetHeight + textHeight) / 2 - fm.getDescent();
                g.drawString(text, x, y);
                g.dispose();
                return new ImageIcon(placeholder);
            }

            BufferedImage originalImage = ImageIO.read(file);
            if (originalImage == null) return null;

            // Crop to center (Aspect-Ratio matching layout)
            int width = originalImage.getWidth();
            int height = originalImage.getHeight();
            int cropSize = Math.min(width, height);
            int x = (width - cropSize) / 2;
            int y = (height - cropSize) / 2;
            BufferedImage croppedImage = originalImage.getSubimage(x, y, cropSize, cropSize);

            // Scale to target size with high-quality rendering
            Image scaledImage = croppedImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        } catch (Exception e) {
            System.err.println("Failed to load image " + filename + ": " + e.getMessage());
            return null;
        }
    }
}
