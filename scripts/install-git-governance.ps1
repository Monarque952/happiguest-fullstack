[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"
$repoRoot = (git rev-parse --show-toplevel).Trim()
$hooksPath = Join-Path $repoRoot ".githooks"
New-Item -ItemType Directory -Force -Path $hooksPath | Out-Null
git config core.hooksPath .githooks
Write-Output "Hooks Git installés dans $hooksPath."
