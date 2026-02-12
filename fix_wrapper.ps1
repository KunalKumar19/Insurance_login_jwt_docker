# fix_wrapper.ps1
# This script downloads the missing maven-wrapper.jar for the auth-service

$dir = "backend/auth-service/.mvn/wrapper"
if (!(Test-Path $dir)) {
    New-Item -ItemType Directory -Force -Path $dir
}

$url = "https://repo.maven.apache.org/maven2/io/takari/maven-wrapper/0.5.6/maven-wrapper-0.5.6.jar"
$output = "$dir/maven-wrapper.jar"

Write-Host "Downloading Maven Wrapper JAR..." -ForegroundColor Cyan
Invoke-WebRequest -Uri $url -OutFile $output

$props = "$dir/maven-wrapper.properties"
$propsContent = "distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.5/apache-maven-3.9.5-bin.zip`nwrapperUrl=https://repo.maven.apache.org/maven2/io/takari/maven-wrapper/0.5.6/maven-wrapper-0.5.6.jar"
Set-Content -Path $props -Value $propsContent

if (Test-Path $output) {
    Write-Host "Success! maven-wrapper.jar has been downloaded." -ForegroundColor Green
    Write-Host "You can now run: .\mvnw spring-boot:run" -ForegroundColor Yellow
}
else {
    Write-Host "Download failed. Please check your internet connection or install Maven manually." -ForegroundColor Red
}
