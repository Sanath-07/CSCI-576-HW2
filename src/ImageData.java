/**
 * ImageData represents raw RGB image data
 */
public class ImageData {
    public int width;
    public int height;
    public byte[][] rChannel;  // [y][x]
    public byte[][] gChannel;  // [y][x]
    public byte[][] bChannel;  // [y][x]

    public ImageData(int width, int height) {
        this.width = width;
        this.height = height;
        this.rChannel = new byte[height][width];
        this.gChannel = new byte[height][width];
        this.bChannel = new byte[height][width];
    }

    /**
     * Get unsigned byte value (0-255)
     */
    public int getUnsignedByte(byte b) {
        return b & 0xFF;
    }

    /**
     * Get pixel as RGB array
     */
    public int[] getPixel(int x, int y) {
        return new int[] {
            getUnsignedByte(rChannel[y][x]),
            getUnsignedByte(gChannel[y][x]),
            getUnsignedByte(bChannel[y][x])
        };
    }
}
