/**
 * Utility to generate test RGB images
 * Creates simple test patterns (gradients, noise, etc.)
 */
import java.io.*;

public class TestImageGenerator {
    
    /**
     * Generate a simple gradient test image
     */
    public static void generateGradient(String outputPath, int width, int height) {
        try {
            FileOutputStream fos = new FileOutputStream(outputPath);
            
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    // Red gradient across X
                    int r = (x * 255) / width;
                    // Green gradient across Y
                    int g = (y * 255) / height;
                    // Blue constant
                    int b = 128;
                    
                    fos.write((byte) r);
                    fos.write((byte) g);
                    fos.write((byte) b);
                }
            }
            
            fos.close();
            System.out.println("Generated gradient image: " + outputPath);
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Generate a checkerboard pattern
     */
    public static void generateCheckerboard(String outputPath, int width, int height) {
        try {
            FileOutputStream fos = new FileOutputStream(outputPath);
            int blockSize = 16;
            
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int blockX = x / blockSize;
                    int blockY = y / blockSize;
                    
                    int value = ((blockX + blockY) % 2) * 255;
                    
                    fos.write((byte) value);  // R
                    fos.write((byte) value);  // G
                    fos.write((byte) value);  // B
                }
            }
            
            fos.close();
            System.out.println("Generated checkerboard image: " + outputPath);
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Generate random noise
     */
    public static void generateNoise(String outputPath, int width, int height) {
        try {
            FileOutputStream fos = new FileOutputStream(outputPath);
            java.util.Random rand = new java.util.Random();
            
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    fos.write((byte) rand.nextInt(256));  // R
                    fos.write((byte) rand.nextInt(256));  // G
                    fos.write((byte) rand.nextInt(256));  // B
                }
            }
            
            fos.close();
            System.out.println("Generated noise image: " + outputPath);
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Generate a mixed pattern (useful for testing adaptive blocks)
     */
    public static void generateMixed(String outputPath, int width, int height) {
        try {
            FileOutputStream fos = new FileOutputStream(outputPath);
            java.util.Random rand = new java.util.Random();
            
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int value;
                    
                    // Divided regions with different patterns
                    if (x < width / 2 && y < height / 2) {
                        // Top-left: smooth gradient
                        value = (x + y) * 128 / (width + height);
                    } else if (x >= width / 2 && y < height / 2) {
                        // Top-right: noise
                        value = rand.nextInt(256);
                    } else if (x < width / 2 && y >= height / 2) {
                        // Bottom-left: checkerboard
                        int blockSize = 8;
                        int bx = (x / blockSize) % 2;
                        int by = (y / blockSize) % 2;
                        value = ((bx ^ by) == 0) ? 0 : 255;
                    } else {
                        // Bottom-right: stripes
                        value = ((x / 16) % 2) * 255;
                    }
                    
                    fos.write((byte) value);  // R
                    fos.write((byte) value);  // G
                    fos.write((byte) value);  // B
                }
            }
            
            fos.close();
            System.out.println("Generated mixed pattern image: " + outputPath);
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * Usage: java TestImageGenerator <pattern> <output.rgb> [width] [height]
     */
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java TestImageGenerator <pattern> <output.rgb> [width] [height]");
            System.out.println();
            System.out.println("Patterns: gradient, checkerboard, noise, mixed");
            System.out.println("Default size: 512x512");
            System.out.println();
            System.out.println("Examples:");
            System.out.println("  java TestImageGenerator gradient gradient.rgb");
            System.out.println("  java TestImageGenerator noise noise.rgb 256 256");
            System.out.println("  java TestImageGenerator mixed mixed.rgb 512 512");
            return;
        }
        
        String pattern = args[0];
        String outputPath = args[1];
        int width = (args.length > 2) ? Integer.parseInt(args[2]) : 512;
        int height = (args.length > 3) ? Integer.parseInt(args[3]) : 512;
        
        System.out.println("Generating " + width + "x" + height + " " + pattern + " image...");
        
        switch (pattern.toLowerCase()) {
            case "gradient":
                generateGradient(outputPath, width, height);
                break;
            case "checkerboard":
                generateCheckerboard(outputPath, width, height);
                break;
            case "noise":
                generateNoise(outputPath, width, height);
                break;
            case "mixed":
                generateMixed(outputPath, width, height);
                break;
            default:
                System.out.println("Unknown pattern: " + pattern);
        }
    }
}
