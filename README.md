# Azure Pay

Aplicativo Android demonstrativo, sem integração bancária e sem execução de pagamentos reais.

## Recursos
- Painel em tela cheia quando aberto pelo usuário.
- Lembrete visual a cada 2 minutos enquanto o app está aberto.
- Notificação local quando está em segundo plano (o Android pode atrasar alarmes por economia de bateria).
- Reinício do agendamento após reinicialização do aparelho.
- Pode ser removido normalmente via ADB.

## Compilar localmente
Requer JDK 17 e Gradle 8.9:
```bash
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

## Compilar no GitHub
1. Envie todos os arquivos deste projeto para a branch `main`.
2. Abra **Actions** e execute **Build Azure Pay APK** (ou faça um push).
3. Baixe `azure-pay-debug-apk` em **Artifacts**.

## Instalar e remover
```bash
adb install app-debug.apk
adb uninstall com.azurepay.admin
```

## Limitação do Android
O Android moderno restringe a abertura automática de telas por aplicativos em segundo plano. Por isso, em segundo plano o Azure Pay envia uma notificação; tocar nela abre o painel. Enquanto o painel estiver aberto, o lembrete aparece na tela a cada 2 minutos. A frequência de alarmes em segundo plano pode ser adiada pelo sistema.
