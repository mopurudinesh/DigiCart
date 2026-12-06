$ErrorActionPreference = 'Stop'

$securePassword = Read-Host 'Enter the MySQL root password for the approved Phase 2 setup' -AsSecureString
$passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
$plainPassword = $null

try {
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    $env:SPRING_PROFILES_ACTIVE = 'database,database-provisioning'
    $env:SPRING_MAIN_WEB_APPLICATION_TYPE = 'none'
    $env:DB_HOST = 'localhost'
    $env:DB_PORT = '3306'
    $env:DB_NAME = 'digicart_db'
    $env:DB_USERNAME = 'root'
    $env:DB_PASSWORD = $plainPassword
    $env:DB_MIGRATOR_USERNAME = 'root'
    $env:DB_MIGRATOR_PASSWORD = $plainPassword

    Write-Host 'Applying pending Flyway migrations and preparing the approved local database accounts.'
    Write-Host 'The root password is used only by this process and is not saved.'
    Push-Location (Join-Path $PSScriptRoot '..')
    try {
        & mvn -f pom.xml spring-boot:run
    }
    finally {
        Pop-Location
    }
    if ($LASTEXITCODE -ne 0) {
        throw "Database setup process failed with exit code $LASTEXITCODE. Review the output above."
    }
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    $plainPassword = $null
    Remove-Item Env:SPRING_PROFILES_ACTIVE, Env:SPRING_MAIN_WEB_APPLICATION_TYPE, Env:DB_HOST, Env:DB_PORT, Env:DB_NAME, Env:DB_USERNAME, Env:DB_PASSWORD, Env:DB_MIGRATOR_USERNAME, Env:DB_MIGRATOR_PASSWORD -ErrorAction SilentlyContinue
}
