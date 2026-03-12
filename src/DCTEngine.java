/**
 * DCT/IDCT Implementation for NxN blocks
 */
public class DCTEngine {
    
    /**
     * Compute 2D DCT of an NxN block
     * Input: block[y][x] with block size NxN
     * Output: dct[v][u] - DCT coefficients
     */
    public static double[][] dct2D(double[][] block) {
        int N = block.length;
        double[][] dct = new double[N][N];
        
        // Apply 1D DCT to rows
        double[][] temp = new double[N][N];
        for (int y = 0; y < N; y++) {
            temp[y] = dct1D(block[y]);
        }
        
        // Apply 1D DCT to columns
        for (int x = 0; x < N; x++) {
            double[] col = new double[N];
            for (int y = 0; y < N; y++) {
                col[y] = temp[y][x];
            }
            double[] dctCol = dct1D(col);
            for (int y = 0; y < N; y++) {
                dct[y][x] = dctCol[y];
            }
        }
        
        return dct;
    }
    
    /**
     * Compute 2D IDCT of an NxN block
     * Input: dct[v][u] - DCT coefficients
     * Output: block[y][x] - spatial domain block
     */
    public static double[][] idct2D(double[][] dct) {
        int N = dct.length;
        double[][] block = new double[N][N];
        
        // Apply 1D IDCT to rows
        double[][] temp = new double[N][N];
        for (int v = 0; v < N; v++) {
            temp[v] = idct1D(dct[v]);
        }
        
        // Apply 1D IDCT to columns
        for (int x = 0; x < N; x++) {
            double[] col = new double[N];
            for (int v = 0; v < N; v++) {
                col[v] = temp[v][x];
            }
            double[] blockCol = idct1D(col);
            for (int y = 0; y < N; y++) {
                block[y][x] = blockCol[y];
            }
        }
        
        return block;
    }
    
    /**
     * 1D DCT
     * Uses normalized DCT-II formula so that DCT and IDCT are proper inverses
     */
    private static double[] dct1D(double[] input) {
        int N = input.length;
        double[] output = new double[N];
        
        for (int u = 0; u < N; u++) {
            double cu = (u == 0) ? 1.0 / Math.sqrt(2.0) : 1.0;
            double sum = 0.0;
            for (int x = 0; x < N; x++) {
                double cosine = Math.cos(Math.PI * (2.0 * x + 1.0) * u / (2.0 * N));
                sum += input[x] * cosine;
            }
            // Apply normalized scaling: sqrt(2/N) * Cu factor
            output[u] = Math.sqrt(2.0 / N) * cu * sum;
        }
        
        return output;
    }
    
    /**
     * 1D IDCT
     * Uses normalized DCT-II formula so that DCT and IDCT are proper inverses
     */
    private static double[] idct1D(double[] input) {
        int N = input.length;
        double[] output = new double[N];
        
        for (int x = 0; x < N; x++) {
            double sum = 0.0;
            for (int u = 0; u < N; u++) {
                double cu = (u == 0) ? 1.0 / Math.sqrt(2.0) : 1.0;
                double cosine = Math.cos(Math.PI * (2.0 * x + 1.0) * u / (2.0 * N));
                sum += cu * input[u] * cosine;
            }
            // Apply same normalized scaling: sqrt(2/N) factor
            // This ensures DCT(IDCT(x)) = x and IDCT(DCT(x)) = x
            output[x] = Math.sqrt(2.0 / N) * sum;
        }
        
        return output;
    }
}
