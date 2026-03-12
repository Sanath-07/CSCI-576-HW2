import java.io.*;
import java.util.*;

/**
 * Represents a compressed DCT block with its metadata
 */
public class CompressedBlock {
    public int blockSize;
    public int startX, startY;
    public int[][] rCoeffs, gCoeffs, bCoeffs;
    
    public CompressedBlock(int blockSize, int startX, int startY) {
        this.blockSize = blockSize;
        this.startX = startX;
        this.startY = startY;
        this.rCoeffs = new int[blockSize][blockSize];
        this.gCoeffs = new int[blockSize][blockSize];
        this.bCoeffs = new int[blockSize][blockSize];
    }
}

/**
 * Manages encoding and decoding of the entire image
 */
class EncoderDecoder {
    private ImageData original;
    private ImageData reconstructed;
    private List<CompressedBlock> compressedBlocks;
    private int mode;
    private int Q;
    private BlockDecision blockDecision;
    
    public EncoderDecoder(ImageData original, int mode) {
        this.original = original;
        this.mode = mode;
        this.compressedBlocks = new ArrayList<>();
        this.reconstructed = new ImageData(original.width, original.height);
    }
    
    /**
     * Encode the image
     */
    public void encode(int Q) {
        this.Q = Q;
        compressedBlocks.clear();
        System.out.println("Starting encode with Q=" + Q + ", mode=" + mode + ", original=" + original.width + "x" + original.height);
        
        if (mode == 1) {
            System.out.println("Calling encodeMode1");
            encodeMode1(Q);
        } else if (mode == 2) {
            encodeMode2(Q);
        }
        System.out.println("Encoded " + compressedBlocks.size() + " blocks");
    }
    
    /**
     * Mode 1: Fixed 8x8 blocks
     */
    private void encodeMode1(int Q) {
        System.out.println("Starting mode 1 encoding, image size: " + original.width + "x" + original.height);
        int blockCount = 0;
        int minX = Integer.MAX_VALUE, maxX = 0;
        int minY = Integer.MAX_VALUE, maxY = 0;
        
        for (int blockY = 0; blockY < original.height; blockY += 8) {
            for (int blockX = 0; blockX < original.width; blockX += 8) {
                int h = Math.min(8, original.height - blockY);
                int w = Math.min(8, original.width - blockX);
                
                minX = Math.min(minX, blockX);
                maxX = Math.max(maxX, blockX + w);
                minY = Math.min(minY, blockY);
                maxY = Math.max(maxY, blockY + h);
                
                if (h < 8 || w < 8) {
                    // Handle edge blocks with padding
                    encodeBlockPadded(blockX, blockY, 8, Q);
                } else {
                    encodeBlock(blockX, blockY, 8, Q);
                }
                blockCount++;
            }
        }
        System.out.println("Processed " + blockCount + " blocks in mode 1");
        System.out.println("Block coverage: X=" + minX + ".." + maxX + " Y=" + minY + ".." + maxY);
        System.out.println("Coverage size: " + (maxX - minX) + "x" + (maxY - minY));
    }
    
    /**
     * Mode 2: Adaptive NxN blocks
     */
    private void encodeMode2(int Q) {
        blockDecision = new BlockDecision(original.width, original.height);
        blockDecision.computeBlockSizes(original.rChannel);
        
        // Process blocks, skipping already processed ones
        boolean[][] processed = new boolean[original.height][original.width];
        
        for (int y = 0; y < original.height; y++) {
            for (int x = 0; x < original.width; x++) {
                if (!processed[y][x]) {
                    int blockSize = blockDecision.getBlockSize(x, y);
                    if (blockSize == 0) blockSize = 8;
                    
                    int h = Math.min(blockSize, original.height - y);
                    int w = Math.min(blockSize, original.width - x);
                    
                    if (h < blockSize || w < blockSize) {
                        encodeBlockPadded(x, y, blockSize, Q);
                    } else {
                        encodeBlock(x, y, blockSize, Q);
                    }
                    
                    // Mark as processed
                    for (int py = y; py < y + h && py < original.height; py++) {
                        for (int px = x; px < x + w && px < original.width; px++) {
                            processed[py][px] = true;
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Encode a block
     */
    private void encodeBlock(int startX, int startY, int blockSize, int Q) {
        if (startX == 0 && startY == 0) {
            System.out.println("Encoding first block at " + startX + "," + startY + " size " + blockSize + " Q=" + Q);
        }
        try {
            CompressedBlock block = new CompressedBlock(blockSize, startX, startY);
            
            // Extract and process each channel
            double[][] rBlock = extractBlock(original.rChannel, startX, startY, blockSize);
            double[][] gBlock = extractBlock(original.gChannel, startX, startY, blockSize);
            double[][] bBlock = extractBlock(original.bChannel, startX, startY, blockSize);
            
            // DCT
            double[][] rDCT = DCTEngine.dct2D(rBlock);
            double[][] gDCT = DCTEngine.dct2D(gBlock);
            double[][] bDCT = DCTEngine.dct2D(bBlock);
            
            // Quantize
            block.rCoeffs = Quantizer.quantize(rDCT, Q);
            block.gCoeffs = Quantizer.quantize(gDCT, Q);
            block.bCoeffs = Quantizer.quantize(bDCT, Q);
            
            compressedBlocks.add(block);
            if (startX == 0 && startY == 0) {
                System.out.println("Added first block, total blocks: " + compressedBlocks.size());
            }
        } catch (Exception e) {
            System.err.println("Exception in encodeBlock: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Encode a block with padding for edge cases
     */
    private void encodeBlockPadded(int startX, int startY, int blockSize, int Q) {
        CompressedBlock block = new CompressedBlock(blockSize, startX, startY);
        
        double[][] rBlock = extractBlockPadded(original.rChannel, startX, startY, blockSize);
        double[][] gBlock = extractBlockPadded(original.gChannel, startX, startY, blockSize);
        double[][] bBlock = extractBlockPadded(original.bChannel, startX, startY, blockSize);
        
        double[][] rDCT = DCTEngine.dct2D(rBlock);
        double[][] gDCT = DCTEngine.dct2D(gBlock);
        double[][] bDCT = DCTEngine.dct2D(bBlock);
        
        block.rCoeffs = Quantizer.quantize(rDCT, Q);
        block.gCoeffs = Quantizer.quantize(gDCT, Q);
        block.bCoeffs = Quantizer.quantize(bDCT, Q);
        
        compressedBlocks.add(block);
    }
    
    /**
     * Decode the image
     */
    public ImageData decode(int Q) {
        this.Q = Q;
        
        System.out.println("=== DECODE DIAGNOSTICS ===");
        System.out.println("Reconstructed image: " + reconstructed.width + "x" + reconstructed.height);
        System.out.println("Blocks to decode: " + compressedBlocks.size());
        
        // Initialize pixel tracking
        int pixelsFilled = 0;
        int pixelsExpected = reconstructed.width * reconstructed.height;
        
        for (CompressedBlock block : compressedBlocks) {
            int blockPixels = decodeBlock(block);
            pixelsFilled += blockPixels;
        }
        
        System.out.println("Pixels filled: " + pixelsFilled + " / " + pixelsExpected);
        System.out.println("Coverage: " + (100.0 * pixelsFilled / pixelsExpected) + "%");
        System.out.println("Decoded " + compressedBlocks.size() + " blocks successfully");
        System.out.println("=========================");
        
        return reconstructed;
    }
    
    /**
     * Decode a block - returns number of pixels decoded
     */
    private int decodeBlock(CompressedBlock block) {
        // Dequantize
        double[][] rDCT = Quantizer.dequantize(block.rCoeffs, Q);
        double[][] gDCT = Quantizer.dequantize(block.gCoeffs, Q);
        double[][] bDCT = Quantizer.dequantize(block.bCoeffs, Q);
        
        // IDCT
        double[][] rBlock = DCTEngine.idct2D(rDCT);
        double[][] gBlock = DCTEngine.idct2D(gDCT);
        double[][] bBlock = DCTEngine.idct2D(bDCT);
        
        int pixelCount = 0;
        
        // Place back into image
        for (int y = 0; y < block.blockSize && block.startY + y < reconstructed.height; y++) {
            for (int x = 0; x < block.blockSize && block.startX + x < reconstructed.width; x++) {
                int px = block.startX + x;
                int py = block.startY + y;
                
                // Ensure we're within bounds
                if (py >= 0 && py < reconstructed.height && px >= 0 && px < reconstructed.width) {
                    reconstructed.rChannel[py][px] = clampToByte(rBlock[y][x] + 128.0);
                    reconstructed.gChannel[py][px] = clampToByte(gBlock[y][x] + 128.0);
                    reconstructed.bChannel[py][px] = clampToByte(bBlock[y][x] + 128.0);
                    pixelCount++;
                }
            }
        }
        
        return pixelCount;
    }
    
    private double[][] extractBlock(byte[][] channel, int startX, int startY, int blockSize) {
        double[][] block = new double[blockSize][blockSize];
        for (int y = 0; y < blockSize; y++) {
            for (int x = 0; x < blockSize; x++) {
                block[y][x] = (double) (channel[startY + y][startX + x] & 0xFF) - 128.0;
            }
        }
        return block;
    }

    private double[][] extractBlockPadded(byte[][] channel, int startX, int startY, int blockSize) {
        double[][] block = new double[blockSize][blockSize];
        for (int y = 0; y < blockSize; y++) {
            for (int x = 0; x < blockSize; x++) {
                int px = startX + x;
                int py = startY + y;
                if (px < original.width && py < original.height) {
                    block[y][x] = (double) (channel[py][px] & 0xFF) - 128.0;
                } else {
                    block[y][x] = 0.0;  // Zero padding (center value after level shift)
                }
            }
        }
        return block;
    }
    
    /**
     * Clamp value to byte range
     */
    private byte clampToByte(double value) {
        int clamped = (int) Math.round(Math.max(0, Math.min(255, value)));
        return (byte) clamped;
    }
    
    /**
     * Get compressed blocks
     */
    public List<CompressedBlock> getCompressedBlocks() {
        return compressedBlocks;
    }
    
    /**
     * Get block decision
     */
    public BlockDecision getBlockDecision() {
        return blockDecision;
    }
}
