$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$jdkBin = "C:\Program Files\Java\jdk-11.0.30\bin"
$java = Join-Path $jdkBin "java.exe"
$cp = "out\main;out\test;lib\sqlite-jdbc-3.46.0.0.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-nop-1.7.36.jar;lib\junit-platform-console-standalone-1.10.2.jar"

Write-Host "Running JUnit 5 test suite..."
& $java -cp $cp org.junit.platform.console.ConsoleLauncher --scan-classpath --class-path "out\test" --details=tree
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
