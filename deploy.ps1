# deploy.ps1 - build and redeploy InternMatch to Tomcat 9
$env:JAVA_HOME     = "C:\Program Files\Java\jdk-26"
$env:CATALINA_HOME = "C:\apache-tomcat-9.0.117"
$env:CATALINA_BASE = "C:\apache-tomcat-9.0.117"
$webapps = "$env:CATALINA_HOME\webapps"

Write-Host "1/4 Building..." -ForegroundColor Cyan
mvn clean package -q
if ($LASTEXITCODE -ne 0) { Write-Host "BUILD FAILED - fix errors above" -ForegroundColor Red; exit 1 }

Write-Host "2/4 Stopping Tomcat..." -ForegroundColor Cyan
& "$env:CATALINA_HOME\bin\shutdown.bat" 2>$null | Out-Null
Start-Sleep -Seconds 4

Write-Host "3/4 Copying new version..." -ForegroundColor Cyan
Remove-Item "$webapps\internmatch" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "$webapps\internmatch.war" -Force -ErrorAction SilentlyContinue
Copy-Item "target\internmatch.war" $webapps

Write-Host "4/4 Starting Tomcat..." -ForegroundColor Cyan
& "$env:CATALINA_HOME\bin\startup.bat"
Write-Host "Done. Open http://localhost:8080/internmatch/ in about 10 seconds" -ForegroundColor Green