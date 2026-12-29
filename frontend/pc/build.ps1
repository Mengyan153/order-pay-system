$ErrorActionPreference = 'Stop'
$root = (Resolve-Path "$PSScriptRoot/../..").Path
$work = Join-Path $root "output/pc-build"
$dist = Join-Path $root "release/pc"
New-Item -Type Directory -Force -Path $work,$dist | Out-Null
$stage = Join-Path $work ([guid]::NewGuid().ToString("N"))
New-Item -Type Directory -Path "$stage/backend","$stage/frontend" | Out-Null
Push-Location "$root/frontend"
try {
  if (!(Test-Path "node_modules/.bin/vite.cmd")) { throw "Run npm ci in frontend first" }
  & "./node_modules/.bin/vite.cmd" build --mode standalone --config pc/vite.config.js --outDir "$stage/frontend/dist-standalone"
  if ($LASTEXITCODE) { throw "Vite build failed" }
  Copy-Item -LiteralPath "$root/backend/src","$root/backend/pom.xml" -Destination "$stage/backend" -Recurse
  Set-Location "$stage/backend"
  & mvn -B -ntp -Pstandalone package
  if ($LASTEXITCODE) { throw "Backend build failed" }
  Copy-Item -LiteralPath "target-standalone/order-pay-system-1.0.0.jar" -Destination "$dist/PaySafe-PC.jar"
  Copy-Item -LiteralPath "$PSScriptRoot/start-pc.cmd","$PSScriptRoot/README.md" -Destination $dist
  Write-Host "Built $dist/PaySafe-PC.jar"
} finally {
  Pop-Location
  if ((Split-Path -Parent $stage) -eq $work -and (Split-Path -Leaf $stage) -match '^[a-f0-9]{32}$') {
    Remove-Item -LiteralPath $stage -Recurse -Force
  }
}
