DCT Image Codec - Execution Instructions
==========================================

COMPILATION
-----------
Run the build script for your platform:
  - Linux/macOS: ./build.sh
  - Windows: build.bat

This will compile all Java source files in the src/ directory and place binaries in the bin/ directory.


EXECUTION
---------
Run the program with the following syntax:

  java DCTCodec <InputImage> <M> <Q> <B>

Where:
  <InputImage>  - Path to input image (raw RGB format with .rgb extension)
  <M>           - Mode: 1 for fixed 8x8 block DCT, 2 for adaptive NxN block DCT
  <Q>           - Quantization exponent: positive integer or -1 for auto-compute
  <B>           - Target bits-per-pixel: positive float or -1.0 if not used
  
Note: Exactly one of Q or B must be -1. The other must be a positive value.


EXAMPLE USAGE
-------------
  # Mode 1 with Q=0 (no quantization)
  java DCTCodec image.rgb 1 0 -1
  
  # Mode 1 with Q=5 (divide by 32)
  java DCTCodec image.rgb 1 5 -1
  
  # Mode 2 adaptive blocks with Q=2
  java DCTCodec image.rgb 2 2 -1
  
  # Mode 1 auto-Q to achieve 1.5 bits-per-pixel
  java DCTCodec image.rgb 1 -1 1.5
  
  # Mode 2 auto-Q to achieve 1.0 bits-per-pixel
  java DCTCodec image.rgb 2 -1 1.0


DISPLAY CONTROLS
----------------
  B or b  - Toggle block boundary overlay on/off


OUTPUT FILES
------------
The program will generate a .DCT file (e.g., image.DCT) containing the compressed coefficients.
The reconstructed image will be displayed in a window on screen.
