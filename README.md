# Véu de Vinil

API REST para administração e comércio eletrônico de discos de vinil, desenvolvida como trabalho final da disciplina de Tópicos de Programação I do curso de Sistemas de Informação da Universidade Estadual do Tocantins (Unitins).

**Autor:** Davi Lucas Pereira de Araújo

## Sobre o projeto

O Véu de Vinil reúne as funcionalidades administrativas de um e-commerce e os serviços destinados ao cliente. A aplicação permite gerenciar o catálogo de discos, artistas, gêneros musicais, faixas e edições especiais, além de realizar cadastros, autenticação, consultas, compras e acompanhamento de pedidos.

Cada edição de um álbum possui identificação, preço, estoque e características físicas próprios. A API diferencia as informações administrativas dos dados disponibilizados na vitrine pública.

## Tecnologias

| Tecnologia | Finalidade |
| --- | --- |
| Java 25 e Quarkus | Desenvolvimento da API REST |
| Hibernate ORM com Panache | Mapeamento objeto-relacional e persistência |
| PostgreSQL | Banco de dados relacional |
| Keycloak, OpenID Connect e JWT | Autenticação e controle de acesso |
| Hibernate Validator | Validação de dados |
| OpenAPI e Swagger UI | Documentação e interação com a API |
| JBoss Logging | Registro de operações e diagnóstico |
| Quarkus Mailer, Mailpit e SMTP do Gmail | Envio de e-mails, captura local e entrega externa opcional |
| JUnit 5 e Mockito | Testes unitários |
| Maven Wrapper e Docker Compose | Build e configuração do ambiente |

## Arquitetura

A aplicação é organizada em camadas, com responsabilidades distintas:

| Camada | Responsabilidade |
| --- | --- |
| `model` | Entidades, relacionamentos e enumerações do domínio |
| `dto` | Contratos de entrada e saída da API |
| `repository` | Acesso ao banco de dados |
| `service` | Regras de negócio, validações e transações |
| `resource` | Endpoints REST e controle de acesso |

A estrutura também contempla componentes de segurança, tratamento de exceções, logging e classes utilitárias.

```text
.
├── .mvn/
├── keycloak/
├── docs/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       └── java/
├── .env.example
├── docker-compose.yml
├── Dockerfile
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Modelagem

O modelo de domínio tem `Vinil` como entidade central do catálogo. Os relacionamentos permitem representar artistas, estilos musicais, faixas, edições especiais, usuários, clientes, endereços e pedidos.

O [diagrama de classes UML](docs/UML_Veu_de_Vinil.mmd) documenta a estrutura do domínio e seus relacionamentos.

| Entidade | Características |
| --- | --- |
| `Vinil` | Álbum, preço, código de barras, estoque e status |
| `VersaoEspecialVinil` | Especialização de `Vinil` por herança `JOINED`, com vínculo ao álbum original |
| `Cantor` | Artistas associados aos vinis por relacionamento N:M |
| `EstiloMusical` | Classificação musical dos vinis |
| `Musica` | Faixas que compõem um vinil |
| `InformacaoFisicaVinil` | Características físicas, incorporadas à entidade `Vinil` com `@Embedded` |
| `Usuario` | Conta, perfil de acesso e vínculo com o Keycloak |
| `Cliente` | Dados pessoais, endereços e lista de desejos |
| `Pedido` e `ItemPedido` | Registro das compras e dos respectivos itens |
| `TokenRecuperacaoSenha` | Controle de códigos temporários de recuperação |

A classe `DefaultEntity` centraliza identificação, auditoria de criação e atualização e controle de versão das entidades que a estendem.

## Funcionalidades

### Administração

Os sete CRUDs administrativos são restritos ao perfil `ADMIN`: vinis, versões especiais, artistas, estilos musicais, músicas, usuários e clientes. O catálogo possui consultas por título, artista e gênero, além do gerenciamento de estoque e disponibilidade.

### Catálogo público

A vitrine disponibiliza listagem, busca por título, detalhes por ID, filtros por cor do disco, artista e gênero musical, e agrupamento de edições por álbum original. A listagem apresenta vinis disponíveis com estoque positivo. As edições esgotadas podem ser identificadas como não selecionáveis na consulta de versões.

Os DTOs públicos são independentes dos DTOs administrativos. Informações internas de cadastro, auditoria e identificação de artistas e faixas não são expostas na vitrine.

### Área do cliente

- Cadastro simples, completo e complementação cadastral.
- Autenticação específica para clientes.
- Consulta e atualização dos dados pessoais.
- Consulta dos endereços vinculados à própria conta.
- Inclusão e remoção de vinis da lista de desejos.
- Registro de pedidos e histórico de compras.
- Alteração e recuperação de senha.

## Execução local

### Com Docker Compose

**Requisito:** Docker com Compose.

A partir da raiz do projeto:

```bash
docker compose up --build
```

O Compose disponibiliza a API, o PostgreSQL, o Keycloak com o realm `veu-de-vinil` e o Mailpit.

### Modo de desenvolvimento

**Requisitos:** JDK 25 e Docker com Compose. O Maven Wrapper está incluído no projeto.

```bash
docker compose up -d db keycloak mailpit
```

Windows (PowerShell):

```powershell
.\mvnw.cmd quarkus:dev
```

Linux ou macOS:

```bash
./mvnw quarkus:dev
```

### Serviços

| Serviço | Endereço local |
| --- | --- |
| API REST | <http://localhost:8080> |
| Swagger UI | <http://localhost:8080/q/swagger-ui/> |
| Keycloak Admin Console | <http://localhost:8180/admin/> |
| Mailpit | <http://localhost:8025/> |
| PostgreSQL | `localhost:5433` (porta padrão externa) |

O catálogo inicial é disponibilizado em `src/main/resources/import.sql`. A configuração do realm está no diretório `keycloak/`.

### Contas de demonstração

| Perfil | E-mail / usuário | Senha inicial |
| --- | --- | --- |
| Administrador da API | `admin@veudevinil.com` | `123456` |
| Cliente da API | `cliente@exemplo.com` | `123456` |
| Administração do Keycloak | `admin` | `admin` |

As credenciais correspondem à configuração inicial de demonstração e podem diferir em volumes previamente utilizados. Não são destinadas a ambientes de produção.

A configuração de ambiente pode ser consultada em `.env.example`. O PostgreSQL utiliza a porta externa configurável por `POSTGRES_PORT` (padrão `5433`) e a porta interna `5432`. A execução da API fora do Docker utiliza as variáveis de ambiente do terminal.

Para encerrar o ambiente preservando os dados:

```bash
docker compose down
```

Os volumes persistentes não devem ser removidos sem backup. A importação do realm ocorre na inicialização de um ambiente novo; alterações no arquivo de configuração não substituem automaticamente um realm já existente.

### Envio de e-mails por SMTP (opcional)

O modo padrão utiliza o Mailpit para capturar mensagens localmente, sem enviá-las a destinatários externos. A aplicação também permite utilizar um servidor SMTP real, como o Gmail, por meio das configurações do Quarkus Mailer, sem alterações no código Java.

Para utilizar o Gmail, é necessário habilitar a verificação em duas etapas na conta remetente e gerar uma [senha de aplicativo](https://myaccount.google.com/apppasswords).

No PowerShell, a partir da raiz do projeto:

```powershell
$gmail = Read-Host "Gmail do remetente"
$senha = Read-Host "Senha de aplicativo" -AsSecureString

$env:QUARKUS_MAILER_FROM = $gmail
$env:QUARKUS_MAILER_USERNAME = $gmail
$env:QUARKUS_MAILER_PASSWORD = [System.Net.NetworkCredential]::new("", $senha).Password.Replace(" ", "")
$env:QUARKUS_MAILER_HOST = "smtp.gmail.com"
$env:QUARKUS_MAILER_PORT = "587"
$env:QUARKUS_MAILER_TLS = "false"
$env:QUARKUS_MAILER_START_TLS = "REQUIRED"
$env:QUARKUS_MAILER_AUTH_METHODS = "LOGIN PLAIN"
$env:QUARKUS_MAILER_MOCK = "false"

docker compose up -d db keycloak
.\mvnw.cmd quarkus:dev
```

As variáveis são temporárias e devem ser definidas no mesmo terminal que inicia a API pelo Maven Wrapper. Nesse modo, o Mailpit não é necessário. Ao encerrar o terminal, as configurações temporárias deixam de ser aplicadas e uma nova execução sem essas variáveis utiliza o SMTP local padrão.

A senha de aplicativo é uma credencial exclusiva para autenticação SMTP. Não deve ser registrada no código-fonte, no README, em logs ou no repositório Git.

### Fluxo de recuperação de senha

1. `POST /auth/esqueci-senha`: recebe o e-mail cadastrado e retorna HTTP `202` com mensagem genérica.
2. O Quarkus gera o código temporário e envia a mensagem ao endereço cadastrado pelo servidor SMTP configurado.
3. `POST /auth/redefinir-senha`: recebe o código e a nova senha, valida a solicitação e atualiza as credenciais no Keycloak e no banco local. Retorna HTTP `204` em caso de sucesso.

O fluxo foi validado manualmente com o SMTP do Gmail, incluindo recebimento da mensagem em uma caixa de entrada real e redefinição da senha. O HTTP `202` por si só não comprova a entrega da mensagem, pois a resposta é intencionalmente genérica.

## Referência da API

A documentação completa dos contratos, parâmetros e esquemas de requisição está disponível no Swagger UI.

### Autenticação e cadastro

| Método | Endpoint | Acesso |
| --- | --- | --- |
| POST | `/auth/login/admin` | Público |
| POST | `/auth/login/cliente` | Público |
| POST | `/auth/refresh` | Renovação de token |
| GET | `/auth/me` | Autenticado |
| POST | `/auth/esqueci-senha` | Público |
| POST | `/auth/redefinir-senha` | Público |
| POST | `/ecommerce/cadastro/simples` | Público |
| POST | `/ecommerce/cadastro/completo` | Público |
| PUT | `/ecommerce/cadastro/complementar` | CLIENTE |

### Recursos administrativos

Todos os recursos abaixo exigem o perfil `ADMIN` e disponibilizam operações de cadastro, consulta, atualização e exclusão.

| Endpoint | Recurso |
| --- | --- |
| `/vinis` | Catálogo de vinis |
| `/vinis/versoes-especiais` | Edições especiais |
| `/cantores` | Artistas |
| `/estilos-musicais` | Gêneros musicais |
| `/musicas` | Faixas |
| `/usuarios` | Usuários |
| `/clientes` | Clientes |

Consultas complementares: `/vinis/search?titulo=`, `/vinis/cantor/{id}`, `/vinis/estilo/{id}`, `/vinis/originais` e `/musicas/vinil/{idVinil}`.

### Catálogo público

| Método | Endpoint | Finalidade |
| --- | --- | --- |
| GET | `/ecommerce/vinis` | Listagem e pesquisa por título |
| GET | `/ecommerce/vinis/{id}` | Detalhes do vinil |
| GET | `/ecommerce/vinis/grupos` | Álbuns agrupados por edição |
| GET | `/ecommerce/vinis/{id}/versoes` | Edições do mesmo álbum |
| GET | `/ecommerce/vinis/filtros` | Opções de filtro |
| GET | `/ecommerce/vinis/filtrar` | Filtragem por atributo |

### Operações do cliente

Todas as rotas abaixo exigem JWT com perfil `CLIENTE`.

| Método | Endpoint | Finalidade |
| --- | --- | --- |
| GET | `/cliente/me` | Consulta do perfil |
| PUT | `/cliente/me` | Atualização dos dados pessoais |
| PUT | `/cliente/me/senha` | Alteração de senha |
| GET | `/cliente/enderecos` | Consulta dos próprios endereços |
| GET | `/cliente/lista-desejos` | Consulta dos favoritos |
| POST | `/cliente/lista-desejos/{idVinil}` | Inclusão de um vinil |
| DELETE | `/cliente/lista-desejos/{idVinil}` | Remoção de um vinil |
| POST | `/pedidos` | Registro de compra |
| GET | `/pedidos/historico` | Histórico de pedidos |

### Exemplo de registro de pedido

`POST /pedidos`

```json
{
  "idEnderecoEntrega": 1,
  "formaPagamento": "PIX",
  "valorTotal": 159.90,
  "itens": [
    {
      "idVinil": 1,
      "quantidade": 1
    }
  ]
}
```

Os IDs e valores são ilustrativos e dependem dos endereços, das edições e dos preços existentes no banco. O endpoint exige autenticação como cliente e retorna HTTP `201` quando a compra é registrada.

## Regras de negócio e segurança

### Controle de acesso

A autenticação é realizada pelo Keycloak, com endpoints distintos para administradores e clientes. O perfil é validado no backend, e o cadastro público cria exclusivamente contas `CLIENTE`.

As operações privadas identificam a conta pelo `subject` do JWT, sem receber o ID do cliente como parâmetro. As senhas mantidas no banco local utilizam hash PBKDF2 e não são devolvidas nas respostas.

### Compra e estoque

O servidor consulta os preços atuais, agrupa itens repetidos, verifica o vínculo do endereço com o cliente e recalcula o total com `BigDecimal`. A divergência em relação ao valor informado resulta em HTTP `409` antes de qualquer alteração no estoque.

O registro do pedido, de seus itens e a atualização de estoque ocorrem em uma transação. Bloqueios pessimistas protegem os registros durante compras concorrentes. Quando o estoque chega a zero, o vinil passa ao status `ESGOTADO`.

O pedido é iniciado com status `AGUARDANDO_PAGAMENTO`. O histórico preserva o preço unitário registrado no momento da compra.

### Cadastro e recuperação de senha

CPF e e-mail possuem validação e controle de duplicidade. O primeiro endereço cadastrado é definido como principal. A atualização dos dados pessoais e das credenciais mantém o vínculo com o Keycloak.

A recuperação de senha utiliza código aleatório de uso único, armazenado como hash SHA-256, com validade de 15 minutos. A solicitação retorna mensagem genérica para reduzir a exposição da existência de contas. Por padrão, as mensagens são capturadas pelo Mailpit; opcionalmente, podem ser entregues a caixas de entrada reais por SMTP autenticado com STARTTLS. O envio é realizado pelo Quarkus, enquanto o Keycloak participa da atualização das credenciais.

### Auditoria, logging e tratamento de erros

- `@PrePersist` e `@PreUpdate` registram datas de criação e atualização no ORM.
- `@Version` implementa controle otimista de concorrência.
- JBoss Logging registra operações e resultados HTTP sem incluir senhas, tokens ou corpos de requisição.
- As respostas de erro tratadas pela aplicação seguem o formato `application/problem+json` (Problem Details).

| Status HTTP | Significado no contexto da API |
| --- | --- |
| 200 / 201 / 204 | Consulta, criação ou operação bem-sucedida |
| 202 | Solicitação de recuperação de senha aceita |
| 400 | Dados inválidos |
| 401 | Autenticação ausente ou inválida |
| 403 | Acesso não autorizado para o perfil |
| 404 | Recurso não encontrado ou indisponível |
| 409 | Conflito de negócio, duplicidade ou concorrência |
| 503 | Falha de integração com serviço externo, quando aplicável |

## Testes

Os testes unitários estão disponíveis em `src/test/java`, utilizando JUnit 5 e Mockito. A suíte contempla recursos REST, regras de negócio, validações, respostas HTTP e contratos JSON.

Windows:

```powershell
.\mvnw.cmd test
```

Linux ou macOS:

```bash
./mvnw test
```

Para compilar, executar os testes e gerar o pacote da aplicação, utilize `.\mvnw.cmd clean package` no PowerShell ou `./mvnw clean package` no Linux/macOS.

A validação integrada da autenticação, persistência e envio de e-mails pode ser realizada pelo Swagger UI com PostgreSQL, Keycloak e o servidor SMTP configurado (Mailpit ou Gmail). Os testes unitários não substituem a verificação dessas integrações.

## Escopo e limitações

O projeto foi desenvolvido para fins acadêmicos, com foco no backend. O Swagger UI disponibiliza a interface de documentação e interação com a API; não há uma aplicação frontend independente.

Não há integração com gateway de pagamentos, verificação de titularidade de e-mail no cadastro ou revogação explícita de todos os JWTs previamente emitidos após alteração de senha. O Mailpit captura mensagens localmente; a entrega externa exige configuração SMTP e credenciais válidas.

As operações envolvendo PostgreSQL e Keycloak não constituem uma transação distribuída. Falhas entre os dois serviços podem exigir reconciliação administrativa. O ambiente local utiliza credenciais de demonstração e configuração de atualização automática do esquema, não destinadas a produção.


## Solução de problemas

### Inicialização do Keycloak

Antes de utilizar as funcionalidades de autenticação e cadastro,
confirme que o Keycloak terminou sua inicialização.

```powershell
docker logs veudevinil-keycloak --tail 50
```

Verifique a disponibilidade do realm:

```powershell
(Invoke-RestMethod "http://localhost:8180/realms/veu-de-vinil/.well-known/openid-configuration").issuer
```

### Erro HTTP 503 ou timeout

Em computadores com recursos limitados, a comunicação com
o Keycloak pode apresentar lentidão.

O cliente HTTP utiliza timeout de conexão de 30 segundos
e timeout de requisição de 60 segundos. O login personalizado
do Swagger possui limite de 90 segundos.

Caso o problema persista, verifique os logs e a disponibilidade
dos containers.

```powershell
docker ps -a
docker stats --no-stream
docker logs veudevinil-keycloak --tail 100
```

### Catálogo inicial vazio

Caso as tabelas tenham sido criadas, mas os dados iniciais
não tenham sido carregados, verifique o conteúdo do banco:

```powershell
docker exec veudevinil-db psql -U topicos1 -d topicos1db -c "SELECT COUNT(*) FROM vinil;"
```

Se a carga inicial estiver ausente, faça um backup:

```powershell
docker exec veudevinil-db pg_dump -U topicos1 -d topicos1db -Fc -f /tmp/backup.dump
docker cp veudevinil-db:/tmp/backup.dump ./backup-veudevinil.dump
```

Após conferir o arquivo import.sql e a correspondência das
contas de demonstração com o realm do Keycloak, execute:

```powershell
docker cp ./src/main/resources/import.sql veudevinil-db:/tmp/import.sql
docker exec veudevinil-db psql -U topicos1 -d topicos1db -v ON_ERROR_STOP=1 --single-transaction -f /tmp/import.sql
```

O procedimento não exige a remoção dos volumes.
Não execute docker compose down -v sem um backup.
Não inclua o arquivo de backup no repositório.

### Execução em computadores com pouca memória

Opcionalmente, no PowerShell, limite os recursos utilizados
pelas JVMs iniciadas pelo Maven Wrapper:

```powershell
$env:JDK_JAVA_OPTIONS = "-Xmx512m -XX:TieredStopAtLevel=1 -XX:ActiveProcessorCount=2"
.\mvnw.cmd quarkus:dev
```

Essa configuração é opcional e deve ser ajustada conforme
os recursos disponíveis no computador.
