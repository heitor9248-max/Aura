# AURA - Assistente Virtual para Android

Assistente de voz em portugues do Brasil, no estilo Alexa, para Android 8.0
ate Android 15. Feita em Kotlin com Jetpack Compose.

Escuta continua com **openWakeWord**: open source, sem chave, sem conta,
sem assinatura e sem limite de treinos.

## 1. O que ela faz

- **Escuta continua pela palavra-chave** (deteccao 100% no aparelho)
- Conversa por voz (reconhecimento de voz + resposta falada em pt-BR)
- Conversa com inteligencia artificial (Gemini, Groq ou OpenAI) - opcional
- Abre apps: WhatsApp, Instagram, Facebook, YouTube, Spotify, Telegram, TikTok
- Liga e desliga a lanterna
- Aumenta / diminui volume, modo silencioso
- Cria alarmes por voz
- Cria lembretes com notificacao na hora marcada
- Faz calculos matematicos falados
- Liga para contatos (por voz, pelo nome)
- Prepara mensagem no WhatsApp
- Traça rota no Google Maps
- Pesquisa no Google e no YouTube
- Informa o nivel da bateria
- Abre camera, galeria, configuracoes, WiFi e Bluetooth

## 2. Unica chave necessaria (e e opcional)

Abra `app/src/main/java/com/aura/assistente/core/Config.kt`:

    const val PROVEDOR = "gemini"
    const val CHAVE_API = "COLE_SUA_CHAVE_AQUI"

| Chave | Para que serve | Onde conseguir | Preco |
|---|---|---|---|
| `CHAVE_API` | Conversar com IA | aistudio.google.com/app/apikey (Gemini) | gratis |

**A escuta continua nao precisa de chave nenhuma.** A openWakeWord roda
inteira no aparelho.

Sem a `CHAVE_API`, a Aura funciona no **modo basico**: comandos de celular,
calculos, alarmes, lembretes, lanterna e escuta continua.

## 3. Como ligar a escuta continua

### Passo 1 - Testar com um modelo pronto

Os modelos ja vem embutidos na biblioteca. No `Config.kt`:

    const val USAR_MODELO_PERSONALIZADO = false
    const val MODELO_EMBUTIDO = "HEY_JARVIS"

Compile, abra o app, toque em **"Ligar escuta continua"** na tela e diga
**"Hey Jarvis"**. Se a esfera reagir, esta funcionando.

Modelos disponiveis: `HEY_JARVIS`, `ALEXA`, `HEY_MYCROFT`.

### Passo 2 - Treinar a palavra "Aura"

1. Abra o notebook oficial (Google Colab), gratis:
   https://colab.research.google.com/drive/1q1oe2zOyZp7UsB3jJiQ1IFn8z5YfjwEb
2. No campo da palavra, digite **aura**
3. Rode as celulas. O treino leva menos de 1 hora.
4. Baixe o arquivo `.onnx` gerado.
5. Renomeie para `aura.onnx` e coloque em `app/src/main/assets/`
6. No `Config.kt`, mude:

    const val USAR_MODELO_PERSONALIZADO = true

7. Compile de novo. Agora ela responde a palavra **"Aura"**.

As instrucoes tambem estao em `app/src/main/assets/COLOQUE_O_MODELO_ONNX_AQUI.txt`.

## 4. Como funciona a deteccao (e por que da certo)

A openWakeWord usa tres modelos em sequencia, todos no aparelho:

1. `melspectrogram.onnx` - audio de 16 kHz vira espectrograma mel
2. `embedding_model.onnx` - espectrograma vira vetor de 96 numeros
3. `aura.onnx` - o classificador devolve uma confianca de 0 a 1 a cada
   80 ms de audio

E a mesma ideia da Alexa: uma rede neural leve analisa padroes acusticos num
buffer de memoria que e continuamente sobrescrito. Nenhum audio sai do
celular e nada e gravado em disco.

## 5. Regras do Android que voce precisa conhecer

- **Quando liga:** a escuta so pode ser iniciada com **o app aberto na tela**.
  O Android 14 e superior proibe criar um servico de microfone em segundo
  plano. Nao e limitacao do projeto - a Amazon tem a mesma regra no app dela.
- **Depois de ligada:** roda com a tela bloqueada e o app em segundo plano,
  controlada pela notificacao permanente.
- **Depois de reiniciar o celular:** abra o app e toque no botao de novo.
- **Fabricantes:** Xiaomi, Samsung, Motorola e Huawei podem encerrar o
  servico para economizar bateria. Libere o app em
  Configuracoes > Bateria > Sem restricoes.

## 6. Ajustes finos no Config.kt

| Campo | Para que serve |
|---|---|
| `LIMITE_DETECCAO` | 0.5 equilibrado. Menor = mais sensivel, dispara mais facil |
| `INTERVALO_DETECCAO` | Tempo minimo entre duas deteccoes (evita disparo duplo) |
| `SEGUNDOS_CONVERSA` | Quanto ela continua ouvindo sem repetir a palavra |
| `MODELO_EMBUTIDO` | Qual modelo pronto usar enquanto o "Aura" nao esta treinado |
| `PERSONALIDADE` | Como ela conversa |

## 7. Comandos que voce pode falar

- "Aura" (acorda) + "abra o WhatsApp"
- "Aura, acenda a lanterna"
- "Aura, aumente o volume"
- "Aura, me acorde amanha as 6 horas"
- "Aura, me lembre de pagar a conta as 17"
- "Aura, quanto e 12 vezes 8"
- "Aura, ligue para Joao"
- "Aura, mande mensagem para Maria dizendo que ja estou chegando"
- "Aura, navegue para Avenida Paulista"
- "Aura, pesquise preco de notebook"
- "Aura, quanta bateria tenho"
- "Aura, conte uma piada"  (usa a inteligencia artificial)

## 8. Limitacoes reais

- **Nao existe APK universal.** `minSdk 26` cobre Android 8.0 ou superior.
- **Nao obedece a 100% dos comandos.** Executa os comandos mapeados e
  encaminha o resto para a IA.
- **Nao controla dentro de outros apps.** Abre o WhatsApp, mas nao envia a
  mensagem sozinha: o Android proibe.
- **A escuta continua gasta bateria.** E o preco de manter o microfone
  analisando audio o tempo todo.
- **O modelo "Aura" precisa ser treinado fora do app.** A openWakeWord nao
  tem console online: o treino roda no notebook do Colab, direto no navegador.

## 9. Estrutura do projeto

    AURA/
    |- build.gradle.kts / settings.gradle.kts   (JitPack para a openWakeWord)
    |- app/
       |- build.gradle.kts
       |- src/main/
          |- AndroidManifest.xml               (permissoes + servico de microfone)
          |- assets/                           <- COLOQUE aura.onnx AQUI
          |- java/com/aura/assistente/
          |  |- MainActivity.kt
          |  |- core/
          |  |  |- Config.kt                   <- SUA CHAVE DE IA AQUI
          |  |  |- CerebroIA.kt
          |  |  |- ComandosCelular.kt
          |  |  |- Calculadora.kt
          |  |  |- Lembretes.kt
          |  |- escuta/
          |  |  |- DetectorPalavra.kt          (openWakeWord)
          |  |  |- ServicoEscuta.kt            (servico em primeiro plano)
          |  |- ui/                            (tela, esfera, viewmodel)
          |  |- voz/Voz.kt
          |- res/                              (icone, cores, tema)

## 10. Como gerar o APK

1. Instale o **Android Studio** (Ladybug ou mais novo).
2. **Open** > selecione a pasta `AURA`.
3. Espere o Gradle sincronizar. Na primeira vez ele baixa a openWakeWord do
   JitPack e o ONNX Runtime; precisa de internet e pode demorar alguns minutos.
4. Testar no celular: conecte por USB com Depuracao USB ligada, clique em Run.
5. Gerar o APK: **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)**.
   Saida em `app/build/outputs/apk/debug/app-debug.apk`.
6. Para assinar: **Build** > **Generate Signed Bundle / APK** > **APK** >
   criar seu keystore (guarde o arquivo e a senha) > **release** > **Finish**.

## 11. Instalar no celular

1. Copie o `.apk` para o celular.
2. Ative **Instalar apps desconhecidos** para o app de origem.
3. Toque no APK e confirme.
4. Abra a AURA, aceite as permissoes e toque em **Ligar escuta continua**.
5. Diga a palavra-chave e depois o comando.

## 12. Licencas

- Codigo da biblioteca openWakeWord Android: Apache 2.0
- Modelos pre-treinados da openWakeWord: CC BY-NC-SA 4.0 (uso nao comercial)
- Modelo de embedding de voz: Google, Apache 2.0

Para uso pessoal no seu proprio celular, esta tudo dentro das regras. Para
publicar na Play Store ou vender, e preciso treinar um modelo proprio ou obter
modelos com licenca mais permissiva.

Bom uso!
