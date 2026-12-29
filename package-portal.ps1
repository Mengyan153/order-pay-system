$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $jar = 'release/PaySafe-Portal.jar'
    if (!(Test-Path -LiteralPath $jar)) { throw 'Run build-demo.cmd first' }
    $demo = 'release/PaySafe-Portal-demo.zip'
    $source = 'release/PaySafe-Portal-source.zip'
    $common = @('README.md','docs','start-demo.cmd')
    & tar.exe -a -cf $demo @common $jar
    if ($LASTEXITCODE) { throw 'Demo packaging failed' }
    & tar.exe -a -cf $source @common build-demo.cmd package-portal.ps1 docker-compose.yml sql .gitignore backend/pom.xml backend/src frontend/package.json frontend/package-lock.json frontend/.env.standalone frontend/index.html frontend/vite.config.js frontend/README.md frontend/public frontend/src frontend/test
    if ($LASTEXITCODE) { throw 'Source packaging failed' }
    foreach ($archive in @($source,$demo)) {
        & tar.exe -tf $archive | Out-Null
        if ($LASTEXITCODE) { throw "Invalid archive $archive" }
        Get-Item -LiteralPath $archive | Select-Object Name,Length
    }
} finally {
    Pop-Location
}
