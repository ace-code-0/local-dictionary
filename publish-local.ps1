[CmdletBinding()]
param(
    [string]$CertificatePath = (Join-Path $PSScriptRoot "chain.crt"),
    [string]$PrivateKeyPath = (Join-Path $PSScriptRoot "private_encrypted.pem")
)

$ErrorActionPreference = "Stop"

foreach ($path in @($CertificatePath, $PrivateKeyPath)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
        throw "Required signing file not found: $path"
    }
}

$token = Read-Host "JetBrains Marketplace token" -AsSecureString
$keyPassword = Read-Host "Private key password" -AsSecureString
$tokenPointer = [IntPtr]::Zero
$passwordPointer = [IntPtr]::Zero

$previousEnvironment = @{
    PUBLISH_TOKEN = $env:PUBLISH_TOKEN
    CERTIFICATE_CHAIN = $env:CERTIFICATE_CHAIN
    PRIVATE_KEY = $env:PRIVATE_KEY
    PRIVATE_KEY_PASSWORD = $env:PRIVATE_KEY_PASSWORD
}

try {
    $tokenPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($token)
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($keyPassword)

    $env:PUBLISH_TOKEN = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($tokenPointer)
    $env:CERTIFICATE_CHAIN = Get-Content -LiteralPath $CertificatePath -Raw
    $env:PRIVATE_KEY = Get-Content -LiteralPath $PrivateKeyPath -Raw
    $env:PRIVATE_KEY_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)

    & (Join-Path $PSScriptRoot "gradlew.bat") publishPlugin
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle publishPlugin failed with exit code $LASTEXITCODE"
    }
}
finally {
    if ($tokenPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($tokenPointer)
    }
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }

    foreach ($name in $previousEnvironment.Keys) {
        Set-Item -Path "Env:$name" -Value $previousEnvironment[$name]
    }
}
