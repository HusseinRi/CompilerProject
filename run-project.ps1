param(
    [ValidateSet('list', 'add', 'details', 'tests')]
    [string]$Mode = 'list',
    [switch]$Trace
)

$ErrorActionPreference = 'Stop'
$Mode = $Mode.ToLowerInvariant()
Push-Location $PSScriptRoot
try {
    $buildPath = Join-Path $PSScriptRoot 'out/interview'
    $antlrJar = Join-Path $PSScriptRoot 'lib/antlr-4.13.2-complete.jar'
    New-Item -ItemType Directory -Force -Path $buildPath | Out-Null
    $sourceFiles = @((Get-ChildItem gen/*.java).FullName) + @((Get-ChildItem src/*.java).FullName)
    & javac --release 23 -encoding UTF-8 -cp $antlrJar -d $buildPath $sourceFiles
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
    $classPath = $buildPath + ';' + $antlrJar

    if ($Mode -eq 'tests') {
        $testNames = @('TestListProducts', 'TestAddProduct', 'TestProductDetails')
        foreach ($testName in $testNames) {
            $logPath = Join-Path $buildPath ($testName + '.log')
            & java -cp $classPath $testName > $logPath
            if ($LASTEXITCODE -ne 0) { throw "$testName failed. See $logPath" }
            Write-Output "PASS $testName"
        }
        Write-Output "Test logs: $buildPath"
    } else {
        if ($Trace) {
            & java -cp $classPath TestInterview $Mode
        } else {
            $testName = @{list='TestListProducts'; add='TestAddProduct'; details='TestProductDetails'}[$Mode]
            & java -cp $classPath $testName
        }
        if ($LASTEXITCODE -ne 0) { throw 'Interview scenario failed.' }
    }
} finally {
    Pop-Location
}
