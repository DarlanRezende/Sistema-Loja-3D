#ifndef AppVersion
  #define AppVersion "{#AppVersion}"
#endif

[Setup]
; Mesmo UUID que você já usava no jpackage para reconhecer atualizações
AppId={{f47ac10b-58cc-4372-a567-0e02b2c3d479}
AppName=Sistema Loja 3D
AppVersion={#AppVersion}
AppPublisher=Darlan Rezende
DefaultDirName={autopf}\Sistema Loja 3D
DefaultGroupName=Sistema Loja 3D
AllowNoIcons=yes

; Saída e ícone exclusivo do instalador
OutputDir=.
OutputBaseFilename=Sistema Loja 3D-{#AppVersion}
SetupIconFile=src\recursos\Sistema Loja 3D-setup-icon.ico
UninstallDisplayIcon={app}\Sistema Loja 3D.exe

; Visual moderno + adaptação automática ao Tema Escuro/Claro do Windows
DisableWelcomePage=no
WizardStyle=modern dynamic windows11

; Imagens para o Tema Claro
WizardImageFile=src\recursos\banner-lateral.png
WizardSmallImageFile=src\recursos\icone-topo.png

; Imagens para o Tema Escuro
WizardImageFileDynamicDark=src\recursos\banner-lateral.png
WizardSmallImageFileDynamicDark=src\recursos\icone-topo.png

Compression=lzma2
SolidCompression=yes

[Languages]
; Tradução nativa oficial em Português do Brasil
Name: "brazilianportuguese"; MessagesFile: "compiler:Languages\BrazilianPortuguese.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"

[Files]
; Pega toda a pasta gerada pelo jpackage --type app-image
Source: "build-img\Sistema Loja 3D\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\Sistema Loja 3D"; Filename: "{app}\Sistema Loja 3D.exe"
Name: "{autodesktop}\Sistema Loja 3D"; Filename: "{app}\Sistema Loja 3D.exe"; Tasks: desktopicon

[Run]
; Na instalação normal (com janelas), mostra a opção de abrir ao concluir
Filename: "{app}\Sistema Loja 3D.exe"; Description: "{cm:LaunchProgram,Sistema Loja 3D}"; Flags: nowait postinstall skipifsilent

; Na atualização silenciosa (/SILENT ou /VERYSILENT), abre o sistema automaticamente
Filename: "{app}\Sistema Loja 3D.exe"; Flags: nowait skipifnotsilent
