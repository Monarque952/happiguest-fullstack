[CmdletBinding()]
param(
    [switch]$Apply
)

$ErrorActionPreference = "Stop"
$repoRoot = (git rev-parse --show-toplevel).Trim()
$currentWorktree = (Get-Location).Path
$mainRef = "origin/main"

git fetch origin --prune | Out-Null

$lines = @(git worktree list --porcelain)
$worktrees = @()
$path = $null
$branch = $null

foreach ($line in $lines) {
    if ($line -like "worktree *") {
        if ($path -and $branch) { $worktrees += [pscustomobject]@{ Path = $path; Branch = $branch } }
        $path = $line.Substring(9)
        $branch = $null
    } elseif ($line -like "branch refs/heads/*") {
        $branch = $line.Substring("branch refs/heads/".Length)
    }
}
if ($path -and $branch) { $worktrees += [pscustomobject]@{ Path = $path; Branch = $branch } }

$candidates = @()
foreach ($worktree in $worktrees) {
    if ($worktree.Branch -eq "main" -or [IO.Path]::GetFullPath($worktree.Path) -eq [IO.Path]::GetFullPath($currentWorktree)) { continue }

    git show-ref --verify --quiet "refs/remotes/origin/$($worktree.Branch)"
    $remoteExists = $LASTEXITCODE -eq 0
    git merge-base --is-ancestor $worktree.Branch $mainRef
    $merged = $LASTEXITCODE -eq 0
    $dirty = @(git -C $worktree.Path status --porcelain).Count -gt 0

    if (-not $remoteExists -and $merged -and -not $dirty) {
        $candidates += $worktree
    }
}

if ($candidates.Count -eq 0) {
    Write-Output "Aucun worktree fusionné, distant supprimé et propre à nettoyer."
    git worktree prune
    exit 0
}

Write-Output "Worktrees candidats :"
$candidates | ForEach-Object { Write-Output "- $($_.Branch) -> $($_.Path)" }

if (-not $Apply) {
    Write-Output "Mode aperçu uniquement. Relancer avec -Apply pour supprimer les worktrees et branches locales listés."
    exit 0
}

foreach ($candidate in $candidates) {
    git worktree remove $candidate.Path
    git branch -d $candidate.Branch
}
git worktree prune
Write-Output "Nettoyage terminé."
