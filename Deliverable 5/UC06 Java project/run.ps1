$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$jdkBin = "C:\Program Files\Java\jdk-11.0.30\bin"
$java = Join-Path $jdkBin "java.exe"
$fxModulePath = "lib\javafx-base-11.0.2-win.jar;lib\javafx-graphics-11.0.2-win.jar;lib\javafx-controls-11.0.2-win.jar"
$cp = "out\main;lib\sqlite-jdbc-3.46.0.0.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-nop-1.7.36.jar"

Write-Host "Launching AutonomyEgypt RAS - UC06 Provide Vehicle Guidance..."
& $java --module-path $fxModulePath --add-modules javafx.controls,javafx.graphics -cp $cp com.autonomyegypt.ras.view.RasUc06App
