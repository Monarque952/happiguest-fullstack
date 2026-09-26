param([string]$BaseUrl = "http://localhost:8080")

$ErrorActionPreference = "Stop"
foreach ($path in @("/health", "/ready", "/openapi.yaml")) {
    $response = Invoke-WebRequest -UseBasicParsing "$BaseUrl$path"
    if ($response.StatusCode -ne 200) { throw "$path returned $($response.StatusCode)" }
    Write-Output "$path $($response.StatusCode)"
}
