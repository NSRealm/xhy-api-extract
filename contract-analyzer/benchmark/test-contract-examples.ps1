[CmdletBinding()]
param([string] $Python)

$ErrorActionPreference = 'Stop'
$runner = Join-Path $PSScriptRoot 'test_contract_examples.py'
if ($Python) {
    & $Python $runner
    exit $LASTEXITCODE
}
$candidates = @('python', 'py')
$roots = @((Join-Path $env:LOCALAPPDATA 'Python'),
    (Join-Path ([Environment]::GetFolderPath('UserProfile')) 'AppData/Local/Python'))
foreach ($localPython in ($roots | Select-Object -Unique)) {
    if (-not (Test-Path -LiteralPath $localPython)) { continue }
    $candidates += @(Get-ChildItem -Path (Join-Path $localPython 'pythoncore-*/python.exe') -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime -Descending | ForEach-Object { $_.FullName })
}
foreach ($candidate in $candidates) {
    if (-not (Get-Command $candidate -ErrorAction SilentlyContinue)) { continue }
    try {
        & $candidate -c 'import sys; sys.exit(0 if sys.version_info >= (3, 9) else 1)' 2>$null
        if ($LASTEXITCODE -ne 0) { continue }
    } catch { continue }
    & $candidate $runner
    exit $LASTEXITCODE
}
throw 'Python 3.9+ is required. Pass -Python with the full path to python.exe.'
