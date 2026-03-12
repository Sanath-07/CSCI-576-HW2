import java.nio.file.*;
import java.util.zip.*;
import java.io.*;

/**
 * Auto-Q solver: finds Q value to satisfy BPP target
 */
public class AutoQSolver {
    
    /**
     * Find optimal Q to achieve target BPP within 10% tolerance
     * Returns the Q value that best achieves the target
     */
    public static int findOptimalQ(EncoderDecoder encoder, ImageData image,
                                    String baseOutputPath, double targetBPP) {

        // Binary search for the smallest Q where BPP ≤ targetBPP.
        // BPP decreases monotonically as Q increases, so binary search is valid.
        // When no Q achieves the target, fall back to Q=0 (best quality).

        int low = 0;
        int high = 20;
        int bestQ = -1;
        double bestBPP = Double.MAX_VALUE;
        String dctPath = baseOutputPath + ".dct";

        System.out.println("Binary search: target BPP ≤ " + String.format("%.4f", targetBPP));

        while (low <= high) {
            int mid = (low + high) / 2;

            encoder.encode(mid);
            ImageIO.saveDCTFile(dctPath, encoder);
            double bpp = ImageIO.calculateBPP(dctPath, image.width, image.height);
            System.out.println("  Q=" + mid + ": BPP=" + String.format("%.4f", bpp));

            if (bpp <= targetBPP) {
                bestQ = mid;
                bestBPP = bpp;
                high = mid - 1;  // Try smaller Q for better quality
            } else {
                low = mid + 1;   // Need more compression
            }
        }

        if (bestQ >= 0) {
            System.out.println("Auto-Q complete: Q=" + bestQ + ", BPP=" + String.format("%.4f", bestBPP) +
                              " (target: " + String.format("%.4f", targetBPP) + ")");
            return bestQ;
        } else {
            System.out.println("WARNING: No Q value achieves target BPP " + String.format("%.4f", targetBPP));
            System.out.println("Auto-Q complete: Using Q=0 (best quality) since target is unachievable");
            return 0;
        }
    }
    
    /**
     * Binary search for optimal Q (faster alternative)
     */
    public static int findOptimalQBinary(EncoderDecoder encoder, ImageData image,
                                          String baseOutputPath, double targetBPP) {
        
        int low = 0;
        int high = 20;
        int bestQ = 1;
        double bestBPP = Double.MAX_VALUE;
        
        while (low <= high) {
            int mid = (low + high) / 2;
            
            encoder.encode(mid);
            String dctPath = baseOutputPath + ".DCT";
            ImageIO.saveDCTFile(dctPath, encoder);
            
            double bpp = ImageIO.calculateBPP(dctPath, image.width, image.height);
            System.out.println("Binary search: Q=" + mid + ", BPP=" + String.format("%.4f", bpp));
            
            if (bpp < targetBPP) {
                // Too much compression, reduce Q (less quantization)
                high = mid - 1;
            } else if (bpp > targetBPP + 0.01) {
                // Not enough compression, increase Q (more quantization)
                low = mid + 1;
            } else {
                // Close enough
                bestQ = mid;
                bestBPP = bpp;
                break;
            }
            
            if (Math.abs(bpp - targetBPP) < Math.abs(bestBPP - targetBPP)) {
                bestQ = mid;
                bestBPP = bpp;
            }
        }
        
        System.out.println("Selected Q=" + bestQ + " for BPP=" + String.format("%.4f", bestBPP));
        return bestQ;
    }
}
