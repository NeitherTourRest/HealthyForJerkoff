$ErrorActionPreference = 'Stop'
$workspace = Split-Path -Parent $PSScriptRoot
Push-Location $workspace
try {
    New-Item -ItemType Directory -Force .tools/test-classes | Out-Null
    & javac -encoding UTF-8 -d .tools/test-classes app/src/main/java/org/healthyforjerkoff/Engine.java tests/EngineTest.java
    if ($LASTEXITCODE -ne 0) { throw 'Core compilation failed' }
    & java -cp .tools/test-classes org.healthyforjerkoff.EngineTest
    if ($LASTEXITCODE -ne 0) { throw 'Core tests failed' }
} finally { Pop-Location }
