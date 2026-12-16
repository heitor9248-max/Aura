# Compilando o APK da AURA pelo GitHub, sem instalar nada

Voce nao precisa de Android Studio. O GitHub compila o APK na nuvem e
voce baixa o arquivo pronto pelo proprio celular.

Tempo estimado: 15 minutos, quase tudo esperando.

---

## Antes de comecar

Voce precisa de:

- Uma conta gratuita no GitHub (github.com)
- O arquivo `AURA_projeto_android.zip` que voce ja baixou
- Um celular ou computador com navegador

**Importante:** nao faca isso pelo aplicativo do GitHub. Use o navegador
(Chrome, por exemplo), porque o upload de varios arquivos e muito mais
facil na versao web.

---

## PASSO 1 - Criar o repositorio

1. Entre em **github.com** e faca login.
2. Clique no botao **+** no canto superior direito e escolha
   **New repository**.
3. Preencha:
   - **Repository name:** `aura` (sem acento, minusculo)
   - **Description:** pode deixar em branco
   - Marque **Public** (a opcao gratuita que compila sem pagar nada;
     Private tambem funciona, mas cuidado: os minutos de compilacao
     privada tem limite mensal gratuito)
   - **NAO** marque nenhuma caixa de "Add a README file"
4. Clique em **Create repository**.

---

## PASSO 2 - Descompactar o projeto

No celular ou computador, descompacte o `AURA_projeto_android.zip`.

Dentro dele existe uma pasta chamada **AURA**. E o conteudo dessa pasta
que voce vai subir.

**Atencao a um detalhe que confunde muita gente:** os arquivos escondidos
como `.github` podem nao aparecer ou nao ser incluidos dependendo do app
que descompacta. Se a pasta `.github` nao vier, crie ela manualmente
no passo 4.

---

## PASSO 3 - Subir os arquivos

Na pagina do repositorio que voce acabou de criar:

1. Clique no link **uploading an existing file** (ou no botao
   **Add file** > **Upload files**).
2. Arraste ou selecione **todos os arquivos e pastas de dentro da pasta
   AURA** - nao a pasta AURA inteira, e sim o conteudo dela.

   Voce deve subir, na raiz do repositorio:
   - `build.gradle.kts`
   - `settings.gradle.kts`
   - `gradle.properties`
   - a pasta `app`
   - a pasta `gradle`
   - o `README.md`

3. Role ate o fim da pagina e clique em **Commit changes**.

---

## PASSO 4 - Criar o arquivo de compilacao

Este e o arquivo que faz o GitHub compilar sozinho.

1. Na pagina do repositorio, clique em **Add file** > **Create new file**.
2. No campo do nome do arquivo, digite exatamente:

       .github/workflows/compilar-apk.yml

   Ao digitar as barras, o GitHub cria as pastas automaticamente.

3. No campo grande de conteudo, cole TODO o conteudo do arquivo
   `compilar-apk.yml` que veio junto com este guia.
4. Clique em **Commit changes**.

---

## PASSO 5 - Rodar a compilacao

1. Na pagina do repositorio, clique na aba **Actions**.
2. Se aparecer um aviso pedindo para habilitar os workflows, clique no
   botao verde para habilitar.
3. No menu da esquerda, clique em **Compilar APK da AURA**.
4. Clique no botao **Run workflow** (lado direito), depois no botao verde
   **Run workflow** que aparece na caixinha.
5. Atualize a pagina. Vai aparecer uma linha amarela (bolinha girando)
   com o nome da compilacao. Espere de 5 a 10 minutos.

**Enquanto roda:** nao feche a pagina por educacao, mas se fechar nao
tem problema - a compilacao continua na nuvem.

---

## PASSO 6 - Baixar o APK

1. Quando a bolinha amarela virar **sinal de visto verde**, clique na
   linha da compilacao.
2. Role ate o fim da pagina, na secao **Artifacts**.
3. Clique em **AURA-apk** para baixar.
4. Vai baixar um arquivo `.zip`. Descompacte e dentro esta o
   `app-debug.apk`.

---

## PASSO 7 - Instalar no celular

1. Abra o APK no celular.
2. O Android vai avisar que nao pode instalar apps desconhecidos.
   Toque em **Configuracoes** e ative a permissao para o app que esta
   abrindo o arquivo (Arquivos, Chrome, etc.).
3. Volte e confirme a instalacao. Pode aparecer um aviso do Play Protect
   pedindo confirmacao - e normal para apps fora da loja.
4. Abra a **AURA**, aceite as permissoes e toque em
   **Ligar escuta continua**.

---

## Se der erro na compilacao

Nao entre em panico e nao fique tentando de novo do mesmo jeito. O que
fazer:

1. Clique na compilacao que falhou (bolinha vermelha).
2. Clique no passo que tem um **X** vermelho.
3. Role e copie as ultimas 20 linhas de texto, principalmente as que
   comecam com `error`, `Caused by` ou `FAILURE`.
4. Me mande esse texto. E com ele que eu descubro o que ajustar.

Erros comuns e o que significam:

| Mensagem | Causa provavel |
|---|---|
| `Could not resolve com.github.msnilsen:openwakeword-android` | O JitPack nao achou a biblioteca. Me avise. |
| `SDK location not found` | Arquivo `local.properties` faltando. Me avise. |
| `Unsupported class file major version` | Versao do Java. O workflow ja usa 17, entao so acontece se o arquivo foi alterado. |
| `Permission denied: ./gradlew` | O passo de permissao foi removido. Restaure o arquivo `.yml`. |

---

## Depois que funcionar

- **Trocar para a palavra "Aura":** treine o modelo no Colab
  (instrucoes na pasta `assets` do projeto), coloque o `aura.onnx` em
  `app/src/main/assets/`, mude `USAR_MODELO_PERSONALIZADO = true` no
  `Config.kt`, suba a alteracao e rode a compilacao de novo.
- **Colocar a chave de IA:** e o mesmo processo - edite o `Config.kt`
  direto no site do GitHub, clique no lapis, salve, e a compilacao roda
  sozinha.
- **APK assinado para distribuir:** o APK gerado aqui e de **debug**, bom
  para instalar no seu proprio celular. Para distribuir de forma seria,
  e preciso assinar com um keystore - pede um passo extra que da para
  adicionar depois, se voce quiser.

---

## Aviso honesto

O APK que sai desse caminho e de **teste (debug)**. Ele instala e funciona
no seu celular, mas:

- nao serve para publicar na Play Store
- fica maior do que o APK de release
- tem a opcao de depuracao ligada

Para uso pessoal, e exatamente o que voce precisa.
