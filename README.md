# Véu de Vinil — Trabalho Final

API REST (administracao e e-commerce de vinil) feita em Quarkus + Hibernate/Panache + PostgreSQL.
O código segue o diagrama de classes do projeto.

## Como rodar

### Com Docker (recomendado — só precisa do Docker)

```
docker compose up --build
```

Sobe o PostgreSQL, o Keycloak (com o realm `veu-de-vinil` importado), o Mailpit e a API. Na primeira vez demora alguns minutos (baixa imagens e compila).
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/q/swagger-ui
- Keycloak Admin Console: http://localhost:8180 (`admin` / `admin`)

O banco é populado com `src/main/resources/import.sql` (usuário admin: `admin@veudevinil.com` / `123456`; cliente: `cliente@exemplo.com` / `123456`). Para parar sem apagar dados: `docker compose down`. **Não use `docker compose down -v`: pode apagar os volumes do PostgreSQL e do Keycloak.**

### Sem Docker para a API (modo desenvolvimento)

Requisitos: JDK 25 e Docker.

1. `docker compose up -d db keycloak mailpit` (PostgreSQL na porta 5433 e Keycloak na porta 8180)
2. `./mvnw quarkus:dev`

## UML → código

| UML | Código |
|---|---|
| `Vinil` (titulo, anoLancamento, preco, descricao, codigoBarras, status) | `model/Vinil` (herança `JOINED`) |
| `StatusVinil`, `CorDisco`, `TipoArtista` | enums em `model/` (gravados como texto) |
| `Vinil 1 *-- 1 InformacaoFisicaVinil` (composição, sem id) | `@Embeddable InformacaoFisicaVinil`, `@Embedded` em `Vinil` |
| `Vinil 1 *-- 0..* Musica` (composição) | `@OneToMany(cascade = ALL, orphanRemoval = true)` |
| `Vinil 0..* -- 0..* Cantor` | `@ManyToMany`, tabela `vinil_cantor` |
| `EstiloMusical 1 o-- 0..* Vinil` | `@ManyToOne` em `Vinil` |
| `Usuario 1 -- 0..* Vinil` | `@ManyToOne` em `Vinil` (usuário que cadastrou) |
| `VersaoEspecialVinil` (tipoEdicao, itemExtra) herda de `Vinil` | `model/VersaoEspecialVinil`, tabela `versao_especial_vinil` |
| `Cliente` (sem relacionamentos) | `model/Cliente` |
| `adicionarVinil() / atualizarVinil() / excluirVinil()` | `VinilService.create / update / delete` |

Observações:
- A senha do `Usuario` é guardada como hash PBKDF2 (`util/SenhaUtil`) e nunca é devolvida nas respostas.
- Como agora `Vinil` possui `estoque`, a disponibilidade combina `estoque` e `status` (`DISPONIVEL`, `INDISPONIVEL`, `ESGOTADO`).

## Endpoints

- `/ecommerce/vinis` (público) — `GET` (opcional `?titulo=Pop`) e `GET /{id}` (detalhes). Ambos consultam vinis com status `DISPONIVEL` e estoque positivo. O detalhe retorna `VinilDetalheEcommerceResponseDTO`, com músicas, informações físicas e dados da edição especial; retorna HTTP 404 quando o ID não está disponível no catálogo.

- `/auth` — `POST /login/admin`, `POST /login/cliente`, `POST /refresh`, `GET /me` (JWT)
- `/vinis` (`@RolesAllowed("ADMIN")`) — `GET`, `GET /{id}`, `GET /search?titulo=`, `GET /cantor/{id}`, `GET /estilo/{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`
- `/vinis/versoes-especiais` (`@RolesAllowed("ADMIN")`) — `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`
- `/musicas` (`@RolesAllowed("ADMIN")`) — todos os métodos, inclusive `GET /vinil/{idVinil}`.
- `/cantores`, `/estilos-musicais` (`@RolesAllowed("ADMIN")`) — todos os métodos.
- `/usuarios`, `/clientes` (`@RolesAllowed("ADMIN")`) — CRUD administrativo

## Teste manual da vitrine

Com a API rodando, acesse `http://localhost:8080/ecommerce/vinis` e copie o ID de um vinil retornado. Acesse `http://localhost:8080/ecommerce/vinis/{id}` substituindo `{id}` pelo ID escolhido (HTTP 200). Consulte também um ID inexistente para verificar o HTTP 404. Não é necessário JWT nessas duas consultas.

## Exemplos (JSON)

`POST /vinis`
```json
{
  "titulo": "Virgin", "anoLancamento": 2025, "preco": 179.90,
  "descricao": "Edicao padrao", "codigoBarras": "5054197123456",
  "status": "DISPONIVEL", "estoque": 10, "idEstiloMusical": 1, "idUsuario": 1,
  "idsCantores": [2],
  "informacaoFisica": { "albumDuplo": false, "corDisco": "PRETO", "possuiEncarte": true, "possuiPoster": false, "gramatura": "180g", "tamanho": "12 polegadas" }
}
```

`POST /vinis/versoes-especiais` — mesmos campos acima, mais:
```json
{ "tipoEdicao": "Deluxe", "itemExtra": "Poster exclusivo" }
```

`POST /cantores`
```json
{ "nome": "Sabrina Carpenter", "tipo": "SOLO", "pais": "Estados Unidos" }
```

`POST /usuarios` (a senha é obrigatória na criação; no `PUT` usa-se `UsuarioUpdateDTO` sem senha)
```json
{ "nome": "Maria", "email": "maria@veudevinil.com", "senha": "123456", "cargo": "Gerente", "perfil": "ADMIN", "ativo": true }
```

`POST /musicas`
```json
{ "titulo": "Guess", "faixa": 3, "duracao": 150, "idVinil": 1 }
```
(`duracao` em segundos)

## Testes unitários (Trabalho A1)

Os testes ficam em `src/test/java` e usam JUnit 5 com Mockito para isolar os recursos dos serviços e do banco de dados. Foram incluídos testes para todos os recursos REST: `CantorResource`, `ClienteResource`, `EstiloMusicalResource`, `MusicaResource`, `UsuarioResource`, `VinilResource`, `VersaoEspecialVinilResource` e `HomeResource`.

No Windows, com o JDK 25 instalado, execute na pasta `vinil-main`:

```powershell
.\mvnw.cmd test
```

Os testes verificam os códigos HTTP retornados, os dados de resposta, as chamadas aos serviços e alguns fluxos de erro dos recursos.

### Lista de desejos (etapa 3)

Faça login em `POST /auth/login/cliente` e utilize o `accessToken` no header
`Authorization: Bearer <token>`. O login vincula o usuário local ao subject do Keycloak.
As três rotas são exclusivas do perfil CLIENTE; não recebem ID de cliente.

| Método | Rota | Resposta |
|---|---|---|
| GET | `/cliente/lista-desejos` | 200, lista de DTOs da vitrine (ou `[]`) |
| POST | `/cliente/lista-desejos/{idVinil}` | 204, adiciona vinil disponível com estoque; 404 se não disponível |
| DELETE | `/cliente/lista-desejos/{idVinil}` | 204, remove da própria lista |

Adicionar ou remover repetidamente é idempotente. Vinis já favoritos permanecem
visíveis na lista mesmo se ficarem sem estoque. Sem token válido: 401;
perfil incorreto ou cliente sem vínculo ativo: 403. ID não positivo: 400.
Para validar, use dois clientes distintos e verifique que as listas são independentes.
Os testes unitários não substituem a validação HTTP com Keycloak e PostgreSQL.

### Endereços do cliente (etapa 4)

`GET /cliente/enderecos` — requer JWT de CLIENTE no header `Authorization: Bearer <token>`.
O cliente é identificado pelo subject do token, sem parâmetro de ID de cliente.
Retorna HTTP 200 com uma lista de `EnderecoResponseDTO`, endereço principal primeiro,
ou `[]` caso não existam endereços. Sem token válido: 401; perfil incorreto ou
cliente sem vínculo ativo: 403. Não cria, altera ou exclui endereços.
Para testar, faça login em `/auth/login/cliente`, consulte a rota com o token
retornado e repita com outro cliente. Compare os endereços de cada conta.
Teste também sem token e com token de ADMIN. Os testes unitários não substituem
os testes HTTP com PostgreSQL e Keycloak ativos.

### Compra de vinis (etapa 5)

`POST /pedidos` — somente CLIENTE autenticado com `Authorization: Bearer <token>`.
Consulte `/cliente/enderecos` e `/ecommerce/vinis` para obter IDs reais.
Exemplo de corpo JSON (substitua os IDs pelos resultados das consultas):

```json
{
  "idEnderecoEntrega": 1,
  "formaPagamento": "PIX",
  "valorTotal": 319.80,
  "itens": [{ "idVinil": 1, "quantidade": 2 }]
}
```

HTTP 201 retorna `PedidoResponseDTO` com ID, data, total, status, endereço e itens.
O cliente é identificado pelo JWT; o endereço deve pertencer a ele. Os preços são
obtidos do banco. Informe o valor total esperado (319.80 corresponde a duas unidades de brat ao preco inicial; e apenas um exemplo; calcule usando os precos atuais). O servidor recalcula e compara com `BigDecimal.compareTo`; divergencia retorna 409 antes de alterar estoque ou persistir o pedido. Itens repetidos são agrupados, o estoque é bloqueado por ID em
ordem crescente e o pedido, seus itens e o estoque são gravados em uma transação.
Estoque zerado muda o status do vinil para ESGOTADO. O status inicial do pedido é
AGUARDANDO_PAGAMENTO; não há integração com gateway nem confirmação real de pagamento.

Erros: 400 (corpo ou quantidade inválida), 401 (sem token válido), 403 (perfil
incorreto ou cliente sem vínculo ativo), 404 (vinil ou endereço próprio inexistente),
409 (estoque insuficiente, vinil indisponível ou valor total divergente).

Teste manual: consulte o estoque, faça uma compra, confira o total e o novo estoque.
Tente comprar mais unidades que as disponíveis e comprar usando um endereço de
outro cliente. Em ambos os casos nenhum pedido deve ser gravado nem estoque alterado.
Teste duas compras simultâneas que disputam a última unidade: apenas uma deve ter
sucesso. 


### Histórico de compras (etapa 6)

`GET /pedidos/historico` — requer JWT de CLIENTE (`Authorization: Bearer <token>`).
Retorna HTTP 200 com lista de `PedidoResponseDTO`, do pedido mais recente ao mais antigo
(data decrescente e ID decrescente em caso de empate), ou `[]` se não houver pedidos.
Inclui data, total, status, forma de pagamento, endereço e itens com título, quantidade,
preço unitário registrado na compra e subtotal. Inclui pedidos aguardando pagamento.
Não recebe ID de cliente: a consulta utiliza exclusivamente o cliente vinculado ao subject
do JWT. Sem token válido: 401; perfil incorreto ou vínculo inativo: 403.

Teste manual: faça uma compra com cliente A e consulte o histórico; confira os itens,
valores e status. Faça login como cliente B e confirme que o pedido de A não aparece.
Repita sem token e com token de ADMIN. A consulta não modifica pedidos nem estoque.
Os títulos e endereços são referências atuais, não cópias históricas imutáveis.

### Meu perfil (etapa 7)

`GET /cliente/me` consulta os dados pessoais do cliente autenticado.
`PUT /cliente/me` substitui os dados pessoais editaveis e retorna HTTP 200 com
`ClienteEcommerceResponseDTO`. Ambos exigem JWT de CLIENTE (`Authorization: Bearer <token>`)
e identificam o cliente exclusivamente pelo subject do token, sem ID no pedido.

Exemplo de PUT:

```json
{
  "nome": "Maria Silva",
  "email": "maria@example.com",
  "cpf": "52998224725",
  "telefone": "63999999999",
  "dataNascimento": "2000-01-01"
}
```

Nome e email sao obrigatorios. CPF, telefone e data de nascimento sao opcionais;
campos opcionais omitidos ou nulos sao removidos (PUT, nao PATCH). CPF formatado
ou nao e aceito e armazenado somente com digitos; a validacao verifica o formato e os digitos verificadores. Cadastro completo exige CPF valido, telefone, data de nascimento e endereco. Perfil, cargo, ativo, senha, IDs e enderecos
nao sao editaveis por esta rota. Nome e email alterados sao enviados ao Keycloak
pelo vinculo existente; solicite um novo login para obter claims atualizadas.
Sem token valido: 401; perfil incorreto ou vinculo inativo: 403; corpo invalido:
400; CPF/email ja em uso: 409. Uma falha do Keycloak aborta a transacao local.
A chamada remota e a transacao PostgreSQL nao constituem uma transacao distribuida;
uma falha no commit apos sucesso remoto pode exigir reconciliacao manual.

Teste manual: consulte seu perfil, edite nome/telefone, consulte novamente; tente
um CPF/email de outra conta e confirme que os dados nao mudaram. Teste uma alteracao
de email e novo login, sem token e com token ADMIN. Verifique que enviar campos
como perfil ou idUsuario nunca altera a conta de terceiros nem as permissoes.

### Alteracao de senha do cliente (JWT)

`PUT /cliente/me/senha` — role CLIENTE, Authorization: Bearer TOKEN.

```json
{"senhaAtual":"antiga123","novaSenha":"nova123"}
```

Retorna 204 sem corpo. Senha atual incorreta: 401; nova senha invalida ou igual: 400.
O cliente e identificado pelo subject do JWT. A senha atual e verificada no Keycloak,
e a nova senha e armazenada como hash PBKDF2 no PostgreSQL e atualizada no Keycloak.
Uma falha do Keycloak provoca rollback local; nao existe transacao distribuida,
portanto falha de commit apos sucesso externo pode exigir reconciliacao.
Tokens ja emitidos nao sao explicitamente revogados por este endpoint.

### Recuperacao de senha (etapa 9)

Rotas publicas, sem JWT (o codigo recebido por email comprova acesso a caixa postal).
`POST /auth/esqueci-senha`:

```json
{"email":"cliente@exemplo.com"}
```

Retorna 202 com mensagem generica, inclusive para email inexistente, conta inativa
ou falha de envio. O codigo aleatorio de 256 bits e enviado somente por email;
o banco guarda SHA-256 do codigo e um hash do estado da conta. Validade de 15
minutos (UTC), uso unico; nova emissao invalida anteriores. Ha um intervalo minimo
de um minuto entre emissoes validas para a mesma conta. Mudancas de email, senha,
perfil ou vinculo Keycloak invalidam o codigo anterior. A recuperacao funciona
para contas ativas (ADMIN e CLIENTE). Contas iniciais sem ID Keycloak local sao
vinculadas por busca exata do email no realm configurado.

`POST /auth/redefinir-senha`:

```json
{"token":"SUBSTITUA_PELO_CODIGO_RECEBIDO_POR_EMAIL","novaSenha":"nova123"}
```

204: sucesso; 400: codigo inexistente, expirado, utilizado ou senha invalida;
503: falha de comunicacao com Keycloak. A nova senha e armazenada como PBKDF2
no PostgreSQL e atualizada no Keycloak; bloqueios pessimistas evitam consumir o
mesmo codigo duas vezes. Falha externa provoca rollback local, mas nao ha
transacao distribuida nem revogacao explicita de JWTs existentes.

**Demonstracao local:** `docker compose up --build` sobe tambem o Mailpit.
Acesse http://localhost:8025 apos solicitar recuperacao; abra a mensagem
enderecada ao usuario e copie o codigo. Envie a segunda requisicao pelo Swagger
(http://localhost:8080/q/swagger-ui). Teste login com a nova senha, login com a
senha antiga e tentativa de reutilizar o codigo. Para execucao local via Maven,
suba `docker compose up -d db keycloak mailpit` e execute `mvnw.cmd quarkus:dev`.
Nao ha entrega para caixas de email externas com Mailpit; ele captura mensagens
somente para desenvolvimento. Para SMTP real, configure QUARKUS_MAILER_HOST,
QUARKUS_MAILER_PORT, QUARKUS_MAILER_FROM, QUARKUS_MAILER_USERNAME,
QUARKUS_MAILER_PASSWORD e TLS/STARTTLS conforme o provedor. Nao versione segredos.
Documentacao: https://quarkus.io/guides/mailer-reference/ . Use HTTPS, SMTP seguro,
limitacao adicional por IP, monitoramento e limpeza periodica de tokens em producao.
A resposta uniforme reduz enumeracao de contas, mas nao elimina diferencas de tempo.
O Mailpit deve permanecer restrito a ambiente de desenvolvimento.

## Etapa 10 - Cadastro de clientes do e-commerce

Os CRUDs administrativos continuam restritos a ADMIN. Os dois endpoints publicos de cadastro criam exclusivamente CLIENTE, sem aceitar perfil, cargo, status, senha em hash ou ID informado pelo visitante. A senha enviada e armazenada como hash PBKDF2 no banco e configurada no Keycloak. As respostas nao incluem senha nem hash.

### Cadastro simples (publico)

`POST /ecommerce/cadastro/simples` - HTTP 201

```json
{"nome":"Cliente Exemplo", "email":"novo@example.com", "senha":"senha123"}
```

Cria Usuario e Cliente com cadastroCompleto=false, sem endereco. Em seguida, o cliente pode fazer login em `POST /auth/login/cliente`.

### Cadastro completo (publico)

`POST /ecommerce/cadastro/completo` - HTTP 201

```json
{
  "nome": "Cliente Exemplo",
  "email": "completo@example.com",
  "senha": "senha123",
  "cpf": "529.982.247-25",
  "telefone": "63999999999",
  "dataNascimento": "2000-01-01",
  "endereco": {
    "cep": "77000-000",
    "logradouro": "Rua Exemplo",
    "numero": "10",
    "bairro": "Centro",
    "cidade": "Palmas",
    "estado": "TO"
  }
}
```

Use dados ficticios de teste. CPF e normalizado e validado pelos digitos verificadores (nao comprova titularidade); telefone deve conter 10 ou 11 digitos. O primeiro endereco e sempre principal. Email e normalizado em minusculas e consultado sem diferenca de caixa. Cadastro completo registra Usuario, Cliente e Endereco no PostgreSQL.

### Complementar cadastro simples (JWT)

`PUT /ecommerce/cadastro/complementar` - HTTP 200. Envie `Authorization: Bearer <accessToken>` obtido no login de cliente. O corpo contem apenas `cpf`, `telefone`, `dataNascimento` e `endereco`, com o mesmo formato acima. Identifica o cliente pelo JWT; nao recebe ID da conta. Disponivel apenas para clientes sem endereco cadastrado. Apos concluir, consulte `GET /cliente/enderecos` e use o ID retornado para criar um pedido.

### Erros e integracao

- 400: dados invalidos (incluindo CPF invalido); 409: email ou CPF previamente cadastrado ou tentativa de complementar conta com endereco existente; 401/403: JWT ausente ou perfil incorreto na complementacao; 503: indisponibilidade ou falha de provisionamento no Keycloak.
- As restricoes unicas do banco continuam protegendo contra duplicidade simultanea; falhas de persistencia concorrentes podem ter resposta generica de erro.
- A criacao local ocorre em transacao; se a transacao reverter apos criar a conta externa, tenta-se excluir a conta do Keycloak. A atribuicao da role tambem deve ser confirmada pelo Keycloak antes de retornar sucesso. Nao ha transacao distribuida; falhas de rede durante a compensacao podem exigir conciliacao administrativa.
- Novas contas nao sao marcadas automaticamente como email verificado no Keycloak. A verificacao de titularidade por email nao foi implementada; o realm de demonstracao permite login sem essa verificacao. Nao exponha o ambiente de demonstracao publicamente.
- Testes unitarios de cadastro estao em CadastroEcommerceResourceTest e CadastroEcommerceServiceTest. Execute `mvnw.cmd test` com Java 25 e teste os endpoints em ambiente Docker com PostgreSQL e Keycloak.


## Etapa 12 — correcoes da auditoria

- Docker publica portas apenas em 127.0.0.1, persiste Keycloak e PostgreSQL e fixa o emissor JWT em `http://localhost:8180/realms/veu-de-vinil`. O backend usa a rede interna para o backchannel. Validar descoberta OIDC e login no Docker.
- Credenciais e client secret do realm sao exemplos locais, **nao destinados a producao**. Variaveis `KC_ADMIN_USER`, `KC_ADMIN_PASSWORD` e `POSTGRES_PASSWORD` permitem configurar a inicializacao; alteracoes de variaveis nao rotacionam senhas de volumes ja existentes. Para API fora do Docker, ajustar `QUARKUS_DATASOURCE_PASSWORD` tambem.
- Realm importado somente na criacao inicial. Se ja houver dados da etapa 10, nao apague volumes sem backup: revisar o vinculo `usuario.keycloak_id` com os IDs reais do realm e as roles existentes. O login pela API vincula contas legadas sem ID. O seed novo usa IDs estaveis e CPF de exemplo valido; dados antigos nao sao sobrescritos.
- Cadastro completo exige CPF valido, telefone, nascimento e endereco. CPF de exemplo no cadastro completo deve ser diferente do CPF ja utilizado pelo seed. Se o cliente tiver endereco mas dados incompletos, editar pelo endpoint `/cliente/me`.
- CRUDs de vinil normal e especial usam o mesmo bloqueio de linha do fluxo de compras. O status indisponivel continua permitido com ou sem estoque. Edicao de estoque via PUT e um ajuste absoluto pelo administrador, nao um incremento.
- O Mockito usa javaagent via Surefire; executar `mvnw.cmd test` no Java 25. Compilacao completa e testes de integracao ainda necessitam do ambiente real.
- Operacoes entre Keycloak e PostgreSQL nao possuem transacao distribuida. Revogacao integral de JWTs antigos, migracao de dados legados e hardening de producao nao fazem parte desta etapa.


## Boas praticas adicionais (etapa 13.2)

- JBoss Logging nos Resources e Services; o filtro de resposta registra o nome da operacao e o status HTTP, sem payload, senhas, tokens, e-mails ou parametros de busca. DEBUG nos Services pode ser habilitado temporariamente para diagnostico. SQL e parametros SQL ficam desabilitados por padrao.
- O `PedidoDTO` agora exige `valorTotal` positivo com ate duas casas decimais. O backend valida, recalcula com os precos atuais e rejeita divergencias com HTTP 409. Nenhum estoque e reduzido antes dessa comparacao.
- `DefaultEntity` usa `@PrePersist`, `@PreUpdate` e `@Version`. Os DTOs administrativos retornam `version`, `dataCriacao` e `dataAtualizacao`. Informe a `version` da consulta anterior no PUT para detectar edicoes desatualizadas; por compatibilidade, o campo e opcional. O Hibernate detecta concorrencia na mesma entidade mesmo sem esse campo. Os bloqueios pessimistas de estoque e credenciais foram preservados.
- As datas refletem eventos do ORM; registros historicos e insercoes diretas via SQL podem ter datas nulas. A versao inicial tem default 0 para permitir a carga SQL e a atualizacao do esquema existente. Antes de iniciar em banco com dados, faca backup; nao use `docker compose down -v`.
- Mappers de erros de negocio, validacao e concorrencia retornam `application/problem+json` (campos `type`, `title`, `status`, `detail`, `instance`, `violations`, quando aplicavel). Respostas do mecanismo OIDC ou do framework antes do Resource podem ter outro formato.
- Teste a compra com o valor certo e com valor alterado, a ausencia do valor, e um PUT com versao antiga. Confira o status HTTP e os logs.
- Apos alteracoes, execute `./mvnw test` ou `.\mvnw.cmd package` no Windows com Java 25.

## Selecao de edicoes, perfil e UF

- `GET /ecommerce/vinis/grupos?titulo=brat`: vitrine agrupada por album original. Cada grupo tem `idVinilBase`, `titulo` e `versoes`. Cada opcao tem ID proprio, titulo, tipo de edicao, preco, estoque, status e `selecionavel`.
- `GET /ecommerce/vinis/{id}/versoes`: lista as opcoes do mesmo album tanto pelo ID original quanto pelo ID de uma edicao especial. O detalhe existente tambem devolve `idVinilBase` e `versoes`. O endpoint de listagem simples anterior continua disponivel.
- Para comprar ou adicionar aos favoritos, use o ID da edicao escolhida, nao necessariamente o ID original. Edicoes esgotadas aparecem como nao selecionaveis; o backend continua validando estoque e valor.
- Como administrador, consulte `GET /vinis/originais` e informe `idVinilBase` no JSON de criacao/edicao em `/vinis/versoes-especiais`. Nao e permitido vincular uma edicao especial a outra edicao especial. O original nao pode ser excluido enquanto houver edicoes vinculadas. Edicoes antigas sem vinculo devem ser relacionadas pelo administrador; a amostra brat e vinculada pelo import.sql sem recriar os registros existentes.
- Logins separados: `POST /auth/login/admin` e `POST /auth/login/cliente`, em grupos distintos no Swagger. Ambos recebem apenas email e senha, e o servidor confere o perfil real. O endpoint generico `POST /auth/login` foi removido. Cadastro publico cria somente CLIENTE.
- Em `POST /ecommerce/cadastro/completo` e `PUT /ecommerce/cadastro/complementar`, selecione `estado` (UF) no parametro de consulta do Swagger. Ao selecionar, omita `endereco.estado` no JSON (ou envie a mesma UF). Para chamadas JSON sem parametro, informe `endereco.estado` como antes. A UF e obrigatoria e validada no backend; valores divergentes sao recusados.
- O Swagger padrao nao carrega enums dinamicamente do banco nem transforma arrays retornados pela API em dropdowns interativos. Os endpoints de versoes e originais fornecem as listas dinamicas para selecao por ID; nao foi desenvolvido frontend.

### Filtros da vitrine

- `GET /ecommerce/vinis/filtros?tipoFiltro=COR`: lista de cores válidas do enum. Para `CANTOR_BANDA` e `GENERO`, retorna os nomes do catálogo disponível no banco.
- `GET /ecommerce/vinis/filtrar?tipoFiltro=COR&valor=VERDE`
- `GET /ecommerce/vinis/filtrar?tipoFiltro=CANTOR_BANDA&valor=Charli%20XCX`
- `GET /ecommerce/vinis/filtrar?tipoFiltro=GENERO&valor=Pop`

O Swagger apresenta `tipoFiltro` como enum (dropdown); o valor é informado separadamente a partir das opções da API. O Swagger padrão não carrega dinamicamente dropdowns a partir de outro endpoint. Os filtros de nome são exatos, ignorando maiúsculas/minúsculas; cores inválidas são rejeitadas, e nomes sem correspondência retornam lista vazia. Os resultados são edições disponíveis com estoque positivo, incluem a cor do disco e preservam o ID do álbum base para consultar as demais versões. A busca por título e a vitrine agrupada continuam disponíveis.

## Separacao dos DTOs do e-commerce

- A vitrine, os filtros e a lista de desejos retornam `VinilEcommerceResponseDTO`; o detalhe usa `VinilDetalheEcommerceResponseDTO`. Nenhum deles retorna entidades JPA ou DTOs dos CRUDs administrativos, inclusive nos objetos aninhados.
- `CantorEcommerceResponseDTO` retorna nome, tipo e pais; `MusicaEcommerceResponseDTO` retorna titulo, faixa e duracao; `InformacaoFisicaEcommerceResponseDTO` retorna as caracteristicas fisicas. IDs internos de artista/faixa, campos de auditoria e dados do funcionario que cadastrou o vinil nao sao expostos. IDs do vinil e das edicoes continuam disponiveis para selecao e compra.
- Cadastro e perfil retornam `ClienteEcommerceResponseDTO`, sem ID interno do usuario, indicador administrativo de ativacao ou datas de auditoria. `version` permanece para o controle de concorrencia do perfil. O acesso ao perfil continua vinculado ao JWT.
- Os DTOs administrativos e respectivos endpoints permanecem inalterados.
- Testes de contrato JSON verificam os campos retornados e a ausencia de metadados administrativos.
- O Compose reproduz a configuracao local ja validada: porta externa 5433, interna 5432 e volume `veudevinil-data-v2`. O volume anterior permanece declarado e nao deve ser apagado. A URL interna da API no Docker continua usando `db:5432`.

## Revisao final de LOGs, permissoes e ambiente

- Todos os sete CRUDs administrativos exigem ADMIN, inclusive consultas. A vitrine publica continua em `/ecommerce/vinis` (listagem, detalhe, filtros e versoes). O filtro administrativo verifica tambem o perfil local ativo associado ao JWT. Para testar: sem token, espere 401; com token CLIENTE, 403; com token ADMIN ativo e vinculado, 200 para uma listagem. Os testes unitarios de anotacoes nao substituem essa verificacao HTTP.
- Logs na camada Resource: DEBUG para consultas, INFO para solicitacoes de escrita/autenticacao e para respostas bem-sucedidas, WARN para HTTP 4xx, ERROR para HTTP 5xx. O filtro de resposta usa exclusivamente o nome da classe/metodo e status HTTP. Nao registra URI, parametros, corpo, headers, senha, token, email, identificador ou valor do pedido. Respostas bloqueadas antes de chegar ao Resource podem nao passar pelo filtro. Para demonstrar DEBUG em PowerShell, use `$env:RESOURCE_LOG_LEVEL = "DEBUG"` antes de iniciar (opcional); os logs INFO ja aparecem normalmente.
- Hibernate: `quarkus.hibernate-orm.schema-management.strategy=update` nos perfis dev/prod. Mantem a estrategia anterior sem a chave descontinuada. `update` e `import.sql` destinam-se ao ambiente academico local, nao a producao real; faca backup antes de atualizar um banco existente.
- PostgreSQL: porta externa configuravel por `POSTGRES_PORT` (padrao 5433); dentro da rede Docker permanece 5432. O volume utilizado continua `veudevinil-data-v2`. Nao apague volumes. O arquivo `.env.example` e apenas um modelo para Compose. A API executada pelo Maven usa a variavel de ambiente do terminal, nao depende do `.env` do Compose. Se mudar a porta, configure a mesma variavel no terminal que inicia a API e ajuste/remova eventual override `QUARKUS_DATASOURCE_JDBC_URL` antigo. Se mudar a senha, lembre que um volume existente nao tem a senha rotacionada automaticamente.
- Windows PowerShell, na pasta que contem `pom.xml` e `mvnw.cmd`:

```powershell
$env:POSTGRES_PORT = "5433"
$env:JDK_JAVA_OPTIONS = "-Xmx512m -XX:TieredStopAtLevel=1 -XX:ActiveProcessorCount=2"
docker compose config --quiet
docker compose ps
.\mvnw.cmd clean package
.\mvnw.cmd quarkus:dev
```

Se os containers ainda nao estiverem ativos, execute `docker compose up -d db`, `docker compose up -d mailpit` e `docker compose up -d keycloak` antes de iniciar a API. Confirme o PostgreSQL healthy e a conclusao da inicializacao do Keycloak. Use http://localhost:8080/q/dev-ui/ e http://localhost:8080/q/swagger-ui/ para a demonstracao. O `.gitignore` exclui logs, builds e arquivos `.env` locais; as credenciais de exemplo ainda presentes no realm e nas configuracoes sao exclusivas do ambiente de demonstracao. Nao publique dados pessoais, tokens, dumps ou segredos reais.
