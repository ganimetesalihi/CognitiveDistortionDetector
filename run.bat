@echo off
javac -d out -sourcepath src src\app\Main.java src\bench\Benchmark.java
if errorlevel 1 exit /b 1
java -cp out app.Main
