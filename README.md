# 🎮 SDAMK Studios — Suíte Desktop Integrada (v2.0.0)

> *"Skills Do Always Make Kings"* — Ecossistema desktop desenvolvido em **Java 21 + JavaFX 21 + MySQL 8**, integrando autenticação segura, gestão de contatos e um jogo RPG 2D completo em um único banco de dados relacional.

---

## 🧩 Arquitetura dos Módulos

| Módulo | Tecnologias | Principais Funcionalidades |
| :--- | :--- | :--- |
| **`01-SistemaLogin`** | Java 21, JavaFX 21, MySQL 8, Jakarta Mail, OAuth 2.0 | Login com hash **SHA-256**, cadastro, **Entrar com Google (PKCE)**, recuperação de senha via **Gmail SMTP**, **5 temas CSS**, sons MP3, foto de perfil (`MEDIUMBLOB`) e Hub Principal. |
| **`02-AgendaContatos`** | Java 21, JavaFX 21, AtlantaFX, Ikonli, JDBC | Interface gráfica sincronizada em tempo real (temas, sons e perfil), CRUD completo com idade, máscara de telefone, isolamento por `usuario_id` e exclusão em lote. |
| **`03-PokeIf`** | Java 21, Java AWT/Swing, Graphics2D, JDBC | Jogo RPG 2D ambientado no IFCE com sistema de batalhas, evolução, equipe Pokémon, NPCs/chefes e persistência contínua de progresso no MySQL. |

---

## 🛠️ Destaques Técnicos

- **Banco de Dados Único & Híbrido (`sdamk_db`):** arquitetura relacional compartilhada entre os 3 sistemas com conexão em nuvem (SSL) e fallback automático para MySQL local, incluindo migração dinâmica de schema via `INFORMATION_SCHEMA`.
- **Segurança & Autenticação:** senhas criptografadas em SHA-256, fluxo OAuth 2.0 Desktop com servidor HTTP local temporário para callback do Google e códigos de recuperação temporizados por e-mail.
- **Sincronização Bidirecional:** preferências de tema, volume de áudio e avatar sincronizadas entre banco de dados e `java.util.prefs.Preferences`.
- **Empacotamento Nativo Windows:** instalador `.exe` gerado com `jpackage` + WiX Toolset v3.14 contendo runtime **Java 21 embutido** e launchers nativos dedicados para cada módulo.

---

## 📦 Download e Execução

Os binários prontos para execução (**`SDAMK Studios-2.0.0-publico.exe`** e **`SDAMK-Studios-V2.jar`**) estão disponíveis na aba **[Releases](https://github.com/kalleocoelho05-png/SDAMK-Studios-Suite/releases)**.

### Executar via código-fonte (Maven / Java 21)
1. Configure um servidor **MySQL 8** local (`localhost:3306`, usuário `root`, senha `toor`) ou copie `01-SistemaLogin/db.properties.example` para `db.properties`.
2. *(Opcional)* Para ativar Google OAuth e recuperação por e-mail, copie `01-SistemaLogin/app-secrets.properties.example` para `app-secrets.properties`.
3. Compile e execute o módulo principal:
   ```bash
   cd 01-SistemaLogin
   mvn clean package
   java -jar target/SDAMK-Studios-V2.jar
   ```

---

## 👨‍💻 Autor

Desenvolvido por **Kalleo Coelho** como parte do projeto **SDAMK Studios**.
