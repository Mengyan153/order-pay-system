$ErrorActionPreference = "Stop"
$umlDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$jar = Join-Path $umlDir "tools\plantuml.jar"
$pngDir = Join-Path $umlDir "png"
$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if (-not $javaCmd) { throw "未找到 java，请先安装 JDK" }
$java = $javaCmd.Source
if (-not (Test-Path $jar)) { throw "未找到 $jar" }

New-Item -ItemType Directory -Force -Path $pngDir | Out-Null
Set-Location $umlDir

Write-Host "正在渲染中文命名的 PlantUML 图..."
$env:JAVA_TOOL_OPTIONS = ""
& $java -jar $jar -charset UTF-8 -tpng -o $pngDir "*.puml"
if ($LASTEXITCODE -ne 0) { throw "PlantUML 渲染失败，exit=$LASTEXITCODE" }
Write-Host "完成。输出目录: $pngDir"
Get-ChildItem $pngDir -Filter "*.png" | Sort-Object Name | Format-Table Name, Length -AutoSize
