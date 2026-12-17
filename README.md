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

## Novidades desta versão (1.0)
- Dock de apps com largura fixa (estilo Apple TV), apps alinhados à esquerda, foco com zoom e sombra suave.
- Faixa de notícias abaixo dos apps, com a mesma largura do dock.
- Ícones dos apps: Coloridos ou Cinza (escolha no painel).
- Telegram sempre ativo (sem interruptor); mensagem fixa: "Lembrete da senha da Tela de Boas Vindas da TV é: ..." com o PIN novo.
- Botão Bluetooth removido; botão Fechar navegável pelo controle (setas).
- Acentos corrigidos nos campos do painel (ex.: Hóspede, Guarujá). Se algum título já tinha sido salvo errado, digite de novo.
- Caminhos extras para Fire TV (Amazon). Não testado em Fire TV; o Fire OS costuma bloquear launcher de terceiros.
- Número da versão na tela de configuração e no rodapé do painel.
- PIN do anfitrião (4 números): protege só o botão de ajustes do launcher e o painel. Wi-Fi e Configurações do Android ficam livres.
  Se esquecer o PIN: Configurações do Android > Apps > este app > Limpar dados.

## Recuperar o PIN pelo Telegram (passo a passo)
O app não guarda o PIN de forma legível. Se você esquecer, a TV gera um PIN novo e envia para o seu Telegram.

**Criar o bot (uma vez, uns 2 minutos)**
1. No Telegram, procure por @BotFather e abra a conversa.
2. Mande /newbot. Escolha um nome (ex.: Minha TV) e um usuário que termine em "bot" (ex.: minha_tv_guaruja_bot).
3. O BotFather responde com o token, um texto parecido com 123456789:AAE-abc... Copie esse texto.
4. Abra o seu bot (link que o BotFather enviou) e mande qualquer mensagem, como "oi". Sem isso o bot não consegue falar com você.

**Descobrir o seu Chat ID**
5. Procure por @userinfobot, toque em Iniciar. Ele responde com o seu "Id" (um número, ex.: 123456789). Esse é o seu Chat ID.

**Configurar no painel (celular)**
6. Abra o painel, no card "Segurança do anfitrião". Crie o PIN de 4 números.
7. Em "Recuperar PIN pelo Telegram": cole o Token do bot e digite o seu Chat ID.
8. Toque em "Salvar e testar Telegram". Deve chegar uma mensagem de teste no seu Telegram.
9. O recurso fica sempre ativo depois que o token e o Chat ID estão salvos. A mensagem enviada é: "Lembrete da senha da Tela de Boas Vindas da TV é: (PIN)". Depois de entrar, troque o PIN no painel se quiser.

**Quando esquecer o PIN**
10. Na tela de PIN da TV (ou na tela de login do painel), toque em "Esqueci o PIN". O novo PIN chega no Telegram em segundos. A TV precisa de internet. Só dá para pedir um novo a cada 1 minuto.

**Problemas comuns**
- "O Telegram recusou": confira o token (sem espaços) e o Chat ID, e se você mandou "oi" para o bot.
- "Sem internet": a TV precisa estar online.
- O bot não envia para @usuário, só para o número (Chat ID).
- Quem aperta "Esqueci o PIN" na TV faz o PIN mudar. O hóspede não vê o novo PIN, mas você terá que ler no Telegram.

## Nome do APK, nome e ícone do app
- O arquivo gerado no GitHub se chama tela-de-boas-vindas.apk (baixe o artefato "tela-de-boas-vindas").
- Para trocar o nome e o ícone do app no Android, veja branding/LEIA-ME.txt (o Android só lê isso na instalação).
- O painel salva sozinho a cada alteração.
