<div align="center">

# ♻️ EcoTech — Gestão de Resíduos Eletrônicos

**Universidade do Estado de Minas Gerais (UEMG) — Unidade Acadêmica de Passos**
Curso de Sistemas de Informação · Programação III · 2º semestre de 2026

![Android](https://img.shields.io/badge/Android-aplicativo-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Android Studio](https://img.shields.io/badge/Android_Studio-IDE-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Kotlin_DSL-02303A?style=for-the-badge&logo=gradle&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-banco_local-003B57?style=for-the-badge&logo=sqlite&logoColor=white)

Aplicativo acadêmico Android para cadastro, avaliação e acompanhamento da destinação de equipamentos eletrônicos, com recursos do dispositivo integrados ao fluxo de gestão.

</div>

---

## 📚 Sumário

- [Visão geral](#-visão-geral)
- [Painel inicial](#-painel-inicial)
- [Equipamentos](#-equipamentos)
- [Ficha detalhada](#-ficha-detalhada)
- [Avaliação e destinação](#-avaliação-e-destinação)
- [Fotografias](#-fotografias-dos-equipamentos)
- [Localização e mapas](#-localização-e-mapas)
- [Áudio e observações](#-áudio-e-observações)
- [Sensores do dispositivo](#-sensores-do-dispositivo)
- [Conexão e dados online](#-conexão-e-dados-online)
- [Privacidade e Armazenamento](#-privacidade-e-armazenamento)
- [Organização do projeto](#-organização-do-projeto)
- [Persistência local](#-persistência-local)
- [Tecnologias e configuração](#-tecnologias-e-configuração)
- [Como executar](#-como-executar)
- [Conceitos aplicados](#-conceitos-aplicados)
- [Capturas de tela](#-capturas-de-tela)

---

## 🌱 Visão geral

O EcoTech é um aplicativo para apoiar o registro e a gestão de resíduos eletrônicos. Ele reúne o cadastro dos equipamentos, o acompanhamento de sua avaliação e o histórico de destinações, além de ferramentas para registrar fotografias, localização e áudio.

O projeto foi desenvolvido em **Java** para Android como trabalho acadêmico individual da disciplina de Programação III. Os dados de gestão são armazenados localmente em SQLite. A tela Internet consulta informações públicas do repositório EcoTech no GitHub e funciona como demonstração de acesso a uma API.

As descrições funcionais desta documentação foram conferidas nos arquivos do projeto. A execução em dispositivo não foi revalidada durante esta atualização do README.

## 📊 Painel inicial

A tela inicial apresenta indicadores consultados no banco local:

- Total de equipamentos cadastrados.
- Quantidade em cada uma das quatro situações de acompanhamento.
- Atividades recentes disponíveis.
- Acesso ao cadastro, à listagem de equipamentos e às destinações.

Os indicadores incluem os equipamentos de demonstração inseridos no banco local, além dos registros cadastrados pelo usuário.

O aplicativo também organiza a navegação em quatro áreas: **Início**, **Equipamentos**, **Destinações** e **Ferramentas**.

## ♻️ Equipamentos

O fluxo de equipamentos permite:

- Cadastrar equipamentos com nome, categoria, descrição, quantidade e estado.
- Consultar a lista e abrir a ficha de um equipamento.
- Editar e excluir registros.
- Associar fotografias, localizações e gravações de áudio a um equipamento quando aplicável.

As categorias e opções de estado de conservação são apresentadas no formulário de cadastro/edição.

## 🗃️ Ficha detalhada

A ficha reúne dados cadastrais do equipamento, situação atual, fotografias associadas, localização registrada, gravações de áudio e histórico de destinação. Os registros associados são consultados no SQLite. A ficha também disponibiliza ações para abrir a localização no aplicativo de mapas e reproduzir os áudios.

Há registros visuais de demonstração preparados para alguns equipamentos. Eles são identificados no banco para que possam ser distinguidos dos cadastros realizados pelo usuário.

## 🧭 Avaliação e destinação

Cada equipamento acompanha uma situação de avaliação independente do tipo de destinação. As situações disponíveis são:

1. Aguardando avaliação.
2. Em avaliação.
3. Aguardando destinação.
4. Destinado.

Um novo equipamento começa em **Aguardando avaliação**. O fluxo permite avançar para **Em avaliação** e depois para **Aguardando destinação**. A tela só permite registrar a destinação quando o equipamento está em **Aguardando destinação**. O registro grava o tipo, as observações e a data; após salvá-lo, a situação passa para **Destinado**. Nesse estado, o fluxo atual não oferece um novo registro de destinação.

Os tipos disponíveis são **Reutilização**, **Reparo**, **Reciclagem** e **Descarte adequado**. A tela consulta e exibe os registros de destinação associados ao equipamento.

## 📷 Fotografias dos equipamentos

A tela Fotografias abre a câmera do Android por `MediaStore.ACTION_IMAGE_CAPTURE` e informa o destino com `MediaStore.EXTRA_OUTPUT`. O resultado é tratado pelo AndroidX Activity Result API; a URI é compartilhada com a câmera por `FileProvider`. A tela exibe a imagem usando `Bitmap`/`BitmapFactory`, salva o arquivo no diretório `Pictures` específico do aplicativo e registra no SQLite seu caminho, data e associação opcional a um equipamento. As fotografias podem ser consultadas e excluídas.

## 📍 Localização e mapas

A tela de localização solicita permissão em tempo de execução e obtém as coordenadas e a precisão disponíveis no dispositivo. A localização pode ser associada a um equipamento e consultada em sua ficha. Uma intent `geo:` abre um aplicativo de mapas compatível para visualizar o ponto e solicitar uma rota; o EcoTech não inclui um SDK próprio de mapas.

## 🎙️ Áudio e observações

A tela Microfone permite iniciar e parar gravações, reproduzi-las, consultar a lista e excluir arquivos. As gravações são armazenadas no espaço privado do aplicativo, e seus caminhos e associações opcionais a equipamentos são registrados no SQLite.

## 🧭 Sensores do dispositivo

A tela Giroscópio verifica se o sensor está disponível e, quando está, apresenta em tempo real os valores X, Y e Z. O registro é suspenso no ciclo de vida apropriado da Activity. O aplicativo não declara uso do acelerômetro nesta funcionalidade.

## 🌐 Conexão e dados online

A tela Internet consulta a [API pública do repositório EcoTech no GitHub](https://api.github.com/repos/WalkSouza/EcoTech) para apresentar nome, descrição, quantidade de estrelas e forks, data da última atualização e link. A chamada HTTPS é executada fora da thread principal e a resposta JSON é interpretada no aplicativo. Essa API demonstra integração com um serviço online; ela não é uma base de dados sobre reciclagem.

As ferramentas são acessadas pela área **Ferramentas**. A disponibilidade do GPS e do giroscópio depende do dispositivo e de suas configurações.

### Privacidade e armazenamento

Os dados de equipamentos e os metadados de fotos, localizações e áudios são mantidos no SQLite local. As fotos ficam no diretório de imagens específico do aplicativo; os áudios, no armazenamento interno privado do app. A consulta à API do GitHub é separada desses registros. O Manifest mantém a configuração de backup existente (`allowBackup`); esta documentação não altera essa configuração.

## 🗂️ Organização do projeto

```text
EcoTech/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/ecotech/app/
│       │   ├── MainActivity.java
│       │   ├── activities/
│       │   │   ├── CadastroEquipamentoActivity.java
│       │   │   ├── EquipamentosActivity.java
│       │   │   ├── DetalhesEquipamentoActivity.java
│       │   │   ├── DestinacaoActivity.java
│       │   │   ├── FerramentasActivity.java
│       │   │   ├── FotografiasActivity.java
│       │   │   ├── LocalizacaoActivity.java
│       │   │   ├── MicrofoneActivity.java
│       │   │   ├── GiroscopioActivity.java
│       │   │   └── InternetActivity.java
│       │   ├── adapters/         # EquipamentoAdapter e DemoEquipamentoVisual
│       │   ├── database/         # EquipamentoDAO
│       │   ├── models/           # Equipamento, Destinacao, Fotografia, LocalizacaoEquipamento e GravacaoAudio
│       │   └── navigation/       # Navegação entre áreas e cabeçalho interno
│       └── res/
│           ├── drawable/         # Ícones e elementos vetoriais
│           ├── layout/           # Interfaces XML das Activities e itens
│           ├── menu/             # Menu da navegação principal
│           ├── values/            # Cores, textos e temas
│           └── xml/               # Configuração do FileProvider e backup
├── gradle/libs.versions.toml     # Catálogo de versões e dependências
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew / gradlew.bat         # Gradle Wrapper
```

| Componente | Responsabilidade |
|---|---|
| Activities | Apresentam as telas, tratam ações do usuário e coordenam o acesso às APIs Android e aos dados. |
| Models | Representam equipamentos, destinações, fotografias, localizações e gravações de áudio. |
| `EquipamentoDAO` | Centraliza criação/migração do banco e operações de consulta e persistência SQLite. |
| Adapters | Transformam os registros em itens visuais para as listas. |
| Navigation | Compartilha a navegação entre áreas e cabeçalhos das telas internas. |

As telas são implementadas como **Activities Java** com layouts XML. A navegação principal é compartilhada entre as áreas; as telas de cadastro, detalhes e recursos usam cabeçalhos internos para voltar ou retornar ao início.

## 💾 Persistência local

O acesso ao SQLite é centralizado em `EquipamentoDAO`, uma implementação baseada em `SQLiteOpenHelper`. O banco local chama-se `ecotech.db` e está na **versão 4**. A evolução do esquema é feita por migrações incrementais.

| Tabela | Dados principais |
|---|---|
| `equipamentos` | Nome, categoria, descrição, quantidade, estado, situação e data de cadastro. |
| `fotografias` | Equipamento associado (quando houver), caminho do arquivo e data da captura. |
| `destinacoes` | Equipamento, tipo de destinação, observações e data do registro. |
| `localizacoes_equipamento` | Equipamento associado (quando houver), latitude, longitude, precisão e data. |
| `gravacoes_audio` | Equipamento associado (quando houver), caminho do arquivo e data do registro. |

Fotografias, localizações e áudios podem existir sem associação a um equipamento. A tabela de destinações exige um equipamento associado. Regras no banco restringem as situações e os tipos oficiais e impedem que um equipamento seja marcado como destinado sem um registro de destinação.

Esses registros são locais ao aplicativo. Fotos e áudios são arquivos separados do SQLite; o banco mantém seus caminhos e metadados. A configuração atual do Manifest permite backup do app, conforme descrito em [Privacidade e armazenamento](#privacidade-e-armazenamento).

## 🛠️ Tecnologias e configuração

| Item | Configuração do projeto |
|---|---|
| Linguagem do aplicativo | Java 11 |
| Interfaces | Android XML |
| IDE | Android Studio |
| Sistema de build | Gradle Wrapper com scripts Kotlin DSL (`.gradle.kts`) |
| Android Gradle Plugin | 9.4.1 |
| `compileSdk` | 37 |
| `minSdk` | 23 (Android 6.0) |
| `targetSdk` | 37 |
| Persistência | SQLite nativo do Android |
| Bibliotecas de interface | AndroidX AppCompat, AndroidX Activity, Material Components e ConstraintLayout |

O Manifest declara permissões para câmera, localização aproximada e precisa, gravação de áudio, acesso à Internet e estado da rede. A câmera é declarada como recurso opcional, permitindo a instalação em dispositivos sem câmera.

As versões acima refletem a configuração presente no projeto. Não é indicada uma versão mínima do Android Studio porque ela não está declarada nos arquivos do aplicativo.

## ▶️ Como executar

1. Clone o repositório e abra a pasta `EcoTech` no Android Studio:

   ```bash
   git clone https://github.com/WalkSouza/EcoTech.git
   cd EcoTech
   ```

2. Aguarde a sincronização do Gradle e confirme que o Android SDK da plataforma configurada (`compileSdk 37`) está instalado.
3. Selecione um emulador ou conecte um dispositivo Android. Para testar câmera, GPS e microfone, conceda as permissões solicitadas pelo aplicativo e habilite os recursos necessários no dispositivo.
4. Execute pelo botão **Run** do Android Studio ou compile a variante debug pelo terminal:

   ```bash
   # Windows
   .\gradlew.bat assembleDebug

   # Linux ou macOS
   ./gradlew assembleDebug
   ```

O arquivo de configuração local `local.properties` aponta para o Android SDK da máquina e não deve ser compartilhado como configuração universal.

## 🧠 Conceitos aplicados

- Activities Java, layouts XML, eventos de interface e navegação com `Intent`.
- Ciclo de vida de Activities para atualizar telas e liberar recursos do dispositivo.
- Persistência SQLite com `SQLiteOpenHelper`, `ContentValues`, `Cursor` e padrão DAO.
- CRUD e relacionamento entre equipamentos e registros associados.
- Migração incremental do esquema e restrições de integridade no banco.
- Solicitação de permissões perigosas em tempo de execução.
- Captura de imagem, arquivos do aplicativo e `FileProvider`.
- Localização do dispositivo e integração com aplicativos de mapas por intent.
- Gravação e reprodução de áudio com APIs Android.
- Leitura de eventos do giroscópio com `SensorManager` e ciclo de vida da Activity.
- Requisições HTTPS fora da thread principal e interpretação de JSON.
- Tratamento de erros e exceções nos acessos a recursos do dispositivo, arquivos e rede.
- Controle de versão e hospedagem do código com Git e GitHub.

## 🖼️ Capturas de tela

![Painel inicial](app/docs/screenshots/painel-inicial.jpg)
![Equipamentos](app/docs/screenshots/equipamentos.jpg)
![Ficha detalhada](app/docs/screenshots/ficha-detalhada.jpg)
![Ferramentas](app/docs/screenshots/ferramentas.jpg)
