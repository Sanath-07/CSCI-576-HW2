import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * GUI for displaying reconstructed image and block boundaries
 */
public class ImageDisplay extends JFrame {
    private ImagePanel imagePanel;
    
    public ImageDisplay(ImageData imageData, EncoderDecoder encoder, int mode) {
        this.setTitle("DCT Image Codec - Reconstructed Image");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        imagePanel = new ImagePanel(imageData, encoder, mode);
        this.add(imagePanel);
        
        this.setSize(Math.min(1000, imageData.width + 50),
                     Math.min(800, imageData.height + 50));
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }
    
    /**
     * Panel that renders the image with optional block boundaries
     */
    private static class ImagePanel extends JPanel {
        private ImageData imageData;
        private EncoderDecoder encoder;
        private BufferedImage displayImage;
        private boolean showBlockBoundaries = false;
        private int mode;
        
        public ImagePanel(ImageData imageData, EncoderDecoder encoder, int mode) {
            this.imageData = imageData;
            this.encoder = encoder;
            this.mode = mode;
            this.displayImage = createBufferedImage(imageData);
            
            // Add key listener for 'B' key
            this.setFocusable(true);
            this.addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyChar() == 'b' || e.getKeyChar() == 'B') {
                        showBlockBoundaries = !showBlockBoundaries;
                        repaint();
                    } else if (e.getKeyChar() == 'q' || e.getKeyChar() == 'Q') {
                        System.exit(0);
                    }
                }
            });
        }
        
        /**
         * Create BufferedImage from ImageData
         */
        private BufferedImage createBufferedImage(ImageData data) {
            BufferedImage img = new BufferedImage(data.width, data.height, 
                                                   BufferedImage.TYPE_INT_RGB);
            
            for (int y = 0; y < data.height; y++) {
                for (int x = 0; x < data.width; x++) {
                    int r = data.rChannel[y][x] & 0xFF;
                    int g = data.gChannel[y][x] & 0xFF;
                    int b = data.bChannel[y][x] & 0xFF;
                    
                    // TYPE_INT_RGB expects 0xAARRGGBB format 
                    // Set alpha to 0xFF (fully opaque)
                    int rgb = 0xFF000000 | (r << 16) | (g << 8) | b;
                    img.setRGB(x, y, rgb);
                }
            }
            
            return img;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            
            // Draw image, scaled if necessary
            int panelWidth = this.getWidth();
            int panelHeight = this.getHeight();
            
            double scaleX = (double) panelWidth / imageData.width;
            double scaleY = (double) panelHeight / imageData.height;
            double scale = Math.min(scaleX, scaleY) * 0.95;  // Leave margin
            
            int displayWidth = (int) (imageData.width * scale);
            int displayHeight = (int) (imageData.height * scale);
            
            g2d.drawImage(displayImage, 
                         (panelWidth - displayWidth) / 2,
                         (panelHeight - displayHeight) / 2,
                         displayWidth,
                         displayHeight,
                         null);
            
            // Draw block boundaries if enabled
            if (showBlockBoundaries) {
                drawBlockBoundaries(g2d, scale, (panelWidth - displayWidth) / 2, 
                                   (panelHeight - displayHeight) / 2);
            }
            
            // Draw instructions
            drawInstructions(g2d);
        }
        
        /**
         * Draw block boundaries
         */
        private void drawBlockBoundaries(Graphics2D g2d, double scale, 
                                        int offsetX, int offsetY) {
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(1.0f));
            
            if (mode == 1) {
                // Fixed 8x8 blocks
                for (int x = 0; x <= imageData.width; x += 8) {
                    int screenX = offsetX + (int) (x * scale);
                    g2d.drawLine(screenX, offsetY, screenX, 
                               offsetY + (int) (imageData.height * scale));
                }
                for (int y = 0; y <= imageData.height; y += 8) {
                    int screenY = offsetY + (int) (y * scale);
                    g2d.drawLine(offsetX, screenY, 
                               offsetX + (int) (imageData.width * scale), screenY);
                }
            } else if (mode == 2) {
                // Adaptive blocks
                BlockDecision blockDecision = encoder.getBlockDecision();
                if (blockDecision != null) {
                    int[][] blockMap = blockDecision.getBlockMap();
                    boolean[][] drawn = new boolean[imageData.height][imageData.width];
                    
                    for (int y = 0; y < imageData.height; y++) {
                        for (int x = 0; x < imageData.width; x++) {
                            if (!drawn[y][x]) {
                                int blockSize = blockMap[y][x];
                                
                                // Draw block boundary
                                int x1 = x;
                                int y1 = y;
                                int x2 = Math.min(x + blockSize, imageData.width);
                                int y2 = Math.min(y + blockSize, imageData.height);
                                
                                int sx1 = offsetX + (int) (x1 * scale);
                                int sy1 = offsetY + (int) (y1 * scale);
                                int sx2 = offsetX + (int) (x2 * scale);
                                int sy2 = offsetY + (int) (y2 * scale);
                                
                                g2d.drawRect(sx1, sy1, sx2 - sx1, sy2 - sy1);
                                
                                // Mark as drawn
                                for (int dy = y1; dy < y2; dy++) {
                                    for (int dx = x1; dx < x2; dx++) {
                                        drawn[dy][dx] = true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        /**
         * Draw instructions
         */
        private void drawInstructions(Graphics2D g2d) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            
            String[] instructions = {
                "Press 'B' to toggle block boundaries",
                "Press 'Q' to quit"
            };
            
            int y = 20;
            for (String instr : instructions) {
                g2d.drawString(instr, 10, y);
                y += 20;
            }
        }
    }
}
