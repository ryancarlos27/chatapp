# ChatApp — Documentação Técnica Completa

> Trabalho Prático 5 — Programação para Dispositivos Móveis  
> Universidade Federal de Uberlândia · Faculdade de Computação  
> Disciplina ministrada pelo prof. Alexsandro Santos Soares

---

## Índice

1. [Visão Geral](#visão-geral)
2. [Arquitetura](#arquitetura)
3. [Stack Tecnológico](#stack-tecnológico)
4. [Estrutura do Projeto](#estrutura-do-projeto)
5. [Funcionalidades Implementadas](#funcionalidades-implementadas)
6. [Banco de Dados — Modelo Firestore](#banco-de-dados--modelo-firestore)
7. [Segurança — Criptografia AES-256-GCM](#segurança--criptografia-aes-256-gcm)
8. [Sensores: GPS, Câmera e Microfone](#sensores-gps-câmera-e-microfone)
9. [Notificações Push (FCM)](#notificações-push-fcm)
10. [Cache Offline (Room)](#cache-offline-room)
11. [Como Configurar e Executar](#como-configurar-e-executar)
12. [Decisões de Projeto](#decisões-de-projeto)
13. [Requisitos Especiais](#requisitos-especiais)

---

## Visão Geral

O **ChatApp** é um aplicativo Android nativo de mensagens instantâneas desenvolvido em **Kotlin** com **Jetpack Compose**. O app permite troca de mensagens em tempo real entre usuários, suporte a grupos, mensagens de texto com criptografia, localização via GPS, demonstração de câmera e microfone, autenticação segura e notificações push.

> **Nota:** O envio de arquivos de mídia (imagens, áudios, vídeos) foi desabilitado pois requer o Firebase Storage, disponível apenas no plano Blaze (pago). Os sensores de câmera e microfone são demonstrados funcionalmente no app.

### Telas principais

| Tela | Descrição |
|---|---|
| Login / Cadastro | Autenticação por e-mail/senha ou Google |
| Conversas | Lista de todas as conversas e grupos |
| Chat | Troca de mensagens em tempo real |
| Contatos | Lista e busca de usuários cadastrados |
| Perfil | Edição de dados pessoais, status e foto |
| Criar Grupo | Seleção de membros e nome do grupo |

---

## Arquitetura

O projeto segue a **Arquitetura MVVM (Model-View-ViewModel)** com separação em camadas, conforme recomendado pelo Google Android Architecture Guidelines:

```
┌─────────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                          │
│  Screens (Compose) ← ViewModels (StateFlow) ← UI State         │
├─────────────────────────────────────────────────────────────────┤
│                       DATA LAYER                                │
│  Repositories → Firebase Firestore / Storage / Auth             │
│              → Room Database (offline cache)                    │
├─────────────────────────────────────────────────────────────────┤
│                      DOMAIN / UTILS                             │
│  EncryptionUtil · AudioRecorder · FCMService                    │
└─────────────────────────────────────────────────────────────────┘
```

### Padrão de fluxo de dados

```
Compose Screen
    │  observa (collectAsStateWithLifecycle)
    ▼
ViewModel (StateFlow / MutableStateFlow)
    │  chama suspend functions
    ▼
Repository
    │  lê/escreve
    ├──► Firebase Firestore  (fonte da verdade — dados online)
    └──► Room Database       (cache local — modo offline)
```

**Por que MVVM?** Separa a lógica de negócio da UI, facilita testes unitários, e é o padrão oficial da plataforma Android desde 2018.

---

## Stack Tecnológico

### Linguagem e UI
| Tecnologia | Versão | Justificativa |
|---|---|---|
| **Kotlin** | 1.9.22 | Linguagem oficial Android; null-safety, coroutines nativas |
| **Jetpack Compose** | BOM 2024.02 | UI moderna, declarativa, elimina XML boilerplate |
| **Material Design 3** | última estável | Design system oficial Google, suporte a Dynamic Color |

### Backend e Dados
| Tecnologia | Versão | Justificativa |
|---|---|---|
| **Firebase Authentication** | BOM 32.7.2 | Auth pronta com email/senha, Google Sign-In, recovery |
| **Cloud Firestore** | BOM 32.7.2 | NoSQL real-time, listeners nativos para sync imediato |
| ~~**Firebase Storage**~~ | — | **Não utilizado** — requer plano pago (Blaze). Sensores de câmera e microfone são demonstrados sem upload. |
| **Firebase Cloud Messaging** | BOM 32.7.2 | Push notifications com alta confiabilidade |
| **Room** | 2.6.1 | Cache local SQLite para funcionamento offline |

### Injeção de Dependência
| Tecnologia | Versão | Justificativa |
|---|---|---|
| **Hilt** | 2.50 | DI sobre Dagger, integrado ao Android Lifecycle; reduz boilerplate |

### Utilitários
| Tecnologia | Versão | Justificativa |
|---|---|---|
| **Kotlin Coroutines** | 1.7.3 | Assincronicidade sem callbacks (async/await) |
| **StateFlow / callbackFlow** | — | Reatividade tipada, integração nativa com Compose |
| **Coil** | 2.6.0 | Carregamento de imagens com cache automático |
| **Accompanist Permissions** | 0.34.0 | API Compose para runtime permissions |
| **Google Play Services Location** | 21.2.0 | Fused Location Provider para GPS |
| **MediaRecorder** (Android SDK) | — | Gravação de voz sem dependências externas |
| **AES-256-GCM** (javax.crypto) | — | Criptografia de mensagens (nativa na JVM) |

---

## Estrutura do Projeto

```
app/src/main/
├── java/com/chatapp/
│   ├── ChatApplication.kt          # @HiltAndroidApp — ponto de entrada do Hilt
│   ├── MainActivity.kt             # Single Activity host do Compose
│   │
│   ├── data/
│   │   ├── model/
│   │   │   ├── User.kt             # Entidade de usuário
│   │   │   ├── Message.kt          # Entidade de mensagem (com tipo e status)
│   │   │   └── Conversation.kt     # Entidade de conversa / grupo
│   │   ├── local/
│   │   │   ├── AppDatabase.kt      # Room database
│   │   │   ├── LocalMessage.kt     # Entidade Room (cache offline)
│   │   │   └── MessageDao.kt       # DAO com queries
│   │   └── repository/
│   │       ├── AuthRepository.kt   # Login, cadastro, Google, recovery
│   │       ├── ChatRepository.kt   # Mensagens, conversas, grupos, pin
│   │       ├── UserRepository.kt   # Perfis, busca de usuários
│   │
│   ├── di/
│   │   └── AppModule.kt            # Hilt: Firebase, Room, singletons
│   │
│   ├── service/
│   │   └── FCMService.kt           # Firebase Cloud Messaging service
│   │
│   ├── util/
│   │   ├── EncryptionUtil.kt       # AES-256-GCM criptografia simétrica
│   │   └── AudioRecorder.kt        # Wrapper MediaRecorder (voz)
│   │
│   ├── presentation/
│   │   ├── navigation/NavGraph.kt  # NavHost com todas as rotas
│   │   ├── auth/
│   │   │   ├── AuthViewModel.kt
│   │   │   ├── LoginScreen.kt
│   │   │   └── RegisterScreen.kt
│   │   ├── conversations/
│   │   │   ├── ConversationsViewModel.kt
│   │   │   └── ConversationsScreen.kt
│   │   ├── chat/
│   │   │   ├── ChatViewModel.kt
│   │   │   └── ChatScreen.kt       # Tela principal do chat
│   │   ├── contacts/
│   │   │   ├── ContactsViewModel.kt
│   │   │   └── ContactsScreen.kt
│   │   ├── profile/
│   │   │   ├── ProfileViewModel.kt
│   │   │   └── ProfileScreen.kt
│   │   └── groups/
│   │       ├── GroupViewModel.kt
│   │       └── CreateGroupScreen.kt
│   │
│   └── ui/theme/Theme.kt           # Material 3 com Dynamic Color
│
└── res/
    ├── values/strings.xml
    ├── values/themes.xml
    ├── drawable/ic_notification.xml
    └── xml/file_paths.xml          # FileProvider para câmera
```

---

## Funcionalidades Implementadas

### 1. Cadastro e Autenticação
- Login com **e-mail e senha** via Firebase Authentication
- Cadastro com nome, e-mail e senha (validação de confirmação)
- Login com **conta Google** (Google Sign-In + OAuth)
- **Recuperação de senha** por e-mail via `sendPasswordResetEmail`
- Sessão persistida automaticamente pelo Firebase SDK
- Logout seguro com atualização de status para "offline"

### 2. Conversas — Lista e Busca
- Lista em tempo real via Firestore snapshot listener
- Preview da última mensagem com tipo (📷 Foto, 🎵 Áudio, etc.)
- Timestamp formatado (hoje → HH:mm, semana → dia, anterior → dd/MM/yy)
- Indicador de status online (bolinha verde no avatar)
- **Busca por nome** de contato ou grupo via `StateFlow` filtrado

### 3. Mensagens em Tempo Real
- Sincronização via `callbackFlow` envolvendo `addSnapshotListener` do Firestore
- Confirmação de status: **enviada ✓** → **entregue ✓✓** → **lida ✓✓ (azul)**
- Mensagens agrupadas por data (Hoje / Ontem / dd/MM/yyyy)
- Auto-scroll para a mensagem mais recente
- Bolhas de chat diferenciadas (direita = eu, esquerda = outros)

### 4. Notificações Push
- Firebase Cloud Messaging (`FCMService.kt`)
- Token FCM salvo no Firestore a cada refresh
- Notificação com nome do remetente e preview da mensagem
- Tap na notificação abre a conversa correspondente
- Canal de notificação com vibração (Android 8+)

### 5. Gerenciamento de Contatos
- Listagem de usuários cadastrados (busca via Firestore)
- Filtro por nome ou e-mail em tempo real
- Importação de contatos do dispositivo (leitura de `ContentResolver`)
- Toque no contato inicia ou retoma conversa 1-a-1

### 6. Grupos
- Criação com nome, foto e seleção de múltiplos membros
- Lista de participantes com checkbox de seleção
- ID de conversa único (UUID) para grupos

### 7. Sensores de Câmera e Microfone (demonstração)
- **Câmera** aberta via `ActivityResultContracts.TakePicture` + FileProvider — foto capturada com sucesso, exibição de confirmação via Snackbar
- **Microfone** via MediaRecorder — gravação de voz funcional com indicador visual animado; arquivo descartado localmente após gravação
- O envio dos arquivos ao servidor está desabilitado pois requer Firebase Storage (plano pago)
- O GPS continua funcional e envia localização normalmente

### 8. Perfil do Usuário
- Edição de nome, foto e status (online / offline / ocupado)
- Foto de perfil exibida caso já exista URL cadastrada (upload desabilitado)
- Exibição de avatar com inicial do nome quando sem foto

### 9. Interface do Chat
- Bolhas arredondadas com sombra sutil
- Nome do remetente visível em grupos
- Ícones de status (✓ / ✓✓ / ✓✓ azul)
- Suporte a emojis (nativos do teclado Android)
- Agrupamento de mensagens por data com divisor visual
- Bottom sheet de anexos com ícones categorizados

### 10. Sincronização Offline
- Room armazena mensagens localmente como cache write-through
- Ao voltar ao online, o Firestore listener reconecta automaticamente
- Mensagens pendentes de envio ficam enfileiradas pelo SDK do Firestore

### 11. Segurança
- Criptografia AES-256-GCM aplicada a todas as mensagens de texto
- Chave derivada via PBKDF2 (65.536 iterações) a partir do conversation ID
- IV aleatório gerado a cada mensagem (garante cifras diferentes para textos iguais)
- Regras do Firestore devem ser configuradas para autenticação obrigatória
- HTTPS enforced pelo SDK Firebase

### 12. Logout e Sessão
- Logout via `FirebaseAuth.signOut()`
- Status atualizado para "offline" antes de encerrar
- Navegação limpa (popUpTo inclusive) para a tela de login

---

## Banco de Dados — Modelo Firestore

```
Firestore
│
├── users/{uid}
│     uid, name, email, phone, photoUrl, status, lastSeen, fcmToken
│
└── conversations/{convId}
      id, participants[], isGroup, groupName, groupPhotoUrl, createdBy
      lastMessage, lastMessageTime, lastMessageSenderId, lastMessageType
      pinnedMessageId
      │
      └── messages/{msgId}
            id, senderId, senderName, senderPhotoUrl
            content (ciphertext AES-256-GCM ou URL de mídia)
            type (TEXT | IMAGE | AUDIO | VIDEO | FILE | LOCATION)
            timestamp, status (SENT | DELIVERED | READ)
            mediaUrl, latitude, longitude, isPinned
```

### Por que Firestore (e não Realtime Database)?
- Suporte nativo a sub-coleções (conversas → mensagens)
- Queries compostas e ordenação server-side
- Listeners de snapshot com menor overhead que polling
- Melhor integração com o modelo de documentos do app

---

## Segurança — Criptografia AES-256-GCM

Todas as mensagens de **texto** são criptografadas antes de serem salvas no Firestore:

```
plaintext
    │
    ▼
PBKDF2WithHmacSHA256(conversationId, salt, 65536 iter) → SecretKey (256 bits)
    │
    ▼
AES/GCM/NoPadding → IV (12 bytes, aleatório) ‖ ciphertext ‖ auth tag (128 bits)
    │
    ▼
Base64(IV ‖ ciphertext) → armazenado no Firestore
```

- **Autenticidade garantida**: GCM inclui um GHASH autenticado (evita bit-flip attacks)
- **Unicidade**: IV diferente a cada mensagem → mesmo texto tem cifragem diferente
- **Adequação acadêmica**: a chave é simétrica (ambas as partes derivam a mesma chave do convId); para produção, usar Diffie-Hellman ou Signal Protocol

---

## Sensores: GPS, Câmera e Microfone

### GPS — Envio de Localização
**Implementação:** `FusedLocationProviderClient.lastLocation`  
**UI:** botão flutuante (📍) na tela de chat  
**Dados enviados:** latitude e longitude armazenados na mensagem (tipo `LOCATION`)  
**Exibição:** bolha com ícone 📍 e coordenadas formatadas  
**Permissão:** `ACCESS_FINE_LOCATION` solicitada em runtime via Accompanist

### Câmera — Tirar Foto e Enviar
**Implementação:** `ActivityResultContracts.TakePicture()` com `FileProvider`  
**Fluxo:**
1. Cria arquivo temporário em `getExternalFilesDir(DIRECTORY_PICTURES)`
2. Converte para URI via `FileProvider` (segurança Android)
3. Abre a câmera nativa do dispositivo
4. Ao confirmar foto → Snackbar de confirmação (upload desabilitado — sem Firebase Storage)  
**Permissão:** `CAMERA` solicitada em runtime

### Microfone — Mensagem de Voz
**Implementação:** `MediaRecorder` encapsulado em `AudioRecorder.kt`  
**Formato de saída:** `.m4a` (MPEG-4 + AAC, 44.1kHz, 128kbps)  
**Fluxo:**
1. Toque longo no botão 🎤 → inicia gravação com indicador animado (●)
2. Toque no ■ → para gravação → arquivo descartado localmente + Snackbar de confirmação
3. Toque no 🗑️ → cancela e descarta a gravação  
**Observação:** upload desabilitado pois requer Firebase Storage (plano pago)  
**Permissão:** `RECORD_AUDIO` solicitada em runtime

---

## Notificações Push (FCM)

```
Dispositivo A envia mensagem
    │
    ▼
Firestore (salva mensagem)
    │
    ▼
Cloud Function (backend recomendado) ou HTTP API
    │
    ▼
FCM → Dispositivo B (se em background)
    │
    ▼
FCMService.onMessageReceived() → NotificationManager
    │
    ▼
Usuário vê a notificação → toca → abre a conversa
```

> **Nota:** Para produzir notificações quando **outro usuário** envia mensagem, é necessário implementar uma **Cloud Function Firebase** (Node.js/TypeScript) que ouve mudanças no Firestore e envia a mensagem FCM via HTTP v1 API. O código do `FCMService` no app já está preparado para receber e exibir essas notificações.

---

## Cache Offline (Room)

O app usa Room como cache write-through:

1. Mensagens chegam do Firestore via `callbackFlow`
2. São escritas no Room (`MessageDao.insertAll`)
3. Quando offline, a tela lê do Room via `getCachedMessages()`
4. Quando volta ao online, o listener do Firestore reconecta e atualiza o cache

---

## Como Configurar e Executar

### Pré-requisitos
- Android Studio Hedgehog (2023.1.1) ou superior
- JDK 17
- SDK Android API 26+ instalado

### Passo 1 — Criar projeto Firebase
1. Acesse [console.firebase.google.com](https://console.firebase.google.com)
2. Crie um projeto → adicione app Android com package `com.chatapp`
3. Baixe o `google-services.json` e coloque em `app/`
4. Habilite: **Authentication** (email/senha + Google), **Firestore**, **Storage**, **Cloud Messaging**

### Passo 2 — Configurar Google Sign-In
1. No Firebase Console → Authentication → Sign-in method → Google → Ativar
2. Copie o **Web Client ID** e cole em `LoginScreen.kt` onde está `"YOUR_WEB_CLIENT_ID"`

### Passo 3 — Regras do Firestore (recomendado)
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == uid;
    }
    match /conversations/{convId} {
      allow read, write: if request.auth.uid in resource.data.participants;
      match /messages/{msgId} {
        allow read, write: if request.auth.uid in
          get(/databases/$(database)/documents/conversations/$(convId)).data.participants;
      }
    }
  }
}
```

### Passo 4 — Compilar e executar
```bash
# Clone o repositório
git clone https://github.com/SEU_USUARIO/ChatApp.git
cd ChatApp

# Abra no Android Studio e sincronize o Gradle
# ou via linha de comando:
./gradlew assembleDebug
./gradlew installDebug
```

### Passo 5 — Gerar APK de release (para entrega)
```bash
./gradlew assembleRelease
# APK em: app/build/outputs/apk/release/app-release-unsigned.apk
```

---

## Decisões de Projeto

| Decisão | Alternativa considerada | Motivo da escolha |
|---|---|---|
| Jetpack Compose | XML layouts | API moderna, menos código, animações nativas, integração com StateFlow |
| Firebase Firestore | Firebase Realtime DB | Sub-coleções, queries compostas, melhor modelo de dados |
| Hilt | Koin / manual DI | Integração nativa Android, geração de código em compile-time |
| AES-256-GCM | RSA / nenhuma criptografia | Criptografia autenticada, performática, disponível na JVM sem libs externas |
| Room | SharedPreferences | ORM completo, suporte a Flow, queries SQL expressivas |
| StateFlow | LiveData | Integração nativa com Compose collect, tipado como nullable |
| Coroutines | RxJava | Suporte nativo Kotlin, menor overhead, suspend functions integradas ao Firebase |
| MediaRecorder | ExoPlayer Record | Disponível no SDK Android, sem dependências extras |

---

## Requisitos Especiais

### Req. 13 — Mensagens Fixadas (3 pts)
- Toque longo em qualquer mensagem → menu "Fixar mensagem"
- Banner fixo abaixo da toolbar mostra a mensagem fixada
- Botão ✕ no banner para desafixar
- `pinnedMessageId` armazenado no documento da conversa no Firestore
- Apenas uma mensagem fixada por conversa (nova fixação substitui a anterior)

### Req. 14 — Filtro por Palavra-chave (5 pts)
- Ícone 🔍 na toolbar do chat abre barra de busca animada
- `StateFlow` filtrado (`filteredMessages`) atualiza em tempo real conforme o usuário digita
- Termos encontrados **destacados em amarelo** na bolha (usando `buildAnnotatedString`)
- Limpar o campo restaura todas as mensagens
- A busca é local (sem query ao Firestore), operando sobre as mensagens já carregadas

### Req. 15 — Sensores (12 pts)
Ver seção [Sensores: GPS, Câmera e Microfone](#sensores-gps-câmera-e-microfone)

---

*Última atualização: março de 2026*
