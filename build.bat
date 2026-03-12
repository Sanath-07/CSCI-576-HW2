@echo off
REM Build script for DCT Codec

echo Compiling DCT Codec...
cd src

javac DCTCodec.java ImageData.java DCTEngine.java Quantizer.java BlockDecision.java CompressedBlock.java ImageIO.java AutoQSolver.java ImageDisplay.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilation successful!
    echo.
    echo Moving compiled files to bin...
    move *.class ..\bin\
    echo.
    echo Ready to run. Usage:
    echo   java -cp bin DCTCodec input.rgb mode Q B
    echo.
    echo Examples:
    echo   java -cp bin DCTCodec Example.rgb 1 0 -1
    echo   java -cp bin DCTCodec Example.rgb 1 10 -1
    echo   java -cp bin DCTCodec Example.rgb 2 1 -1
    echo   java -cp bin DCTCodec Example.rgb 1 -1 1.5
    echo   java -cp bin DCTCodec Example.rgb 2 -1 1.5
) else (
    echo Compilation failed!
)

cd ..
