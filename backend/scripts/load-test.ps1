param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$Requests = 100
)

$ErrorActionPreference = "Stop"
if ($Requests -lt 1 -or $Requests -gt 1000) { throw "Requests must be between 1 and 1000" }
$watch = [System.Diagnostics.Stopwatch]::StartNew()
$results = foreach ($index in 1..$Requests) {
    try {
        $response = Invoke-WebRequest -UseBasicParsing "$BaseUrl/health"
        [pscustomobject]@{ Status = [int]$response.StatusCode; Error = $null }
    } catch {
        [pscustomobject]@{ Status = 0; Error = $_.Exception.Message }
    }
}
$watch.Stop()
$failed = @($results | Where-Object Status -ne 200)
Write-Output "requests=$Requests success=$($Requests - $failed.Count) failed=$($failed.Count) elapsedMs=$($watch.ElapsedMilliseconds)"
if ($failed.Count -ne 0) { throw "Load check had failed requests" }
