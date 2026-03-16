# Guia de Configuração — ChatApp
## Passo a Passo Completo (a partir do Firebase)

---

## Passo 2 — Criar e configurar o projeto no Firebase

### 2.1 Criar o projeto Firebase

1. Acesse [console.firebase.google.com](https://console.firebase.google.com) e faça login com uma conta Google
2. Clique em **"Adicionar projeto"**
3. Dê um nome ao projeto (ex: `ChatApp-UFU`) e clique em **Continuar**
4. Desative o Google Analytics (opcional para este projeto) e clique em **Criar projeto**
5. Aguarde a criação e clique em **Continuar**

---

### 2.2 Registrar o app Android no Firebase

1. Na tela inicial do projeto Firebase, clique no ícone do **Android** (`</>` com logo Android)
2. No campo **"Nome do pacote Android"**, digite exatamente:
   ```
   com.chatapp
   ```
3. No campo **"Apelido do app"**, coloque `ChatApp` (opcional)
4. Deixe o campo **"Certificado SHA-1"** em branco por enquanto (vamos preencher na seção do Google Sign-In)
5. Clique em **"Registrar app"**

---

### 2.3 Baixar e posicionar o google-services.json

1. Clique em **"Fazer download do google-services.json"**
2. Salve o arquivo em algum lugar acessível
3. No seu computador, navegue até a pasta onde extraiu o ZIP do projeto:
   ```
   ChatApp/
   └── app/          ← coloque o arquivo AQUI
       └── google-services.json   ✅
   ```
4. **Apague** o arquivo `google-services.json.template` que já está lá (ele era apenas um modelo)
5. De volta no console Firebase, clique em **Próxima → Próxima → Continuar no console** (pode ignorar as instruções de SDK — já estão no `build.gradle.kts`)

---

## Passo 3 — Ativar os serviços do Firebase

### 3.1 Firebase Authentication

1. No menu lateral esquerdo do console Firebase, clique em **Authentication**
2. Clique em **"Vamos começar"** (ou "Get started")
3. Na aba **"Método de login"**, ative os seguintes provedores:

**E-mail/senha:**
- Clique em **"E-mail/senha"**
- Ative o primeiro toggle (**"E-mail/senha"**)
- Clique em **Salvar**

**Google:**
- Clique em **"Google"**
- Ative o toggle no topo
- Em **"E-mail de suporte do projeto"**, selecione seu e-mail
- Clique em **Salvar**

---

### 3.2 Cloud Firestore

1. No menu lateral, clique em **Firestore Database**
2. Clique em **"Criar banco de dados"**
3. Selecione **"Iniciar no modo de teste"** (para desenvolvimento — libera leitura/escrita por 30 dias)
4. Escolha o servidor mais próximo — **`southamerica-east1 (São Paulo)`** — e clique em **Ativar**
5. Após criar, vá na aba **"Regras"** e substitua o conteúdo por:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Qualquer usuário autenticado pode ler perfis
    match /users/{uid} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == uid;
    }

    // Participantes da conversa têm acesso total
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

6. Clique em **"Publicar"**

---

### 3.3 Firebase Storage

1. No menu lateral, clique em **Storage**
2. Clique em **"Vamos começar"**
3. Selecione **"Iniciar no modo de teste"** e clique em **Próximo**
4. Escolha o mesmo servidor (`southamerica-east1`) e clique em **Concluído**
5. Vá na aba **"Regras"** e substitua por:

```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {

    // Qualquer usuário autenticado pode ler e escrever
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

6. Clique em **"Publicar"**

---

### 3.4 Firebase Cloud Messaging (Notificações Push)

O FCM já vem habilitado automaticamente ao criar o projeto. Não é necessário nenhuma ação adicional no console para que o app receba notificações.

---

## Passo 4 — Configurar o Google Sign-In

Para o login com Google funcionar, é preciso obter o **Web Client ID** e adicionar a **impressão digital SHA-1** do app.

### 4.1 Obter o SHA-1 do seu computador

**No Android Studio** (mais fácil):
1. Abra o projeto no Android Studio
2. No menu **Gradle** (lado direito), navegue até:
   ```
   ChatApp → app → Tasks → android → signingReport
   ```
3. Clique duas vezes em **signingReport**
4. No painel inferior (Run), copie o valor de **SHA1** (debug keystore):
   ```
   SHA1: AA:BB:CC:DD:...
   ```

**Via terminal** (alternativa):
```bash
# Windows
keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android

# macOS / Linux
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

### 4.2 Adicionar o SHA-1 no Firebase

1. No console Firebase → **Configurações do projeto** (ícone de engrenagem ⚙️ no menu lateral)
2. Na aba **"Seus apps"**, localize o app Android
3. Clique em **"Adicionar impressão digital"**
4. Cole o SHA-1 copiado e clique em **Salvar**
5. **Baixe novamente o `google-services.json`** (ele agora contém o SHA-1) e substitua o arquivo em `app/`

### 4.3 Obter o Web Client ID

1. Ainda nas **Configurações do projeto**, vá na aba **"Seus apps"**
2. Clique em **"Gerenciar chaves de API"** (abre o Google Cloud Console)
3. No Google Cloud Console, vá em **APIs e serviços → Credenciais**
4. Procure o item chamado **"Web client (auto created by Google Service)"**
5. Copie o **ID do cliente** (termina em `.apps.googleusercontent.com`)

### 4.4 Colar o Web Client ID no código

1. Abra o arquivo `app/src/main/java/com/chatapp/presentation/auth/LoginScreen.kt`
2. Encontre a linha:
   ```kotlin
   .requestIdToken("YOUR_WEB_CLIENT_ID")
   ```
3. Substitua `YOUR_WEB_CLIENT_ID` pelo ID copiado:
   ```kotlin
   .requestIdToken("123456789-abcdefgh.apps.googleusercontent.com")
   ```

---

## Passo 5 — Abrir o projeto no Android Studio

1. Abra o **Android Studio**
2. Na tela inicial, clique em **"Open"** (ou **File → Open**)
3. Navegue até a pasta `ChatApp/` (a raiz do projeto, onde fica o `settings.gradle.kts`)
4. Clique em **OK**
5. Aguarde o Android Studio indexar o projeto. Uma mensagem vai aparecer no rodapé:
   ```
   Gradle sync started...
   ```
6. Se aparecer a mensagem **"Gradle JDK not configured"**:
   - Vá em **File → Project Structure → SDK Location**
   - Em **Gradle JDK**, selecione **"JAVA_HOME"** ou a JDK 17 instalada
   - Clique em **OK**

---

## Passo 6 — Sincronizar o Gradle e resolver dependências

1. Aguarde o sync automático. Se não iniciar sozinho, clique no ícone de elefante 🐘 na toolbar:
   ```
   File → Sync Project with Gradle Files
   ```
2. O Android Studio vai baixar todas as dependências automaticamente (Firebase, Compose, Hilt, etc.). Pode levar alguns minutos na primeira vez — dependendo da conexão.
3. Se aparecer erro **"google-services.json file is missing"**, confirme que o arquivo está em `ChatApp/app/google-services.json` (não em subpastas)
4. Se aparecer erro de **SDK não encontrado**:
   - Vá em **File → Project Structure → SDK Location**
   - Em **Android SDK location**, aponte para a pasta do SDK instalado
   - Clique em **Apply → OK** e sincronize novamente

---

## Passo 7 — Criar e configurar o emulador (ou usar dispositivo físico)

### Opção A — Emulador (AVD)

1. No Android Studio, clique em **Tools → Device Manager**
2. Clique em **"Create Device"** (ou **"+"**)
3. Escolha um modelo de celular — recomendado: **Pixel 7** ou **Pixel 6**
4. Clique em **Next**
5. Na lista de imagens do sistema, escolha uma com **API 33** ou superior (ex: `Tiramisu - API 33`)
   - Se não estiver baixada, clique no ícone de download ⬇ ao lado
   - Aguarde o download (pode demorar)
6. Clique em **Next → Finish**

> ⚠️ **Importante:** o emulador **não tem GPS real** nem câmera física. Para testar essas funcionalidades, use um dispositivo físico (Passo 7B).

### Opção B — Dispositivo físico (recomendado para testar sensores)

1. No seu celular Android, vá em **Configurações → Sobre o telefone**
2. Toque **7 vezes** em **"Número da versão"** até aparecer "Você é um desenvolvedor!"
3. Volte em **Configurações → Sistema → Opções do desenvolvedor**
4. Ative **"Depuração USB"**
5. Conecte o celular ao computador via cabo USB
6. No celular, toque em **"Permitir"** na caixa de diálogo de depuração USB
7. No Android Studio, o dispositivo vai aparecer na lista de dispositivos disponíveis

---

## Passo 8 — Executar o aplicativo

1. Na toolbar do Android Studio, selecione o dispositivo desejado (emulador ou físico) no menu dropdown
2. Clique no botão **Run ▶** (ou pressione `Shift + F10`)
3. O Android Studio vai compilar e instalar o app no dispositivo
4. Ao abrir, a tela de **Login** vai aparecer

---

## Passo 9 — Criar contas de teste

Para testar o chat entre dois usuários:

**Usuário 1 (no dispositivo principal):**
1. Toque em **"Cadastrar-se"**
2. Preencha nome, e-mail e senha
3. Toque em **"Cadastrar"**

**Usuário 2 (no emulador ou segundo dispositivo):**
1. Repita o processo com um e-mail diferente

**Para testar o chat:**
1. No dispositivo do Usuário 1, toque no botão ✏️ (FAB)
2. Na tela de Contatos, o Usuário 2 deve aparecer na lista
3. Toque no Usuário 2 para iniciar a conversa
4. Digite uma mensagem e envie

---

## Passo 10 — Verificar os dados no Firebase Console

Após enviar algumas mensagens, você pode ver os dados em tempo real:

1. No console Firebase, vá em **Firestore Database**
2. Clique na coleção **`users`** — você verá os usuários cadastrados
3. Clique em **`conversations`** — verá as conversas criadas
4. Dentro de uma conversa, clique na sub-coleção **`messages`** — verá as mensagens (criptografadas em Base64)

Para ver os arquivos de mídia enviados:
1. Vá em **Storage**
2. As pastas `images/`, `audio/`, `videos/` conterão os arquivos enviados

---

## Problemas Comuns e Soluções

| Problema | Causa provável | Solução |
|---|---|---|
| `google-services.json file is missing` | Arquivo no lugar errado | Certifique que está em `ChatApp/app/`, não na raiz |
| Build falha com "AGP incompatível" | Versão antiga do Android Studio | Atualize para Hedgehog ou superior |
| Login com Google não funciona | SHA-1 não adicionado | Refaça o Passo 4.2 e baixe o `google-services.json` novamente |
| `PERMISSION_DENIED` no Firestore | Regras não publicadas | Republique as regras (Passo 3.2) |
| Câmera não abre | Permissão negada | Vá em Configurações do celular → Apps → ChatApp → Permissões → Câmera → Permitir |
| GPS retorna `null` | Localização desativada | Ative o GPS do celular; no emulador, defina uma localização em Extended Controls |
| App instala mas crasha ao abrir | `google-services.json` inválido | Confirme que o arquivo é do projeto correto e tem o `package_name: com.chatapp` |
| Gradle sync trava | Problema de rede/VPN | Desative VPN, aguarde o download de dependências completar |

---

*Guia de configuração — ChatApp · UFU · 2026*
