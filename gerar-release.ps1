# 1. Lê a versão diretamente de src/versao.properties
$linha = Get-Content "src\versao.properties" | Where-Object { $_ -match "^versao=" }
$versao = ($linha -split "=")[1].Trim()
Write-Host "Gerando instalador para a versao $versao..." -ForegroundColor Cyan

# 2. Atualiza a pasta build-img com o jpackage
if (Test-Path "build-img") {
    Remove-Item -Recurse -Force "build-img"
}
jpackage --type app-image --dest build-img --input out/artifacts/SistemaLoja3D_jar --name "Sistema Loja 3D" --app-version $versao --icon src/recursos/icone-app.ico --main-jar SistemaLoja3D.jar --main-class view.TelaPrincipal

# 3. Procura o compilador do Inno Setup (PATH, versão 7 ou 6)
$caminhosIscc = @(
    "C:\Program Files (x86)\Inno Setup 7\ISCC.exe",
    "C:\Program Files\Inno Setup 7\ISCC.exe",
    "$env:LOCALAPPDATA\Programs\Inno Setup 7\ISCC.exe",
    "C:\Program Files (x86)\Inno Setup 6\ISCC.exe",
    "C:\Program Files\Inno Setup 6\ISCC.exe",
    "$env:LOCALAPPDATA\Programs\Inno Setup 6\ISCC.exe"
)

$iscc = $caminhosIscc | Where-Object { Test-Path $_ } | Select-Object -First 1

if (-not $iscc) {
    $cmd = Get-Command "ISCC.exe" -ErrorAction SilentlyContinue
    if ($cmd) {
        $iscc = $cmd.Source
    }
}

if (-not $iscc) {
    Write-Host "Erro: ISCC.exe nao encontrado. Verifique onde o Inno Setup esta instalado." -ForegroundColor Red
    exit 1
}

# 4. Compila o instalador passando a versão
& $iscc "/DAppVersion=$versao" "instalador.iss"

if ($LASTEXITCODE -eq 0) {
    Write-Host "Concluido! Arquivo gerado: Sistema Loja 3D-$versao.exe" -ForegroundColor Green
} else {
    Write-Host "Erro ao compilar o instalador no Inno Setup." -ForegroundColor Red
}
