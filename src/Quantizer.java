/**
 * Quantization and dequantization
 */
public class Quantizer {
    
    /**
     * Forward quantization: coeff / 2^Q
     * Q=0: divisor=1 (no quantization)
     * Q=5: divisor=32
     * Q=10: divisor=1024
     * Q=12: divisor=4096
     * Exponential scaling for maximum compression
     */
    public static int[][] quantize(double[][] coeffs, int Q) {
        int rows = coeffs.length;
        int cols = coeffs[0].length;
        int[][] quantized = new int[rows][cols];
        double divisor = Math.pow(2.0, Q);
        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (Double.isNaN(coeffs[i][j]) || Double.isInfinite(coeffs[i][j])) {
                    System.out.println("NaN/Infinite coeff at " + i + "," + j + ": " + coeffs[i][j]);
                    quantized[i][j] = 0;
                } else {
                    quantized[i][j] = (int) Math.round(coeffs[i][j] / divisor);
                }
            }
        }
        
        return quantized;
    }
    
    /**
     * Inverse quantization: quantized * 2^Q
     */
    public static double[][] dequantize(int[][] quantized, int Q) {
        int rows = quantized.length;
        int cols = quantized[0].length;
        double[][] coeffs = new double[rows][cols];
        double multiplier = Math.pow(2.0, Q);
        
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                coeffs[i][j] = quantized[i][j] * multiplier;
            }
        }
        
        return coeffs;
    }
}
