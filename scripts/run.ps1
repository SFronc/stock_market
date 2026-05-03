param(
    [int]$Port = 8080,
    [string]$Platform = ""
)

$env:APP_PORT = "$Port"

if ($Platform -ne "") {
    $env:DOCKER_DEFAULT_PLATFORM = $Platform
}

docker compose up --build -d