param (
    [Parameter(Mandatory=$true)]
    [string]$NotebookPath,

    [switch]$NoCode
)

$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot
if (-not $projectRoot) { $projectRoot = (Get-Location).Path }

$fullNotebookPath = (Resolve-Path $NotebookPath).Path
$notebookDir = Split-Path -Parent $fullNotebookPath
$baseName = [System.IO.Path]::GetFileNameWithoutExtension($fullNotebookPath)
$jupyterExe = Join-Path $projectRoot ".venv\Scripts\jupyter.exe"

$xelatex = Get-ChildItem -Path "C:\Program Files", "C:\Program Files (x86)", "$env:LOCALAPPDATA", "$env:ProgramData" -Filter "xelatex.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $xelatex) {
    throw "xelatex.exe not found. Make sure MiKTeX is installed."
}

if ($NoCode) {
    $outputDir = Join-Path $notebookDir "no-code"
    if (-not (Test-Path $outputDir)) {
        New-Item -ItemType Directory -Path $outputDir | Out-Null
    }
}
else {
    $outputDir = $notebookDir
}

Push-Location $notebookDir
try {
    if ($NoCode) {
        & $jupyterExe nbconvert --to latex --no-input "$baseName.ipynb"
    }
    else {
        & $jupyterExe nbconvert --to latex "$baseName.ipynb"
    }

    $texContent = Get-Content "$baseName.tex" -Raw
    $texContent -replace '\btag=', '' | Set-Content "$baseName.tex" -NoNewline

    & $xelatex.FullName -interaction=nonstopmode "`"$baseName.tex`""
    & $xelatex.FullName -interaction=nonstopmode "`"$baseName.tex`""

    if ($outputDir -ne $notebookDir) {
        Move-Item "$baseName.pdf" (Join-Path $outputDir "$baseName.pdf") -Force
    }

    Remove-Item "$baseName.tex", "$baseName.aux", "$baseName.log", "$baseName.out" -ErrorAction SilentlyContinue
    Remove-Item "$baseName`_files" -Recurse -Force -ErrorAction SilentlyContinue

    Write-Host "`nSuccess! Saved PDF to: $outputDir\$baseName.pdf" -ForegroundColor Green
}
finally {
    Pop-Location
}
