# Hinova Oficinas — Teste Técnico Android

Aplicativo Android nativo desenvolvido como parte do processo seletivo para a posição de **Desenvolvedor Android/iOS nativo** na **Hinova**.


---

## Visão Geral

O aplicativo permite que usuários associados à Hinova consultem oficinas parceiras, visualizem seus detalhes, indiquem amigos e utilizem recursos nativos do dispositivo como geolocalização e câmera para leitura de QR Code.

---

## Pré-requisitos

- **Android Studio** Hedgehog ou superior
- **JDK 17**
- **Android SDK** com API mínima 26 (Android 8.0)
- Conexão com internet para consumo da API

---

## Estrutura do Projeto

```
ariel.hinova.oficinas/
├── core/
│   ├── data/       → SessionDataStore (DataStore Preferences)
│   ├── di/         → Módulos Hilt (AppModule, RepositoryModule, IndicacaoModule)
│   ├── navigation/ → AppNavGraph (rotas centralizadas)
│   ├── extensions/ → Colors 
│   └── util/       → CpfValidator, TelefoneValidator, PlacaValidator
├── domain/
│   ├── model/      → Entidades de negócio (Oficina, Usuario)
│   └── repository/ → Interfaces dos repositórios
├── data/
│   ├── api/        → HinovaApiService (Retrofit)
│   ├── model/      → Data classes do JSON (Response/Request), RetornoErro
│   └── repository/ → Implementações dos repositórios
└── presentation/
    ├── splash/     → SplashScreen + SplashViewModel
    ├── login/      → LoginScreen + LoginViewModel
    ├── home/       → HomeScreen + LocationViewModel + LocationFooter
    ├── oficinas/   → OficinasScreen + OficinasViewModel
    ├── indicacao/  → IndicacaoScreen + IndicacaoViewModel
    ├── detalheOficina/  → DetalheOficinaScreen + DetalheOficinaViewModel
    └── camera/     → QrCodeScanner (CameraX)
```

> Não é necessário nenhuma configuração adicional de variáveis de ambiente ou chaves de API. A URL base e o código de associação já estão definidos no código.

**Credenciais para teste:**
- **CPF:** `034.048.610-43`
- **Senha:** qualquer senha com 8 ou mais caracteres

---

## Tecnologias utilizadas

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Kotlin | 2.0.21 | Linguagem principal |
| Jetpack Compose | BOM 2024.09 | Interface declarativa |
| Hilt | 2.51.1 | Injeção de dependência |
| Retrofit | 2.11.0 | Consumo de API REST |
| OkHttp | 4.12.0 | Cliente HTTP + logging |
| DataStore Preferences | 1.1.4 | Persistência de sessão |
| Navigation Compose | 2.8.9 | Navegação entre telas |
| CameraX | 1.4.2 | Leitor de QR Code |
| FusedLocationProvider | 21.3.0 | Localização do usuário |
| Coil | 2.7.0 | Carregamento de imagens base64 |
| Accompanist Permissions | 0.34.0 | Gerenciamento de permissões em Compose |

---

## Arquitetura

O projeto segue os princípios da **Clean Architecture** combinada com o padrão **MVVM**, organizado nas seguintes camadas:

A separação em camadas garante que a UI nunca acessa a API diretamente. A camada `presentation` conhece apenas o `domain`, e a camada `data` implementa as interfaces definidas no `domain`. Isso torna o código testável e de fácil manutenção — trocar Retrofit por outra biblioteca, por exemplo, não afeta nenhuma tela.

---

## Decisões Técnicas

### Injeção de dependências — Hilt

Hilt foi escolhido por ser a solução oficial recomendada pelo Google para injeção de dependências em Android, com integração nativa ao ciclo de vida dos `ViewModel`. Todas as dependências da aplicação são providas centralizadamente pelo `AppModule`, instalado no `SingletonComponent`, garantindo que instâncias como `Retrofit`, `OkHttpClient`, `SessionDataStore` e `FusedLocationProviderClient` sejam criadas uma única vez e compartilhadas em toda a app. Utiliza KSP (Kotlin Symbol Processing) no lugar do KAPT, o que reduz o tempo de build.

### Persistência de sessão — DataStore Preferences

O `DataStore` foi escolhido em substituição ao `SharedPreferences` por ser reativo por padrão (baseado em `Flow`), thread-safe e integrado nativamente com coroutines. Os dados do usuário são persistidos após o login e lidos na `SplashScreen` para decidir se o app abre diretamente na Home ou redireciona para o Login.

### Estado da UI — StateFlow

Cada `ViewModel` expõe um único `UiState` via `StateFlow`. A UI observa esse estado e se redesenha automaticamente quando há mudanças.

### Navegação — Navigation Compose

Todas as rotas estão centralizadas no `AppNavGraph` como constantes no objeto `Routes`, evitando strings dispersas pelo código. O `popUpTo` com `inclusive = true` é utilizado em cada transição para limpar o back stack e impedir que o usuário retorne à Splash ou ao Login após autenticar.

### Consumo de API — Retrofit + OkHttp

O cliente HTTP foi configurado com `OkHttpClient`, adicionando `HttpLoggingInterceptor` em nível `BODY` para facilitar o debug durante o desenvolvimento, e timeouts de 30 segundos para conexão e leitura, evitando que o app fique bloqueado em caso de instabilidade na rede.

### Geolocalização — FusedLocationProviderClient

O `FusedLocationProviderClient` foi escolhido por combinar GPS e rede para obter a localização de forma mais precisa e eficiente do que os provedores individuais do Android. A implementação é assíncrona, utilizando coroutines para que a lista de oficinas carregue em paralelo sem aguardar o resultado do Geocoder. Após avaliar o comportamento em testes, optei por utilizar a **última localização conhecida** do dispositivo em vez de manter o sistema de geolocalização ativo continuamente, reduzindo o consumo de bateria sem comprometer a funcionalidade — a app não requer atualizações constantes de posição.

---

## Telas do Aplicativo

### Design

A interface foi desenvolvida com uma paleta de cores baseada em tons de azul, proporcionando uma identidade visual consistente e profissional em todas as telas.

---

### Login

Exibida apenas quando não há sessão ativa armazenada no dispositivo. Caso o usuário já tenha feito login anteriormente, o app redireciona automaticamente para a Home.

Contém dois campos de entrada: **CPF** (validado em formato e dígitos verificadores) e **Senha** (mínimo de 8 caracteres). Como o teste não exige integração com API para autenticação, a validação é feita comparando o CPF informado com o CPF do usuário mockado na aplicação.

Após o login bem-sucedido, o app exibe por **2 segundos** os dados do usuário autenticado — nome, CPF, e-mail, telefone, situação, entre outros — antes de redirecionar para a Home. Essa exibição ocorre na tela de **Splash**, que é o ponto de entrada do app e tem como responsabilidade principal decidir o fluxo de navegação: se já existe sessão ativa, exibe os dados do usuário e navega para a Home; caso contrário, redireciona para o Login. Essa foi uma decisão de design própria: como um dos requisitos do teste era apresentar as informações do usuário logado, e a Splash já cumpre o papel de ponto de entrada, optei por centralizar essa responsabilidade nela de forma natural e não intrusiva.

---

### Home

Composta por três elementos principais: **botão de logout** no canto superior direito, **rodapé fixo** com a localização atual do dispositivo e **barra de navegação com duas abas** — Oficinas e Indicação.

---

### Aba — Oficinas

Exibe a lista de oficinas obtidas da API externa. Cada item apresenta foto em miniatura à esquerda, nome da oficina, descrição curta, avaliação e status (ativa/inativa). A lista suporta **pull-to-refresh** e pode ser **filtrada por status**: ativas ou todas.

---

### Detalhe da Oficina

Exibe de forma clara e organizada todas as informações disponíveis sobre a oficina selecionada: foto, avaliação, nome, descrição curta, descrição completa, telefone, e-mail e endereço. Na parte inferior há um botão para acessar o **leitor de QR Code**.

---

### Leitor de QR Code

Abre a câmera do dispositivo para leitura de QR Code. Na primeira utilização, o app solicita permissão de acesso à câmera.

---

### Aba — Indicação

Permite indicar um amigo através de um formulário com os campos: CPF do amigo, telefone, e-mail, placa do veículo do usuário e observação (opcional). Todos os campos obrigatórios possuem validação de formato. Após o envio bem-sucedido, o formulário é limpo automaticamente — **exceto o campo de placa**, preservado para facilitar novas indicações consecutivas.

---



## Uso de Inteligência Artificial

O desenvolvimento contou com IA como ferramenta de apoio. Em cada caso, as respostas geradas foram analisadas, validadas e adaptadas com base no entendimento técnico adquirido.

---

### Prompt 1 — Arquitetura e navegação

**Prompt utilizado:**
> *"Vocé é desenvolvedor Android nativo. Preciso que gere a estrutura completa do projeto: organização de pastas, separação em camadas (View, ViewModel e dados), navegação com Navigation Compose e gerenciamento de sessão escalável com DataStore. Segue a especificação completa do teste: [especificação]"*

**Resposta da IA:**
Gerou a estrutura de pastas, o `AppNavGraph` com todas as rotas, o `SessionDataStore` com fluxo reativo e sugeriu o uso de **Hilt** como framework de injeção de dependências — tecnologia que não estava no meu repertório habitual. Isso motivou uma pesquisa própria sobre o tema para entender o que estava sendo gerado e avaliar se era a escolha correta.

**O que validei e modifiquei:**
Compreendi o funcionamento do Hilt e confirmei que é a solução oficial recomendada pelo Google para DI em Android. Entendi o fluxo de navegação gerado e identifiquei que a tela Splash, além de decidir o destino inicial, era o lugar natural para exibir os dados do usuário autenticado por 2 segundos antes de redirecionar para a Home. Além disso, toda a camada visual do aplicativo foi desenvolvida de forma independente: o design dos itens da lista de oficinas, a estética dos formulários, a paleta de cores e a experiência geral do usuário foram decisões e implementações próprias. Por fim, optei por forçar o tema claro em toda a aplicação, desativando o suporte ao modo escuro. Essa foi uma decisão consciente de consistência visual: como o app não requer suporte a dark mode, garantir que todos os usuários vejam a mesma interface independentemente das configurações do dispositivo era mais importante do que oferecer as duas variantes.

---

### Prompt 2 — Geolocalização assíncrona

**Prompt utilizado:**
> *"Preciso implementar geolocalização na tela Home usando FusedLocationProviderClient de forma assíncrona, para que a lista de oficinas carregue em paralelo sem aguardar o resultado do Geocoder. A localização deve ser exibida no rodapé da tela."*

**Resposta da IA:**
Gerou a implementação completa da geolocalização, utilizando coroutines para execução assíncrona e exibindo endereço aproximado no rodapé.

**O que validei e modifiquei:**
A escolha do `FusedLocationProviderClient` foi uma decisão própria, por combinar GPS e rede de forma mais precisa e eficiente do que os provedores individuais do Android. Ao testar a implementação, percebi que a localização permanecia ativa continuamente enquanto o usuário estava na Home, representando consumo desnecessário de bateria. Como a app não requer atualizações constantes de posição, decidi utilizar a última localização conhecida do dispositivo, otimizando o consumo de recursos sem comprometer a funcionalidade.

---

### Prompt 3 — Validações de formulários

**Prompt utilizado:**
> *"Preciso implementar validações para os seguintes campos em um app Android nativo: CPF com verificação de formato e dígitos verificadores, telefone no formato brasileiro e placa de veículo no padrão brasileiro (formato antigo e Mercosul). Como posso implementar cada uma dessas validações em Kotlin?"*

**Resposta da IA:**
Gerou as funções de validação para cada campo, incluindo o algoritmo de cálculo dos dígitos verificadores do CPF, as máscaras de formato para telefone e os padrões aceitos para placas nos dois formatos.

**O que validei e modifiquei:**
As validações foram consultadas separadamente, em especial a lógica dos dígitos verificadores do CPF, que possui uma estrutura matemática específica. Pesquisei sobre o tema para compreender o cálculo e verificar que a implementação estava correta. Apliquei as validações nos campos correspondentes de cada formulário, defini quais eram obrigatórios e quais opcionais, e adicionei o comportamento de preservar o campo de placa após o envio do formulário de indicação.

---

### Prompt 4 — Camada de acesso a dados

**Prompt utilizado:**
> *"Preciso implementar a camada de acesso a dados para consumir uma API REST em um app Android nativo. Tenho a documentação com dois endpoints: um GET para listar oficinas e um POST para envio de indicação de amigo. Pode gerar a configuração completa do Retrofit com OkHttp, os modelos de dados e a interface de serviço?"*

**Resposta da IA:**
Gerou a configuração completa do `AppModule` com Hilt, incluindo `OkHttpClient` com interceptor de logging e timeouts, a instância do `Retrofit` apontando para a URL base da Hinova, a interface `HinovaApiService` com os dois endpoints mapeados e os modelos de request e response correspondentes.

**O que validei e modifiquei:**
Com a documentação fornecida pela Hinova em mãos, validei cada endpoint gerado contra a especificação — verificando os parâmetros do `GET /Api/Oficina`, o código de associação `601` e a estrutura do body do `POST /Api/Indicacao` com seus campos obrigatórios e opcionais. Ajustei os modelos de dados para refletir exatamente o contrato da API, garantindo que os campos coincidissem com o retorno real do servidor.

---

## Autor

Desenvolvido como parte do processo seletivo para Desenvolvedor Android nativo.
