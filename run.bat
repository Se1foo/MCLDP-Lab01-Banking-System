@echo off
echo ============================================================
echo Compiling and Running Multi-Channel Banking System (MVC)
echo ============================================================

if not exist bin mkdir bin

echo Compiling Java source files...
javac -d bin src\com\mclpd\banking\model\*.java src\com\mclpd\banking\model\adapter\*.java src\com\mclpd\banking\model\command\*.java src\com\mclpd\banking\model\observer\*.java src\com\mclpd\banking\view\*.java src\com\mclpd\banking\controller\*.java src\com\mclpd\banking\Main.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)

echo Compilation successful! Launching Swing windows...
java -cp bin com.mclpd.banking.Main
