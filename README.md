# Tela de Boas-Vindas para Android TV (Airbnb/Booking/Decolar)

Launcher para Android TV com tela de Boas-Vindas para hóspedes de aluguel por temporada (Airbnb/Booking/Decolar) e Painel de Gerenciamento pelo celular (o celular precisa estar na mesma rede Wi-Fi da TV).

Gratuito, sem conta e sem nuvem: tudo fica na TV. A instalação do APK pode ser feita por pendrive ou pelos apps **Downloader** e **LocalSend**.

**Baixar o APK:** direto pelo link [tela-de-boas-vindas.apk](https://github.com/marcellomazzini/Launcher-Airbnb-Booking/releases/download/Atualizado/tela-de-boas-vindas.apk) ou pela página [Releases](https://github.com/marcellomazzini/Launcher-Airbnb-Booking/releases/). Na TV, o jeito mais fácil é o Downloader (AFTVnews): digite o código **3658728** e o download começa (passo a passo mais abaixo).

## Como usar no seu aluguel
1. Baixe o arquivo `tela-de-boas-vindas.apk` na página Releases (ou gere o seu, veja abaixo).
2. Coloque o APK na TV pelo Downloader (código 3658728), por pendrive ou pelo LocalSend, e instale (permita instalar de fontes desconhecidas).
3. Abra o app na TV. A primeira tela mostra um QR code e um endereço (ex.: http://192.168.0.10:8080).
4. No celular, conectado ao mesmo Wi-Fi da TV, aponte a câmera para o QR code. O painel abre no navegador.
5. No painel, preencha: nome e logo da hospedagem, cidade (clima), horários de check-in e check-out, papel de parede, QR codes (Wi-Fi, manual do hóspede...), notícias, apps e contatos. Tudo é salvo sozinho.
6. Crie um PIN (card "Segurança") para que só você altere as configurações.
7. Opcional: configure o Telegram para recuperar o PIN (passo a passo mais abaixo).

Seus dados (logo, nome, PIN, wallpaper) ficam só na sua TV. O APK não leva nada de ninguém.

## Passo a passo: criar os QR codes da tela
Cada QR code da TV é uma imagem PNG. No painel, em **QR codes**, digite o título e toque em **Imagem** para enviar o PNG. Para criar o PNG, use um gerador gratuito de QR code, como o [qrcode-monkey.com](https://www.qrcode-monkey.com/pt/): escolha o tipo, cole o conteúdo, clique em **Criar QR Code** e baixe em PNG.

**QR code do Wi-Fi (o hóspede aponta a câmera e conecta sozinho)**
1. No gerador, escolha o tipo **Texto** (ou **Wi-Fi**, se o gerador tiver essa opção).
2. Se escolher Texto, digite exatamente neste formato, trocando NOME e SENHA: `WIFI:T:WPA;S:NOME;P:SENHA;;`
   Exemplo: `WIFI:T:WPA;S:Casa;P:12345678;;`
3. Se o nome ou a senha tiver `;` `,` `:` `"` ou `\`, coloque uma barra `\` antes desse caractere.
4. Gere, baixe o PNG e envie no painel com o título "Wi-Fi". Teste com o seu celular, apontando a câmera para a tela da TV.
5. Se você mudar a senha do Wi-Fi, gere o QR code de novo.

**QR code de PDF no Google Drive (Regras da Casa, Guia Local)**
1. Abra o [Google Drive](https://drive.google.com), toque em **Novo** e envie o PDF.
2. Clique no PDF com o botão direito (ou nos três pontinhos) e escolha **Compartilhar**.
3. Em **Acesso geral**, troque "Restrito" por **Qualquer pessoa com o link** e deixe como **Leitor**. Isso é necessário para o hóspede abrir sem ter conta.
4. Clique em **Copiar link**.
5. No gerador de QR code, escolha o tipo **URL**, cole o link, gere e baixe o PNG.
6. No painel, envie o PNG com o título "Regras da Casa" (ou "Guia Local").
7. Para trocar o PDF depois sem mudar o QR code: no Drive, clique no PDF com o botão direito, **Gerenciar versões**, **Fazer upload de nova versão**. O link continua o mesmo.

**QR code de avaliação no Google**
1. Você precisa de um **Perfil da Empresa no Google** (Google Business Profile) da sua hospedagem. Se não tiver, crie em [google.com/business](https://www.google.com/business/).
2. No **computador** (a opção não aparece no celular), abra o seu perfil e vá em **Ler avaliações** e **Receber mais avaliações**.
3. Aparece o link e o QR code de avaliação. Copie o link, ou clique com o botão direito no QR code e escolha **Salvar imagem como**.
4. Se copiou o link, gere o PNG no gerador de QR code (tipo **URL**).
5. No painel, envie o PNG com o título "Avaliação".
Dica: peça a avaliação a todos os hóspedes. Não ofereça brinde ou desconto em troca, porque o Google não permite.

## Passo a passo: baixar o APK na TV com o Downloader (AFTVnews)
O Downloader é um app gratuito que baixa e instala arquivos direto na TV, sem pendrive e sem computador. Serve para Fire TV, Google TV e Android TV. O código **3658728** baixa o APK deste projeto (link direto: `https://github.com/marcellomazzini/Launcher-Airbnb-Booking/releases/download/Atualizado/tela-de-boas-vindas.apk`).

**1. Instalar o Downloader**
- Fire TV / Firestick: procure por **Downloader** na loja de apps (Amazon Appstore) ou diga "Alexa, procure o app Downloader".
- Google TV / Android TV: procure por **Downloader** na Google Play da TV.
- Confira que o autor é **AFTVnews**.

**2. Permitir que o Downloader instale apps**
- Fire TV: **Configurações > Minha Fire TV > Opções do desenvolvedor > Instalar apps desconhecidos** e deixe o **Downloader** ligado. Em modelos mais antigos, a opção se chama **Apps de fontes desconhecidas** e fica em **Configurações > Dispositivo > Opções do desenvolvedor**.
- Google TV / Android TV: na primeira instalação, o Android mostra um aviso pedindo permissão para o Downloader. Toque em **Configurações**, ligue a permissão e volte.
- Se "Opções do desenvolvedor" não aparecer, ative-as primeiro: em **Configurações > Minha Fire TV > Sobre** (ou **Configurações > Sistema > Sobre**, no Android TV), selecione o nome do aparelho ou o "Build" 7 vezes. Os nomes dos menus variam por modelo.

**3. Baixar o APK**
1. Abra o Downloader e, na tela **Início**, selecione a caixa de endereço (**Digite um URL ou termo de pesquisa**).
2. Digite o código **3658728** e selecione **Ir**. O download do `tela-de-boas-vindas.apk` começa.
3. Ao terminar, o Downloader abre a tela de instalação. Selecione **Instalar** e depois **Abrir**.
4. O Downloader pergunta se você quer apagar o arquivo baixado. Pode apagar.

**Se o código não funcionar:** digite na caixa o link direto `https://github.com/marcellomazzini/Launcher-Airbnb-Booking/releases/download/Atualizado/tela-de-boas-vindas.apk`. Os códigos do Downloader dependem do serviço de códigos do app e podem mudar. Se o APK não estiver disponível, use o pendrive ou o LocalSend.

## Passo a passo: enviar o APK para a TV com o LocalSend
O LocalSend é gratuito, de código aberto e envia arquivos pelo Wi-Fi, sem cabo e sem internet. Celular, computador e TV precisam estar na **mesma rede Wi-Fi**.

**1. Baixar o LocalSend**
- No celular ou computador: acesse [localsend.org](https://localsend.org), toque em **Download** e escolha o seu sistema (Android, iPhone/iPad, Windows, Mac ou Linux). No Android, também está na Google Play e no F-Droid.
- Na TV: o LocalSend também precisa estar instalado. Na primeira vez, baixe o APK do LocalSend (site localsend.org ou F-Droid, versão para Android) no computador, grave no pendrive, ligue na TV e instale com um gerenciador de arquivos. Nas vezes seguintes, tudo vai pelo Wi-Fi. Não testei o LocalSend numa Android TV, então confira se abre e aparece para os outros aparelhos.

**2. Preparar o APK**
- O GitHub entrega um arquivo `.zip`. Abra o zip e pegue o `tela-de-boas-vindas.apk` de dentro. No computador, clique duas vezes. No iPhone, toque no zip no app Arquivos. No Android, use o app Arquivos para extrair.

**3. Enviar**
1. Abra o LocalSend na TV e deixe na aba **Receber**. O nome da TV aparece na tela.
2. No celular ou computador, abra o LocalSend, toque em **Arquivo** e escolha o `tela-de-boas-vindas.apk`.
3. Na lista de aparelhos próximos, toque no nome da TV. Se a TV não aparecer, confira se todos estão no mesmo Wi-Fi e toque em atualizar.
4. Na TV, aceite o recebimento com o controle remoto.

**4. Instalar na TV**
1. Abra um gerenciador de arquivos na TV e procure a pasta de downloads do LocalSend.
2. Selecione o `tela-de-boas-vindas.apk` e toque em **Instalar**.
3. Se o Android pedir, permita **Instalar apps de fontes desconhecidas** para o gerenciador de arquivos e volte.
4. Abra o app. Ao abrir, a tela mostra o QR code para conectar o celular ao painel.
Se a TV não tiver gerenciador de arquivos, instale um gratuito pela loja da TV, ou use o pendrive.

## Gerar o seu próprio APK (no GitHub, sem instalar nada)
1. Crie uma conta no GitHub e um repositório novo. Envie os arquivos deste projeto: **Add file > Upload files**. A pasta `.github` fica escondida no Mac (Cmd+Shift+. mostra arquivos ocultos). Se ela não subir, crie na mão: **Add file > Create new file**, nome `.github/workflows/build.yml`, e cole o conteúdo do `build.yml`.
2. Em `.github/workflows/` deixe só o `build.yml`.
3. Aba **Actions > Build APK > Run workflow**. Leva uns 5 minutos.
4. Abra a execução concluída, role até **Artifacts** e baixe **tela-de-boas-vindas**. Dentro do zip está o `tela-de-boas-vindas.apk`.
5. A versão do app vem do número da execução do Build (versão 1.N). O aviso de nova versão compara com o release `Atualizado` do repositório definido na constante `REPO` no início do script de `app/src/main/assets/tv.html` e de `panel.html`. Se você publicar a sua própria cópia, troque `REPO` pelo seu usuário/repositório.
6. Quando o Build termina no ramo principal (main), o APK também é publicado na página **Releases** do seu repositório, na versão chamada `Atualizado`, com o nome `tela-de-boas-vindas.apk`. É esse arquivo que o Downloader baixa. Se o Releases ficar vazio, vá em **Settings > Actions > General > Workflow permissions**, escolha **Read and write permissions** e rode o Build de novo.

## Nome e ícone do app (opcional)
O app vem com o nome "Tela de Boas-Vindas" e um ícone padrão. O Android só lê nome e ícone na instalação, por isso eles não mudam pelo painel. Para ter o seu logo como ícone, antes do Build coloque na pasta `branding` do GitHub:
- `nome.txt` com o nome (uma linha);
- `logo.png` (PNG, de preferência com fundo transparente).
Se esses arquivos não existirem, vale o nome e o ícone padrão. (O logo cadastrado no painel aparece na tela da TV de qualquer forma.)

## Atualizar o app depois
Gere o APK novo (Build) e instale por cima do anterior. As configurações e fotos são mantidas. Se o Android recusar por erro de assinatura (cada Build usa uma chave de teste diferente), desinstale o app antes e instale de novo.

## Novidades da versão 1.0
- Dock de apps com largura fixa (estilo Apple TV), apps alinhados à esquerda, foco com zoom e sombra suave.
- Faixa de notícias abaixo dos apps, com a mesma largura do dock.
- Ícones padrão dos apps sempre em cinza. Ícones enviados por você (banner) mantêm as cores.
- Biblioteca de ícones no painel (apps, contatos e Wi-Fi): escolha da biblioteca, envie o seu ou volte ao padrão.
- Papel de parede padrão (em vez do fundo preto) enquanto você não enviar o seu.
- Rodapé com até 3 contatos e o campo fixo de Usuário e Senha do Wi-Fi.
- Aviso de nova versão: a tela de ajustes da TV e o painel avisam quando há uma versão mais nova no GitHub (Releases).
- Wi-Fi em cartão próprio no painel.
- Homem ou Mulher (Bem-Vindo ou Bem-Vinda) e tradução da tela via Google Tradutor, para quando houver hóspede estrangeiro.
- Clima com sol amarelo e chuva em azul claro; apps, avisos e rodapé mais abaixo, para aparecer mais o fundo.
- Telegram sempre ativo (sem interruptor); mensagem fixa: "Lembrete da senha da Tela de Boas Vindas da TV é: ..." com o PIN novo.
- Botão Bluetooth removido; botão Fechar navegável e acionável pelo controle (setas e OK).
- Acentos corrigidos nos campos do painel (ex.: Hóspede, São Paulo). Se algum título já tinha sido salvo errado, digite de novo.
- Caminhos extras para Fire TV (Amazon). Não testado em Fire TV; o Fire OS costuma bloquear launcher de terceiros.
- Número da versão na tela de configuração e no rodapé do painel.
- PIN do anfitrião (4 números): protege só o botão de ajustes do launcher e o painel. Wi-Fi e Configurações do Android ficam livres.
  Se esquecer o PIN: Configurações do Android > Apps > este app > Limpar dados.

## Recuperar o PIN pelo Telegram (passo a passo)
O app não guarda o PIN de forma legível. Se você esquecer, a TV gera um PIN novo e envia para o seu Telegram.

**Criar o bot (uma vez, uns 2 minutos)**
1. No Telegram, procure por @BotFather e abra a conversa.
2. Mande /newbot. Escolha um nome (ex.: Minha TV) e um usuário que termine em "bot" (ex.: minha_tv_bot).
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
