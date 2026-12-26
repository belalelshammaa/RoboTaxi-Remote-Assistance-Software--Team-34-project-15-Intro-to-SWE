$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$jdkBin = "C:\Program Files\Java\jdk-11.0.30\bin"
$javac = Join-Path $jdkBin "javac.exe"
$fxModulePath = "lib\javafx-base-11.0.2-win.jar;lib\javafx-graphics-11.0.2-win.jar;lib\javafx-controls-11.0.2-win.jar"
$cpMain = "lib\sqlite-jdbc-3.46.0.0.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-nop-1.7.36.jar"
$cpTest = "out\main;$cpMain;lib\junit-platform-console-standalone-1.10.2.jar"

New-Item -ItemType Directory -Force -Path "out\main" | Out-Null
New-Item -ItemType Directory -Force -Path "out\test" | Out-Null

Write-Host "Compiling main sources (Java 11 + JavaFX + SQLite JDBC)..."
$mainFiles = Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 --release 11 --module-path $fxModulePath --add-modules javafx.controls,javafx.graphics -cp $cpMain -d "out\main" $mainFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Compiling test sources (JUnit 5)..."
$testFiles = Get-ChildItem -Path "src\test\java" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 --release 11 -cp $cpTest -d "out\test" $testFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Compilation succeeded: $($mainFiles.Count) main files, $($testFiles.Count) test files."
