$ErrorActionPreference = "Stop"

$jdkBin = "C:\Program Files\Java\jdk-21\bin"
$javac = Join-Path $jdkBin "javac.exe"
$java = Join-Path $jdkBin "java.exe"

$m2 = Join-Path $env:USERPROFILE ".m2\repository"
$junitJars = @(
    "$m2\org\junit\jupiter\junit-jupiter-api\5.10.2\junit-jupiter-api-5.10.2.jar",
    "$m2\org\junit\jupiter\junit-jupiter-engine\5.10.2\junit-jupiter-engine-5.10.2.jar",
    "$m2\org\junit\jupiter\junit-jupiter-params\5.10.2\junit-jupiter-params-5.10.2.jar",
    "$m2\org\junit\platform\junit-platform-commons\1.10.2\junit-platform-commons-1.10.2.jar",
    "$m2\org\junit\platform\junit-platform-engine\1.10.2\junit-platform-engine-1.10.2.jar",
    "$m2\org\junit\platform\junit-platform-launcher\1.10.2\junit-platform-launcher-1.10.2.jar",
    "$m2\org\opentest4j\opentest4j\1.3.0\opentest4j-1.3.0.jar",
    "$m2\org\apiguardian\apiguardian-api\1.1.2\apiguardian-api-1.1.2.jar"
)
$cp = ($junitJars -join ";")

if (Test-Path "out") { Remove-Item -Recurse -Force "out" }
New-Item -ItemType Directory -Force -Path "out\main" | Out-Null
New-Item -ItemType Directory -Force -Path "out\test" | Out-Null

$mainFiles = Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
& $javac -d "out\main" $mainFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

# GuiBlackBoxTest needs Selenium, which only Maven resolves
$testFiles = Get-ChildItem -Path "src\test\java" -Recurse -Filter "*.java" | Where-Object { $_.Name -ne "GuiBlackBoxTest.java" } | ForEach-Object { $_.FullName }
& $javac -cp "out\main;$cp" -d "out\test" $testFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$bankingExitCode = 0
& $java -cp "out\main;out\test;$cp" com.banking.TestRunner banking
if ($LASTEXITCODE -ne 0) { $bankingExitCode = $LASTEXITCODE }

& $java -cp "out\main;out\test;$cp" com.banking.TestRunner com.banking
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

exit $bankingExitCode
