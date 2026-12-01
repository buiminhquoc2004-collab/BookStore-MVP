$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Can cai JDK 25 va cau hinh JAVA_HOME/PATH.' }
java -version
& .\mvnw.cmd spring-boot:run
if ($LASTEXITCODE -ne 0) { throw 'Khoi dong that bai. Xem log o tren.' }
