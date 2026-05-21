$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectRoot

New-Item -ItemType Directory -Force -Path out | Out-Null
Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName } | Set-Content out/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d out "@out/sources.txt"
java -cp out org.centrale.objet.woe.ui.SwingMain
