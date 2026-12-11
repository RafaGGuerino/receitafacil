# Receita Fácil

Aplicativo Android de receitas culinárias, desenvolvido como **trabalho final** da disciplina **Mobile 1**, com toda a interface em **Jetpack Compose**.

## Objetivo do aplicativo

O Receita Fácil permite consultar uma lista de receitas, buscar pelo nome, filtrar por categoria, ver os detalhes de cada receita (ingredientes, modo de preparo, rendimento e observação) e marcar as preferidas como **favoritas**, que ficam reunidas em uma tela própria.

As receitas ficam em um arquivo JSON dentro do app (`app/src/main/assets/receitas.json`) e são lidas com `kotlinx.serialization`. **Não há API, banco de dados, chaves nem senhas.** Os favoritos são salvos no próprio aparelho (SharedPreferences).

## Telas

1. **Lista de receitas:** campo de busca, filtro de categorias (chips em `LazyRow`) e cards das receitas (`LazyColumn`) com foto, nome, categoria, tempo e selo ★ nas favoritas. O menu ⋮ tem as opções *Recarregar receitas* e *Simular erro de carregamento* (para demonstrar o estado de erro).
2. **Detalhe da receita:** foto, nome, categoria e tempo, rendimento, ingredientes, modo de preparo e observação (só aparece se existir). O botão flutuante ★ adiciona/remove dos favoritos e mostra uma Snackbar.
3. **Favoritas:** lista só com as receitas favoritas, com mensagem própria quando ainda não há nenhuma.

Fluxo: Lista → Detalhe, Lista → Favoritas → Detalhe. A seta da barra superior e o botão "voltar" do sistema retornam à tela anterior.

## Como os itens avaliativos são atendidos

| Item | Onde está |
|---|---|
| 3 telas conectadas, só Compose, sem layouts XML | `ui/lista/ListaScreen.kt`, `ui/detalhe/DetalheScreen.kt`, `ui/favoritas/FavoritasScreen.kt` (não existe pasta `res/layout`) |
| `LazyRow` / `LazyColumn` | Filtro de categorias (`LazyRow`) e lista de cards (`LazyColumn`) em `ListaScreen.kt` |
| `ViewModel` | `ListaViewModel`, `DetalheViewModel`, `FavoritasViewModel`, com `StateFlow` observado pela UI via `collectAsStateWithLifecycle` |
| Operação assíncrona com coroutines | `ReceitaRepository.carregarReceitas()` lê e desserializa o JSON em `Dispatchers.IO` (com um atraso que simula a rede); `FavoritosRepository.alternar()` grava os favoritos em `Dispatchers.IO`. As chamadas partem de `viewModelScope.launch` |
| Feedback para cada estado | `sealed interface UiState` (`Carregando`, `Sucesso`, `Vazio`, `Erro`) em `ui/UiState.kt`, exibido com `EstadoCarregando`, `EstadoErro` (com "Tentar novamente") e `EstadoVazio` em `ui/componentes/Estados.kt`. Vazio aparece na busca sem resultado e na tela de favoritas sem favoritos. Erro pode ser visto pelo menu ⋮ > *Simular erro de carregamento* |
| Navigation 3 em uma única `Activity` | `MainActivity` é a única Activity; `navigation/NavegacaoApp.kt` usa `rememberNavBackStack`, `NavDisplay` e `entryProvider`. As chaves ficam em `navigation/Rotas.kt` |
| Valores opcionais (`String?`, `Int?`) | `Receita.observacao: String?` (seção some se for nula/vazia), `Receita.porcoes: Int?` ("Rendimento não informado"), `Receita.imagem: String?` (placeholder "Sem foto"); `categoriaSelecionada: String?` (null = "Todas") |
| `kotlinx.serialization` | `@Serializable data class Receita` desserializada de `assets/receitas.json`; as chaves de navegação também são `@Serializable` para o back stack ser salvo e restaurado |
| Dados sensíveis fora do repositório | O app não usa nenhuma credencial. Mesmo assim, `secrets.properties` e `.env` estão no `.gitignore` |
| Dados sensíveis fora dos logs | O app não grava nada no Logcat (não há chamadas `Log`/`println`); erros viram apenas mensagens genéricas na tela |

## Arquitetura

```
app/src/main/java/com/rafagguerino/receitafacil/
├── MainActivity.kt            # única Activity: tema + navegação
├── ReceitaFacilApp.kt         # Application, cria o AppContainer
├── data/
│   ├── AppContainer.kt        # injeção de dependências manual (repositórios únicos)
│   ├── ReceitaRepository.kt   # lê assets/receitas.json (coroutines + kotlinx.serialization)
│   └── FavoritosRepository.kt # favoritos em SharedPreferences, expostos como StateFlow
├── model/
│   └── Receita.kt             # data class @Serializable e imutável
├── navigation/
│   ├── Rotas.kt               # chaves de navegação (NavKey @Serializable)
│   └── NavegacaoApp.kt        # NavDisplay + back stack (Navigation 3)
└── ui/
    ├── UiState.kt             # estados Carregando / Sucesso / Vazio / Erro
    ├── theme/Tema.kt          # cores do app (Material 3)
    ├── componentes/           # Composables reutilizáveis (barra, card, imagem, estados)
    ├── lista/                 # tela 1: ListaScreen + ListaViewModel
    ├── detalhe/               # tela 2: DetalheScreen + DetalheViewModel
    └── favoritas/             # tela 3: FavoritasScreen + FavoritasViewModel
```

Padrão **MVVM**: as telas só desenham o estado recebido do ViewModel e repassam as ações do usuário; o ViewModel chama os repositórios em coroutines e transforma o resultado em `UiState`. Cada tela da pilha tem seu próprio ViewModel (decorator `rememberViewModelStoreNavEntryDecorator`), descartado quando a tela sai da pilha.

## Como rodar o projeto localmente

### Pré-requisitos

- **Android Studio** em versão recente, com suporte ao Android Gradle Plugin 9.4.1, Gradle 9.6 e **compileSdk 37** (instale o *Android SDK Platform 37* pelo SDK Manager se o Android Studio pedir).
- **Conexão com a internet** na primeira abertura, para o Gradle baixar as dependências e o JDK configurado como toolchain do projeto.
- Um **emulador** (ex.: Pixel 6) ou um celular com **Android 7.0 (API 24) ou superior**.

Não é necessário nenhum arquivo `secrets.properties`, `.env`, chave de API ou configuração extra.

### Passo a passo

1. Clone o repositório:
   ```bash
   git clone https://github.com/RafaGGuerino/receitafacil.git
   ```
2. No Android Studio, escolha **File > Open** e selecione a pasta do projeto.
3. Aguarde o **Gradle Sync** terminar (na primeira vez pode demorar alguns minutos).
4. Crie ou selecione um emulador em **Device Manager** (ou conecte um celular com depuração USB ativada).
5. Selecione a configuração **app** e clique em **Run ▶**.

### Roteiro rápido para testar os estados

1. **Carregando:** ao abrir o app (e ao entrar no detalhe ou nas favoritas) aparece um indicador de progresso por menos de 1 segundo, enquanto o JSON é lido.
2. **Sucesso:** a lista de receitas aparece; toque em um card para abrir o detalhe.
3. **Vazio:** abra a tela de Favoritas (ícone ★ na barra superior) antes de favoritar qualquer receita, ou digite na busca um nome que não existe (ex.: `xyz`).
4. **Erro:** na lista, toque no menu ⋮ > **Simular erro de carregamento**. A mensagem de erro aparece com o botão **Tentar novamente**, que recarrega as receitas.
5. **Opcionais:** a receita *Suco de Laranja com Couve* não tem foto, rendimento nem observação, e mostra "Sem foto", "Rendimento não informado" e esconde a seção de observação.

### Problemas comuns

- **"Failed to find target with hash string 'android-37'" ou aviso de plataforma ausente:** abra **Tools > SDK Manager** e instale o **Android SDK Platform 37** (ou clique no link *Install missing platform* que o Android Studio mostra) e sincronize de novo.
- **Erro de versão do JDK/Gradle:** em **Settings > Build, Execution, Deployment > Build Tools > Gradle**, deixe o *Gradle JDK* como o JDK padrão do Android Studio. O Gradle baixa o JDK do projeto sozinho na primeira execução.
- **Sync falhou por falta de internet ou cache corrompido:** com a internet ligada, use **File > Sync Project with Gradle Files**. Se continuar, use **File > Invalidate Caches > Invalidate and Restart**.
- **Por que o Compose BOM é 2026.09.00 e não o mais novo:** BOMs mais recentes trazem o Compose 1.13, que exige compileSdk 37.1. O 2026.09.00 (Compose 1.12.1) compila com o compileSdk 37 usado pelo projeto.

### Pelo terminal (opcional)

```bash
./gradlew assembleDebug        # Linux/macOS
gradlew.bat assembleDebug      # Windows
```

O APK é gerado em `app/build/outputs/apk/debug/`.

## Bibliotecas utilizadas

| Biblioteca | Para que serve |
|---|---|
| **Jetpack Compose** (BOM, UI, Material 3) | Toda a interface declarativa: telas, cards, chips, barra superior, Snackbar |
| **Activity Compose** | `setContent` e `enableEdgeToEdge` na `MainActivity` |
| **Navigation 3** (`navigation3-runtime`, `navigation3-ui`) | Navegação entre as telas com back stack de chaves (`NavDisplay`) |
| **Lifecycle ViewModel Compose / Runtime Compose** | `viewModel { }` nas telas e `collectAsStateWithLifecycle` para observar `StateFlow` |
| **Lifecycle ViewModel Navigation3** | Um `ViewModelStore` por tela da pilha de navegação |
| **kotlinx.serialization (JSON)** | Desserializa `receitas.json` em `List<Receita>` e salva as chaves de navegação |
| **Kotlin Coroutines** (via AndroidX) | Leitura do JSON e gravação dos favoritos fora da thread principal |
| **AndroidX Core KTX** | Extensões Kotlin, como `SharedPreferences.edit { }` |
| **JUnit / Espresso** | Apenas para testes (não fazem parte do app) |
