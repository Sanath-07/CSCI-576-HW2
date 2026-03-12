/**
 * Adaptive block size decision for Mode 2
 * Uses variance-based quadtree decomposition
 */
public class BlockDecision {
    private int[][] blockMap;  // blockMap[y][x] = block size at position
    private int width;
    private int height;
    private static final double VARIANCE_THRESHOLD = 500.0;
    
    public BlockDecision(int width, int height) {
        this.width = width;
        this.height = height;
        this.blockMap = new int[height][width];
    }
    
    /**
     * Compute adaptive block sizes based on image variance
     */
    public void computeBlockSizes(byte[][] channel) {
        // Initialize all pixels with default block size
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                blockMap[y][x] = 8;  // Default to 8x8
            }
        }
        
        // Start with 16x16 blocks and subdivide if variance is high
        // Process the entire image in a grid pattern
        for (int startY = 0; startY < height; startY += 16) {
            for (int startX = 0; startX < width; startX += 16) {
                subdivideBlocks(channel, startX, startY, 16);
            }
        }
    }
    
    /**
     * Recursive quadtree subdivision
     */
    private void subdivideBlocks(byte[][] channel, int startX, int startY, int blockSize) {
        // Ensure block doesn't exceed the current processing region
        int maxX = Math.min(startX + blockSize, width);
        int maxY = Math.min(startY + blockSize, height);
        int actualWidth = maxX - startX;
        int actualHeight = maxY - startY;
        
        // If the block is too small or at image edge, don't subdivide
        if (blockSize <= 2 || actualWidth < blockSize || actualHeight < blockSize) {
            // Mark this block with its size
            for (int y = startY; y < maxY; y++) {
                for (int x = startX; x < maxX; x++) {
                    blockMap[y][x] = Math.min(blockSize, 8);  // Cap at 8x8 for DCT
                }
            }
            return;
        }
        
        // Calculate variance of this block
        double variance = calculateVariance(channel, startX, startY, maxX, maxY);
        
        // If variance is low enough, keep this block size
        if (variance <= VARIANCE_THRESHOLD) {
            // Mark this block with its size
            for (int y = startY; y < maxY; y++) {
                for (int x = startX; x < maxX; x++) {
                    blockMap[y][x] = Math.min(blockSize, 8);  // Cap at 8x8 for DCT
                }
            }
        } else {
            // Subdivide into 4 quadrants
            int halfSize = blockSize / 2;
            subdivideBlocks(channel, startX, startY, halfSize);
            subdivideBlocks(channel, startX + halfSize, startY, halfSize);
            subdivideBlocks(channel, startX, startY + halfSize, halfSize);
            subdivideBlocks(channel, startX + halfSize, startY + halfSize, halfSize);
        }
    }
    
    /**
     * Calculate variance of a rectangular region
     */
    private double calculateVariance(byte[][] channel, int x1, int y1, int x2, int y2) {
        int count = 0;
        double sum = 0.0;
        double sumSq = 0.0;
        
        for (int y = y1; y < y2 && y < height; y++) {
            for (int x = x1; x < x2 && x < width; x++) {
                int val = channel[y][x] & 0xFF;
                sum += val;
                sumSq += val * val;
                count++;
            }
        }
        
        if (count == 0) return 0.0;
        double mean = sum / count;
        double variance = (sumSq / count) - (mean * mean);
        return variance;
    }
    
    /**
     * Get the block size at a given location
     */
    public int getBlockSize(int x, int y) {
        if (x >= width || y >= height) return 8;
        return blockMap[y][x];
    }
    
    /**
     * Get the block map
     */
    public int[][] getBlockMap() {
        return blockMap;
    }
}
