$ErrorActionPreference = "Stop"

$dbUrl = "jdbc:postgresql://aws-1-ap-northeast-2.pooler.supabase.com:5432/postgres?sslmode=require"
$dbUsername = "postgres.sjiesqdpgttqnafugqtj"

Write-Host "Mutbyeol Supabase DB environment setup"
Write-Host "URL      : $dbUrl"
Write-Host "Username : $dbUsername"
Write-Host ""

$securePassword = Read-Host "Supabase DB password" -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
try {
	$dbPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
} finally {
	[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
}

if ([string]::IsNullOrWhiteSpace($dbPassword)) {
	throw "DB password is empty."
}

[Environment]::SetEnvironmentVariable("MUTBYEOL_DB_URL", $dbUrl, "User")
[Environment]::SetEnvironmentVariable("MUTBYEOL_DB_USERNAME", $dbUsername, "User")
[Environment]::SetEnvironmentVariable("MUTBYEOL_DB_PASSWORD", $dbPassword, "User")

$env:MUTBYEOL_DB_URL = $dbUrl
$env:MUTBYEOL_DB_USERNAME = $dbUsername
$env:MUTBYEOL_DB_PASSWORD = $dbPassword

Write-Host ""
Write-Host "Done. Restart STS/Tomcat before testing Mutbyeol."
