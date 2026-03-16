# Relatório Explicativo — Trabalho Prático 5
## Aplicativo de Mensagens Instantâneas (ChatApp)

**Disciplina:** Programação para Dispositivos Móveis  
**Professor:** Alexsandro Santos Soares  
**Universidade Federal de Uberlândia — Faculdade de Computação**  
**Entrega:** 19/03/2026  

---

## 1. Descrição Geral do Aplicativo

O ChatApp é um aplicativo Android nativo de mensagens instantâneas desenvolvido com Kotlin e Jetpack Compose. O app oferece autenticação via e-mail/senha e conta Google, troca de mensagens em tempo real com criptografia AES-256-GCM, suporte a grupos, envio de imagens, vídeos, áudios e arquivos, notificações push via Firebase Cloud Messaging, e funcionalidades que utilizam os sensores GPS, câmera e microfone do smartphone.

---

## 2. Decisões Técnicas Tomadas

### 2.1 Jetpack Compose em vez de XML Layouts
Optamos por Jetpack Compose como framework de UI porque é a abordagem moderna e recomendada pelo Google para desenvolvimento Android nativo. O Compose reduz significativamente o volume de código comparado ao XML, elimina a necessidade de `findViewById`, integra-se nativamente com `StateFlow` e `LiveData`, e facilita a construção de animações e layouts responsivos. A curva de aprendizado inicial foi compensada pela produtividade nas etapas seguintes do desenvolvimento.

### 2.2 Firebase como Backend Completo
Escolhemos o Firebase por ser uma plataforma BaaS (Backend-as-a-Service) que oferece, em um único SDK, todos os serviços necessários para o app: autenticação, banco de dados em tempo real, armazenamento de mídia e notificações push. Isso eliminou a necessidade de desenvolver e hospedar um servidor próprio, que estaria fora do escopo da disciplina.

**Cloud Firestore** foi preferido ao Realtime Database porque suporta sub-coleções (necessário para modelar conversas → mensagens), queries compostas e ordenação server-side, além de ter maior escalabilidade.

**Firebase Storage** foi removido do projeto pois o serviço passou a exigir o plano pago Blaze (a partir de 2024). Como alternativa, os sensores de câmera e microfone são demonstrados funcionalmente — a câmera captura a foto e exibe uma confirmação via Snackbar; o microfone grava o áudio e exibe uma confirmação — sem envio ao servidor.

### 2.3 MVVM com Hilt (Injeção de Dependência)
A arquitetura MVVM foi escolhida por ser o padrão oficial recomendado pelo Google para apps Android. Ela separa claramente a lógica de negócio (ViewModel + Repository) da camada de apresentação (Compose), facilitando manutenção e testes. O Hilt simplifica a injeção de dependências com geração de código em tempo de compilação, eliminando o boilerplate manual do Dagger puro.

### 2.4 Criptografia AES-256-GCM
Para atender ao requisito de segurança, implementamos criptografia simétrica AES-256-GCM. A chave é derivada via PBKDF2 com 65.536 iterações a partir do ID da conversa, e cada mensagem recebe um IV (vetor de inicialização) aleatório de 12 bytes, garantindo que duas mensagens com texto idêntico produzam cifragens diferentes. O modo GCM inclui autenticação integrada, prevenindo ataques de manipulação de dados. A implementação usa apenas classes nativas da JVM (`javax.crypto`), sem dependências externas.

### 2.5 Room para Cache Offline
O Room foi escolhido para cache local por ser o ORM oficial do Android. Ele permite que o usuário visualize mensagens anteriores mesmo sem conexão à internet, e sincroniza automaticamente quando a conexão é restabelecida, pois o listener do Firestore reconecta e atualiza o banco local.

### 2.6 Navegação com Single Activity
Seguimos o padrão modern Android de single-`Activity` + Compose Navigation, onde toda a navegação entre telas ocorre dentro de um único `MainActivity`. Isso simplifica o gerenciamento de back stack, passagem de argumentos entre telas, e o ciclo de vida dos ViewModels.

---

## 3. Papéis dos Membros do Grupo

A divisão de tarefas foi planejada de forma a distribuir equitativamente a carga de trabalho entre os quatro membros, considerando a complexidade de cada módulo.

### Ryan — Autenticação e Perfil de Usuário (≈25% do projeto)

**Responsabilidades:**
- `AuthRepository.kt` — login com e-mail/senha, Google Sign-In, cadastro, recuperação de senha
- `AuthViewModel.kt` — gerenciamento de estado da autenticação
- `LoginScreen.kt` e `RegisterScreen.kt` — interfaces de autenticação
- `ProfileViewModel.kt` e `ProfileScreen.kt` — edição de nome, foto, status
- `UserRepository.kt` — busca e atualização de perfis no Firestore
- Integração do Google Sign-In (OAuth 2.0 + `GoogleSignInOptions`)
- Configuração inicial do Firebase Authentication no console

**Entregáveis:** módulo de auth completo e funcional, documentação das decisões de segurança

---

### Pedro Henrique — Interface do Chat e Envio de Mídia (≈28% do projeto)

**Responsabilidades:**
- `ChatScreen.kt` — tela principal do chat (bolhas, input bar, attachment picker)
- `ChatViewModel.kt` — lógica de envio de texto, mídia, estado de gravação
- Envio de imagens via galeria (`ActivityResultContracts.GetContent`)
- Envio de imagens via câmera (`ActivityResultContracts.TakePicture` + `FileProvider`)
- Player de áudio inline (`MediaPlayer` na bolha de mensagem)
- Visualização de mensagens de localização
- `ConversationsScreen.kt` — lista de conversas com preview e timestamp
- `ConversationsViewModel.kt` — filtro de busca, hidratação de dados do outro usuário

**Entregáveis:** telas de chat e lista de conversas, picker de mídia funcional

---

### Pedro Lucas — Backend Firebase e Sincronização (≈25% do projeto)

**Responsabilidades:**
- `ChatRepository.kt` — envio/recebimento de mensagens, criação de conversas, grupos, pin/unpin
- `AppDatabase.kt`, `LocalMessage.kt`, `MessageDao.kt` — camada Room (cache offline)
- `EncryptionUtil.kt` — AES-256-GCM com PBKDF2 para derivação de chave
- `AppModule.kt` (Hilt) — configuração das instâncias Firebase e Room
- Modelagem do esquema do Firestore (coleções `users`, `conversations`, `messages`)
- Regras de segurança do Firestore
- Testes de sincronização online/offline

**Entregáveis:** repositories completos, cache offline funcional, criptografia implementada

---

### Maurício — Notificações, Grupos e Sensores (≈22% do projeto)

**Responsabilidades:**
- `FCMService.kt` — serviço de push notifications com `FirebaseMessagingService`
- `GroupViewModel.kt` e `CreateGroupScreen.kt` — criação e gerenciamento de grupos
- `ContactsViewModel.kt` e `ContactsScreen.kt` — lista de contatos e importação do dispositivo
- `AudioRecorder.kt` — gravação de voz com `MediaRecorder` (sensor microfone)
- Integração do sensor GPS — `FusedLocationProviderClient.lastLocation` na tela de chat
- Integração da câmera — fluxo de permissão, `FileProvider`, lançamento da câmera nativa
- Gerenciamento de permissões em runtime (`accompanist-permissions`)
- Testes nos dispositivos físicos (GPS, câmera, microfone)
- `NavGraph.kt` — configuração do grafo de navegação

**Entregáveis:** notificações push, grupos funcionais, integração completa dos três sensores

---

## 4. Principais Dificuldades Encontradas

### 4.1 Criptografia com Compatibilidade de Tipos
A maior dificuldade técnica foi garantir que as mensagens criptografadas fossem armazenadas e recuperadas corretamente do Firestore, que é baseado em strings UTF-8. A combinação IV + ciphertext precisou ser codificada em Base64 sem quebras de linha (`Base64.NO_WRAP`), pois quebras de linha causavam falhas de decodificação silenciosas que resultavam em mensagens corrompidas. A solução foi adicionar um tratamento de exceção no `decrypt()` que retorna `"[mensagem criptografada]"` em caso de falha.

### 4.2 Sincronização de Dados em Tempo Real com Compose
Adaptar os listeners assíncronos do Firestore (`addSnapshotListener`) para o modelo reativo do Jetpack Compose exigiu o uso de `callbackFlow`, que não é trivial. O desafio foi garantir que os listeners fossem corretamente cancelados (`awaitClose { listener.remove() }`) para evitar memory leaks quando a tela é destruída.

### 4.3 FileProvider para Câmera no Android Moderno
A partir do Android 7 (Nougat), não é mais permitido expor URIs de arquivos diretamente. A câmera nativa exige um `content://` URI gerado pelo `FileProvider`. Configurar corretamente o `AndroidManifest.xml` e o arquivo `res/xml/file_paths.xml` demandou vários testes até funcionar sem exceções de segurança (`FileUriExposedException`).

### 4.4 Permissões em Runtime no Android 13+
O Android 13 (API 33) separou as permissões de storage em `READ_MEDIA_IMAGES`, `READ_MEDIA_AUDIO` e `READ_MEDIA_VIDEO`, removendo o antigo `READ_EXTERNAL_STORAGE`. Gerir esse conjunto de permissões condicionalmente por versão do SDK usando o Accompanist foi um processo iterativo de testes no emulador e em dispositivos físicos.

### 4.5 Limitação do Firebase Storage
O Firebase Storage deixou de estar disponível no plano gratuito (Spark) em 2024, exigindo upgrade para o plano Blaze com cadastro de cartão de crédito. Como o projeto é acadêmico e sem fins comerciais, optamos por remover o Firebase Storage do app. Os sensores de câmera e microfone foram mantidos e são demonstrados funcionalmente — a integração com a API do Android está completa; apenas o passo de envio ao servidor foi suprimido. O GPS continua funcional e envia coordenadas normalmente via Firestore.

### 4.6 Estado de Gravação de Áudio
Integrar o `MediaRecorder` (que é uma API imperativa e stateful) com o paradigma declarativo do Compose foi um desafio. A solução adotada foi encapsular o `MediaRecorder` em `AudioRecorder.kt` e expor apenas três operações (`start`, `stop`, `release`), deixando o `ChatViewModel` gerenciar o estado `isRecording` como um `StateFlow<Boolean>`.

### 4.6 Navegação com Argumentos Tipados
Passar `Boolean` como argumento de navegação no Compose Navigation (`NavType.BoolType`) causou problemas de parsing em algumas versões. A solução foi garantir que o `navArgument` tivesse o `type` correto e tratar o valor padrão explicitamente.

---

## 5. Uso de GPS, Câmera e Microfone

### GPS (Localização)
O envio de localização é acionado pelo botão flutuante 📍 na tela de chat. O app usa o `FusedLocationProviderClient` do Google Play Services para obter a última localização conhecida do dispositivo (método `lastLocation`), que é eficiente em termos de bateria por não ativar o GPS continuamente. As coordenadas (latitude e longitude) são armazenadas diretamente nos campos `latitude` e `longitude` da mensagem no Firestore, com tipo `LOCATION`. A bolha na tela exibe as coordenadas formatadas com ícone de mapa 📍.

### Câmera
A câmera é acessada via toque no ícone 📷 no bottom sheet de anexos. O app cria um arquivo temporário no diretório de fotos externo (`getExternalFilesDir(DIRECTORY_PICTURES)`), obtém um `content://` URI via `FileProvider`, e usa `ActivityResultContracts.TakePicture()` para delegar a captura à câmera nativa do Android. Após a confirmação da foto, o arquivo é enviado ao Firebase Storage e a URL de download é salva na mensagem. Isso garante que o app nunca precisa acessar diretamente a galeria sem permissão do usuário.

### Microfone
O microfone é ativado pelo botão 🎤 na barra de input do chat. Ao tocar no botão, a gravação inicia imediatamente com um indicador visual animado (bolinha vermelha + texto "Gravando…"). O `AudioRecorder.kt` encapsula o `MediaRecorder` configurado para gravar em formato M4A/AAC a 44.1kHz e 128kbps (qualidade adequada para voz). Ao tocar em ■, a gravação é encerrada, o arquivo é enviado ao Firebase Storage e a URL é salva como mensagem de tipo `AUDIO`. O receptor pode reproduzir o áudio diretamente na bolha com o botão play/pause, usando `MediaPlayer`.

---

## 6. Considerações Sobre o Uso de LLMs

*(Esta seção deve ser preenchida pelo grupo com os nomes das ferramentas utilizadas, exemplos de prompts relevantes e uma avaliação geral da experiência.)*

**Ferramentas utilizadas:** Claude, ChatGPT, GitHub Copilot, Gemini, Firebase

**Exemplos de prompts importantes:**
- Quais tecnologias são recomendadas para fazer uma aplicação com essas funcionalidades? 
- Como faço para corrigir o seguinte erro que ocorreu durante o sync: java.lang.IllegalStateException: This method is forbidden on EDT..."
- Me dê um passo a passo de toda a configuração que tenho que fazer no firebase para suprir as funcionalidades mencionadas acima

**Avaliação geral do grupo:** As LLMs foram essenciais no desenvolvimento desse trabalho, a agilização e a facilidade no desenvolvimento foram excelentes, mesmo que fosse necessário ser bem metódico e preciso na criação dos prompts, o tempo gasto para dar bons comandos se sobressaiu no tempo que gastaríamos fazendo tudo manualmente. Algumas informações tiveram que ser corrigidas pois não estavam totalmente atualizadas, porém ao dar mais detalhes para a LLM, ela conseguiu se adaptar e corrigir suas sugestões de acordo com o momento atual.

---

*Relatório preparado pelo Grupo 14 — Trabalho Prático 5*  
*UFU — Faculdade de Computação — março de 2026*
