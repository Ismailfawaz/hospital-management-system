@echo off
echo Compiling Hospital Management System...

REM Set classpath with all required JARs
set CLASSPATH=src\main\java\com\hospital\lib\javafx.base.jar;src\main\java\com\hospital\lib\javafx.controls.jar;src\main\java\com\hospital\lib\javafx.fxml.jar;src\main\java\com\hospital\lib\javafx.graphics.jar;src\main\java\com\hospital\lib\javafx.media.jar;src\main\java\com\hospital\lib\javafx.swing.jar;src\main\java\com\hospital\lib\javafx.web.jar;src\main\java\com\hospital\lib\javafx-swt.jar;src\main\java\com\hospital\lib\mysql-connector-j-9.4.0.jar

REM Create output directory
if not exist "out" mkdir out
if not exist "out\com" mkdir out\com
if not exist "out\com\hospital" mkdir out\com\hospital
if not exist "out\com\hospital\view" mkdir out\com\hospital\view

REM Compile Java files
javac -d out -cp "%CLASSPATH%" src\main\java\com\hospital\MainApp.java src\main\java\com\hospital\model\*.java src\main\java\com\hospital\dao\*.java src\main\java\com\hospital\controller\*.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo.
    echo Copying FXML files...
    xcopy /Y /I src\main\java\com\hospital\view\*.fxml out\com\hospital\view\ >nul 2>&1
    echo.
    echo Running application...
    echo.
    java -Djava.library.path="src\main\java\com\hospital\lib" --module-path "src\main\java\com\hospital\lib" --add-modules javafx.controls,javafx.fxml -cp "out" com.hospital.MainApp
) else (
    echo Compilation failed!
    pause
)
