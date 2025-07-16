# Relacionamento e CRUD para todas as classes do sistema PetCare
Este repositório se refere a 2° etapa do desenvolvimento do projeto PetCare, expandindo a estrutura inicial criada pelo Grupo 1. A implementação engloba os relacionamentos entre todas as classes do modelo e os respectivos endpoints CRUD).

## Relacionamentos Implementados
As entidades foram modeladas com base nas regras de negócio do sistema, utilizando anotações JPA para refletir os relacionamentos no banco de dados PostgreSQL:<br>
Tutor ↔ Pet → Um-para-Muitos <br>
Pet ↔ Atendimento → Um-para-Muitos <br>
Pet ↔ Vacina, Medicamento, Cirurgia → Um-para-Muitos <br>
Veterinário ↔ Atendimento → Um-para-Muitos <br>
Todos os relacionamentos foram testados e verificados via Postman e pgAdmin. <br>

## Endpoints CRUD
Para cada entidade do projeto, foram desenvolvidos endpoints RESTful com as seguintes operações: <br>
GET /entidade – Listagem completa <br>
GET /entidade/{id} – Busca por ID <br>
POST /entidade – Cadastro de novo registro <br>
PUT /entidade/{id} – Atualização de registro existente <br>
DELETE /entidade/{id} – Exclusão <br>
As entidades cobertas: 
- Tutor
- Pet
- Atendimento
- Veterinário
- Vacina
- Medicamento
- Cirurgia

## Como testar

### 1. Clone o Repositório

```bash
git clone https://github.com/IFRN/semin-rios-framework-spring-boot-2o-bimestre-tema2-relacionamento-crud-todas-classes.git
cd petcare/petcare
```

### 2. Configurar o Banco de Dados

No PGAdmin (Postgres), crie um banco chamado `petcare`.  
Depois, abra o arquivo `src/main/resources/application.properties` e edite com suas configurações:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/petcare
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### 3. Rode o Projeto

#### No Windows (com Maven Wrapper):

```bash
.\mvnw spring-boot:run
```

#### No Linux/macOS:

```bash
./mvnw spring-boot:run
```

Caso esteja usando Maven instalado no sistema, use:

```bash
mvn spring-boot:run
```

### 4. Acesse o Swagger

Com o projeto rodando, abra no navegador:

```
http://localhost:8080/swagger-ui/index.html
```

Lá você pode testar todos os endpoints da API de forma interativa.

## Membros da equipe
<table style>
  <tr>
    <td align="center"><a href="https://github.com/namariaa">
        <img style="border-radius: 50%;" src="https://avatars.githubusercontent.com/namariaa" width="100px;" alt="Bolsista 2"/>
        <br />
        <a href="https://github.com/namariaa"><b>Ana Maria</b></a>
    </td>
  </tr>
  <tr>
    <td align="center"><a href="https://github.com/rielps">
        <img style="border-radius: 50%;" src="https://avatars.githubusercontent.com/u/170769111?v=4" width="100px;" alt="Jesrriel Moura"/>
        <br />
        <a href="https://github.com/rielps"><b>Jesrriel Moura</b></a>
    </td>
    <td align="center"><a href="https://github.com/luuiizf">
        <img style="border-radius: 50%;" src="https://avatars.githubusercontent.com/u/97256376?v=4" width="100px;" alt="Luiz Fernando"/>
        <br />
        <a href="https://github.com/luuiizf"><b>Luiz Fernando</b></a>
    </td>
    <td align="center"><a href="https://github.com/luiizr">
        <img style="border-radius: 50%;" src="https://avatars.githubusercontent.com/u/164033637?v=4" width="100px;" alt="Luiz Roberto"/>
        <br />
        <a href="https://github.com/luiizr"><b>Luiz Roberto</b></a>
    </td>
  </tr>

</table>

