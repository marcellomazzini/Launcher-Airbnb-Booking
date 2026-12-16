# Welcome Signage TV

Launcher para TV Android com tela de boas-vindas e painel de gestão pelo celular.

## Passo a passo: do zip ao APK
1. Baixe o `welcome-signage-tv.zip` e descompacte (no Mac ou pelo app Arquivos).
2. No GitHub, abra o repositório e envie os arquivos da pasta descompactada: **Add file > Upload files**. A pasta `.github` fica escondida no Mac (Cmd+Shift+. mostra arquivos ocultos).
   Se a pasta `.github` não subir, crie o arquivo na mão: **Add file > Create new file**, nome `.github/workflows/build.yml`, e cole o conteúdo do `build.yml` que está no zip.
3. Em `.github/workflows/` deixe só o `build.yml`. Apague qualquer outro fluxo (como `android.yml`).
4. Abra a aba **Actions > Build APK > Run workflow**. Leva uns 5 minutos.
5. Abra a execução concluída, role até **Artifacts** e baixe **welcome-signage-apk**. Dentro do zip está o `app-debug.apk`.
6. Envie o APK para a TV por pendrive ou LocalSend e instale.
7. Ao abrir o app na TV, siga a tela com o QR code para abrir o painel no celular.

## Atualizar o app depois
Substitua os arquivos no GitHub pelos novos (Upload files, mesmo nome sobrescreve), rode **Build APK** de novo, baixe o APK novo e instale por cima do anterior (as configurações e fotos são mantidas).

## Novidades desta versão
- Faixa de avisos (até 10) passando da direita para a esquerda; ordem ajustável no painel.
- Saudação (Bom dia / Boa tarde / Boa noite) junto do clima; nome do hóspede acima de "Seja Bem-Vindo(a)".
- Ordem ajustável de QR codes, apps e contatos (setas no painel).
- Contato sem ícone enviado aparece sem ícone.
- Papel de parede desfocado (controle no painel).
- PIN do anfitrião (4 números): protege só o botão de ajustes do launcher e o painel. Wi-Fi, Bluetooth e Configurações do Android ficam livres.
  Se esquecer o PIN: Configurações do Android > Apps > este app > Limpar dados.
