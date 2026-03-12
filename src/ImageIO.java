import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Handles reading RGB files and writing DCT files
 */
public class ImageIO {
    
    /**
     * Read a raw RGB image file
     * Format: R G B R G B ... for each pixel row-major order
     * Returns null if file not found or format error
     */
    public static ImageData readRGBFile(String filepath, int width, int height) {
        try {
            int planeSize = width * height;
            byte[] bytes = new byte[planeSize * 3];

            FileInputStream fis = new FileInputStream(new File(filepath));
            int bytesRead = fis.read(bytes);
            fis.close();

            if (bytesRead != planeSize * 3) {
                System.err.println("Warning: Expected " + (planeSize * 3) + " bytes, got " + bytesRead);
                return null;
            }

            ImageData image = new ImageData(width, height);
            int ind = 0;
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    // File format is planar: all R first, then all G, then all B
                    image.rChannel[y][x] = bytes[ind];
                    image.gChannel[y][x] = bytes[ind + planeSize];
                    image.bChannel[y][x] = bytes[ind + planeSize * 2];
                    ind++;
                }
            }

            return image;

        } catch (IOException e) {
            System.err.println("Error reading RGB file: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Write DCT coefficients to file
     * Format: blockSize startX startY [coefficients] for each block
     */
    public static void saveDCTFile(String outputPath, EncoderDecoder encoder) {
        try {
            DataOutputStream dos = new DataOutputStream(
                new FileOutputStream(outputPath)
            );
            
            List<CompressedBlock> blocks = encoder.getCompressedBlocks();
            dos.writeInt(blocks.size());  // Number of blocks
            
            for (CompressedBlock block : blocks) {
                dos.writeInt(block.blockSize);
                dos.writeInt(block.startX);
                dos.writeInt(block.startY);
                
                // Write coefficients
                writeCoefficients(dos, block.rCoeffs);
                writeCoefficients(dos, block.gCoeffs);
                writeCoefficients(dos, block.bCoeffs);
            }
            
            dos.close();
            System.out.println("DCT file saved to: " + outputPath);
            
        } catch (IOException e) {
            System.err.println("Error writing DCT file: " + e.getMessage());
        }
    }
    
    /**
     * Write coefficient matrix to stream
     */
    private static void writeCoefficients(DataOutputStream dos, int[][] coeffs) throws IOException {
        dos.writeInt(coeffs.length);
        dos.writeInt(coeffs[0].length);
        
        for (int[] row : coeffs) {
            for (int coeff : row) {
                dos.writeShort(coeff);
            }
        }
    }
    
    /**
     * Load DCT file
     */
    public static EncoderDecoder loadDCTFile(String filepath, ImageData dummy) {
        try {
            DataInputStream dis = new DataInputStream(new FileInputStream(filepath));
            
            int numBlocks = dis.readInt();
            EncoderDecoder dummy_encoder = new EncoderDecoder(dummy, 1);
            
            for (int i = 0; i < numBlocks; i++) {
                int blockSize = dis.readInt();
                int startX = dis.readInt();
                int startY = dis.readInt();
                
                CompressedBlock block = new CompressedBlock(blockSize, startX, startY);
                block.rCoeffs = readCoefficients(dis);
                block.gCoeffs = readCoefficients(dis);
                block.bCoeffs = readCoefficients(dis);
                
                dummy_encoder.getCompressedBlocks().add(block);
            }
            
            dis.close();
            return dummy_encoder;
            
        } catch (IOException e) {
            System.err.println("Error reading DCT file: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Read coefficient matrix from stream
     */
    private static int[][] readCoefficients(DataInputStream dis) throws IOException {
        int rows = dis.readInt();
        int cols = dis.readInt();
        int[][] coeffs = new int[rows][cols];
        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                coeffs[i][j] = dis.readShort();
            }
        }
        
        return coeffs;
    }
    
    /**
     * Calculate bits-per-pixel of DCT file after zipping
     */
    public static double calculateBPP(String dctFilePath, int width, int height) {
        try {
            // Read DCT file
            byte[] dctData = Files.readAllBytes(Paths.get(dctFilePath));
            
            // Zip it
            String zipPath = dctFilePath + ".zip";
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath))) {
                ZipEntry entry = new ZipEntry("data");
                zos.putNextEntry(entry);
                zos.write(dctData);
                zos.closeEntry();
            }
            
            // Get zipped size
            long zippedSize = new File(zipPath).length();
            double bpp = (double) (zippedSize * 8) / (width * height);
            
            // Clean up
            new File(zipPath).delete();
            
            return bpp;
            
        } catch (IOException e) {
            System.err.println("Error calculating BPP: " + e.getMessage());
            return Double.MAX_VALUE;
        }
    }
}
