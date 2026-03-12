/**
 * Main entry point for DCT-based image codec
 * Usage: java DCTCodec InputImage M Q B
 */
public class DCTCodec {
    
    public static void main(String[] args) {
        // Parse command line arguments
        if (args.length != 4) {
            printUsage();
            return;
        }
        
        String inputImagePath = args[0];
        int mode = -1;
        int Q = -1;
        double B = -1.0;
        
        try {
            mode = Integer.parseInt(args[1]);
            Q = Integer.parseInt(args[2]);
            B = Double.parseDouble(args[3]);
        } catch (NumberFormatException e) {
            System.err.println("Error parsing arguments: " + e.getMessage());
            printUsage();
            return;
        }
        
        // Validate parameters
        if (mode != 1 && mode != 2) {
            System.err.println("Error: Mode must be 1 or 2, got " + mode);
            return;
        }
        
        if ((Q >= 0 && B >= 0) || (Q < 0 && B < 0)) {
            System.err.println("Error: Exactly one of Q or B must be -1 (auto)");
            return;
        }
        
        if (B >= 0 && B <= 0) {
            System.err.println("Error: B must be -1 or positive");
            return;
        }
        
        // Determine image dimensions (hardcoded for now, can be made configurable)
        // Typical test images: 512x512, 256x256, etc.
        int width = 512;
        int height = 512;
        
        System.out.println("=== DCT Image Codec ===");
        System.out.println("Input: " + inputImagePath);
        System.out.println("Mode: " + mode);
        System.out.println("Q: " + Q);
        System.out.println("B: " + B);
        System.out.println("Image size: " + width + "x" + height);
        
        // Read input image
        System.out.println("\n[1] Reading input image...");
        ImageData original = ImageIO.readRGBFile(inputImagePath, width, height);
        if (original == null) {
            System.err.println("Failed to read image file");
            return;
        }
        System.out.println("Image loaded successfully, size: " + original.width + "x" + original.height);
        
        // Create encoder/decoder
        System.out.println("\n[2] Creating encoder...");
        EncoderDecoder encoder = new EncoderDecoder(original, mode);
        
        // Determine Q value (either from input or auto-compute)
        int finalQ = Q;
        if (Q < 0) {
            // Auto-compute Q based on B
            System.out.println("\n[3] Auto-computing Q to achieve BPP≤" + B);
            String baseOutputPath = inputImagePath + ".tmp";
            finalQ = AutoQSolver.findOptimalQ(encoder, original, baseOutputPath, B);
            System.out.println("Auto-Q selected Q=" + finalQ);
            // Clean up temp file
        }
        
        // Encode
        System.out.println("\n[4] Encoding image with Q=" + finalQ + "...");
        encoder.encode(finalQ);
        
        // Get output path
        String outputPath = inputImagePath;
        int lastDot = outputPath.lastIndexOf('.');
        if (lastDot > 0) {
            outputPath = outputPath.substring(0, lastDot);
        }
        outputPath += ".DCT";
        
        // Save DCT file
        System.out.println("\n[5] Saving DCT file: " + outputPath);
        ImageIO.saveDCTFile(outputPath, encoder);
        
        // Calculate and display BPP
        double achievedBPP = Double.MAX_VALUE;
        try {
            achievedBPP = ImageIO.calculateBPP(outputPath, original.width, original.height);
            System.out.println("Achieved BPP: " + String.format("%.6f", achievedBPP));
        } catch (Exception e) {
            System.err.println("Error calculating BPP: " + e.getMessage());
        }
        if (B > 0) {
            System.out.println("Target BPP: " + String.format("%.6f", B));
            System.out.println("Difference: " + String.format("%.6f", Math.abs(achievedBPP - B)));
        }
        
        // Decode
        System.out.println("\n[6] Decoding image...");
        ImageData reconstructed = encoder.decode(finalQ);
        System.out.println("Decoding complete");
        
        // Detailed diagnostic: Check pixel values
        System.out.println("\n=== PIXEL VALUE DIAGNOSTICS ===");
        int[][] rSamples = new int[4][4];
        int[][] gSamples = new int[4][4];
        int[][] bSamples = new int[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                int x = i * (reconstructed.width / 4);
                int y = j * (reconstructed.height / 4);
                rSamples[i][j] = reconstructed.rChannel[y][x] & 0xFF;
                gSamples[i][j] = reconstructed.gChannel[y][x] & 0xFF;
                bSamples[i][j] = reconstructed.bChannel[y][x] & 0xFF;
            }
        }
        
        System.out.println("R channel samples:");
        for (int[] row : rSamples) System.out.println("  " + java.util.Arrays.toString(row));
        System.out.println("G channel samples:");
        for (int[] row : gSamples) System.out.println("  " + java.util.Arrays.toString(row));
        System.out.println("B channel samples:");
        for (int[] row : bSamples) System.out.println("  " + java.util.Arrays.toString(row));
        
        // Check if all channels are identical
        boolean allSame = true;
        for (int y = 0; y < Math.min(256, reconstructed.height) && allSame; y++) {
            for (int x = 0; x < Math.min(256, reconstructed.width) && allSame; x++) {
                if (reconstructed.rChannel[y][x] != reconstructed.gChannel[y][x] ||
                    reconstructed.gChannel[y][x] != reconstructed.bChannel[y][x]) {
                    allSame = false;
                }
            }
        }
        if (allSame) {
            System.out.println("WARNING: Channels are IDENTICAL (grayscale)!");
        } else {
            System.out.println("OK: Channels are properly distinct");
        }
        System.out.println("==============================\n");
        
        // Calculate PSNR for reference
        double psnr = calculatePSNR(original, reconstructed);
        System.out.println("PSNR: " + String.format("%.2f", psnr) + " dB");
        
        // Save reconstructed image as PNG for verification
        String pngPath = outputPath.replace(".DCT", "_reconstructed.png");
        try {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                reconstructed.width, reconstructed.height, java.awt.image.BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < reconstructed.height; y++) {
                for (int x = 0; x < reconstructed.width; x++) {
                    int r = reconstructed.rChannel[y][x] & 0xFF;
                    int g = reconstructed.gChannel[y][x] & 0xFF;
                    int b = reconstructed.bChannel[y][x] & 0xFF;
                    img.setRGB(x, y, (r << 16) | (g << 8) | b);
                }
            }
            javax.imageio.ImageIO.write(img, "PNG", new java.io.File(pngPath));
            System.out.println("Saved reconstructed PNG: " + pngPath);
        } catch (Exception e) {
            System.err.println("Could not save PNG: " + e.getMessage());
        }

        // Display reconstructed image
        System.out.println("\n[7] Displaying reconstructed image...");
        System.out.println("Press 'B' to toggle block boundaries");
        System.out.println("Press 'Q' to quit");

        final ImageData finalReconstructed = reconstructed;
        final int finalMode = mode;
        final EncoderDecoder finalEncoder = encoder;
        javax.swing.SwingUtilities.invokeLater(() ->
            new ImageDisplay(finalReconstructed, finalEncoder, finalMode));
    }
    
    /**
     * Calculate Peak Signal-to-Noise Ratio
     */
    private static double calculatePSNR(ImageData original, ImageData reconstructed) {
        double mse = 0.0;
        int totalPixels = original.width * original.height * 3;
        
        for (int y = 0; y < original.height; y++) {
            for (int x = 0; x < original.width; x++) {
                int rOrig = original.rChannel[y][x] & 0xFF;
                int gOrig = original.gChannel[y][x] & 0xFF;
                int bOrig = original.bChannel[y][x] & 0xFF;
                
                int rRecon = reconstructed.rChannel[y][x] & 0xFF;
                int gRecon = reconstructed.gChannel[y][x] & 0xFF;
                int bRecon = reconstructed.bChannel[y][x] & 0xFF;
                
                mse += Math.pow(rOrig - rRecon, 2);
                mse += Math.pow(gOrig - gRecon, 2);
                mse += Math.pow(bOrig - bRecon, 2);
            }
        }
        
        mse /= totalPixels;
        
        if (mse == 0) return Double.POSITIVE_INFINITY;
        
        double psnr = 10.0 * Math.log10(255.0 * 255.0 / mse);
        return psnr;
    }
    
    private static void printUsage() {
        System.out.println("Usage: java DCTCodec InputImage M Q B");
        System.out.println();
        System.out.println("Parameters:");
        System.out.println("  InputImage  - Path to input image (.rgb format)");
        System.out.println("  M           - Mode: 1 (fixed 8x8) or 2 (adaptive NxN)");
        System.out.println("  Q           - Quantization step exponent (-1 for auto, or positive integer)");
        System.out.println("  B           - Target bits-per-pixel (-1.0 for auto by Q, or positive float)");
        System.out.println();
        System.out.println("Constraint: Exactly one of Q or B must be -1 (auto)");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java DCTCodec Example.rgb 1 0 -1");
        System.out.println("  java DCTCodec Example.rgb 1 10 -1");
        System.out.println("  java DCTCodec Example.rgb 2 1 -1");
        System.out.println("  java DCTCodec Example.rgb 1 -1 1.5");
        System.out.println("  java DCTCodec Example.rgb 2 -1 1.5");
    }
}
