param(
    [Parameter(Mandatory = $true)][string]$BackupFile,
    [string]$ComposeFile = "backend/docker-compose.yml",
    [string]$ProjectName = "happiguest",
    [switch]$ConfirmDisposable
)

$ErrorActionPreference = "Stop"
if (-not $ConfirmDisposable) {
    throw "Refusing restore: pass -ConfirmDisposable only for a disposable PostgreSQL target"
}
$resolvedBackup = [System.IO.Path]::GetFullPath($BackupFile)
if (-not (Test-Path -LiteralPath $resolvedBackup -PathType Leaf)) { throw "Backup not found: $resolvedBackup" }

$containerBackup = "/tmp/happiguest-restore.dump"
docker compose -p $ProjectName -f $ComposeFile cp $resolvedBackup "postgres:$containerBackup"
if ($LASTEXITCODE -ne 0) { throw "docker compose cp failed with exit code $LASTEXITCODE" }
$restoreCommand = 'PGPASSWORD="$POSTGRES_PASSWORD" pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists --exit-on-error --no-owner --no-acl ' + $containerBackup
docker compose -p $ProjectName -f $ComposeFile exec -T postgres sh -c $restoreCommand
if ($LASTEXITCODE -ne 0) { throw "pg_restore failed with exit code $LASTEXITCODE" }
docker compose -p $ProjectName -f $ComposeFile exec -T postgres rm -f $containerBackup | Out-Null
Write-Output "Disposable restore completed from $resolvedBackup"
