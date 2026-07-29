param(
    [string]$HostName = "129.154.59.202",
    [string]$UserName = "ubuntu",
    [string]$KeyPath = "",
    [int]$Port = 22
)

$ErrorActionPreference = "Stop"

function Resolve-KeyPath {
    param([string]$Path)

    if ([string]::IsNullOrWhiteSpace($Path)) {
        $candidates = @(
            "$env:USERPROFILE\.ssh\mutbyeol.key",
            "$env:USERPROFILE\.ssh\mutbyeol.pem",
            "$env:USERPROFILE\.ssh\ssh-key-2026-05-13.key",
            "C:\ssh-key-2026-05-13.key",
            "C:\mutbyeol.pem",
            "C:\mutbyeol.key",
            "$env:USERPROFILE\.ssh\oracle.pem",
            "$env:USERPROFILE\.ssh\id_rsa",
            "$env:USERPROFILE\.ssh\id_ed25519"
        )

        foreach ($candidate in $candidates) {
            if (Test-Path -LiteralPath $candidate) {
                return $candidate
            }
        }

        Write-Host "SSH 키 파일을 찾지 못했습니다." -ForegroundColor Yellow
        Write-Host "예: .\connect-mutbyeol-server.ps1 -KeyPath C:\Users\jwani\Downloads\ssh-key.pem"
        exit 1
    }

    $resolved = Resolve-Path -LiteralPath $Path -ErrorAction Stop
    return $resolved.Path
}

$sshKey = Resolve-KeyPath -Path $KeyPath

Write-Host "Connecting to $UserName@$HostName ..." -ForegroundColor Cyan
ssh -i $sshKey -p $Port "$UserName@$HostName"
