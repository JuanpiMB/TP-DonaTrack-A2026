# Resolve an existing Python; never install one or change the system PATH.
$ErrorActionPreference = 'Stop'
$pythonCandidates = [System.Collections.Generic.List[string]]::new()
if ($env:DONATRACK_PYTHON) { $pythonCandidates.Add($env:DONATRACK_PYTHON) }
foreach ($name in @('python3', 'python')) {
  $command = Get-Command $name -CommandType Application -ErrorAction SilentlyContinue
  if ($command -and $command.Source -notmatch '\\Microsoft\\WindowsApps\\') {
    $pythonCandidates.Add($command.Source)
  }
}
# Codex launches this shell from dependencies/native/powershell. Use that
# known layout rather than enumerating the protected WindowsApps directory.
$dependenciesRoot = Split-Path (Split-Path $PSHOME -Parent) -Parent
$pythonCandidates.Add((Join-Path $dependenciesRoot 'python\python.exe'))
if (Get-Command Get-AppxPackage -ErrorAction SilentlyContinue) {
  foreach ($runtime in @(Get-AppxPackage -Name OpenAI.CodexPrimaryRuntime -ErrorAction SilentlyContinue)) {
    $pythonCandidates.Add((Join-Path $runtime.InstallLocation 'dependencies\python\python.exe'))
  }
}
$pythonExecutable = $pythonCandidates | Where-Object { Test-Path -LiteralPath $_ -PathType Leaf } | Select-Object -First 1
if (-not $pythonExecutable) {
  throw 'Python 3 no disponible. Indicá un ejecutable existente en DONATRACK_PYTHON; este script no instala runtimes.'
}
$previousBytecode = $env:PYTHONDONTWRITEBYTECODE
$previousUtf8 = $env:PYTHONUTF8
try {
  $env:PYTHONDONTWRITEBYTECODE = '1'
  $env:PYTHONUTF8 = '1'
  & $pythonExecutable @args
  $pythonResult = $LASTEXITCODE
} finally {
  $env:PYTHONDONTWRITEBYTECODE = $previousBytecode
  $env:PYTHONUTF8 = $previousUtf8
}
exit $pythonResult
