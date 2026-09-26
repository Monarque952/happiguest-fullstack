param(
    [string]$ComposeFile = "backend/docker-compose.yml",
    [string]$ProjectName = "happiguest",
    [string]$OutputFile = "backend/backups/happiguest-$(Get-Date -Format yyyyMMdd-HHmmss).dump"
)

$ErrorActionPreference = "Stop"
$resolvedOutput = [System.IO.Path]::GetFullPath($OutputFile)
$outputDirectory = Split-Path -Parent $resolvedOutput
New-Item -ItemType Directory -Force -Path $outputDirectory | Out-Null
if (Test-Path -LiteralPath $resolvedOutput) {
    throw "Refusing to overwrite existing backup: $resolvedOutput"
}

$containerBackup = "/tmp/happiguest-backup.dump"
$dumpCommand = 'rm -f ' + $containerBackup + ' && PGPASSWORD="$POSTGRES_PASSWORD" pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" --format=custom --no-owner --no-acl > ' + $containerBackup
docker compose -p $ProjectName -f $ComposeFile exec -T postgres sh -c $dumpCommand
if ($LASTEXITCODE -ne 0) { throw "pg_dump failed with exit code $LASTEXITCODE" }
docker compose -p $ProjectName -f $ComposeFile cp "postgres:$containerBackup" $resolvedOutput
if ($LASTEXITCODE -ne 0) { throw "docker compose cp failed with exit code $LASTEXITCODE" }
docker compose -p $ProjectName -f $ComposeFile exec -T postgres rm -f $containerBackup | Out-Null
Write-Output "Backup written to $resolvedOutput"
