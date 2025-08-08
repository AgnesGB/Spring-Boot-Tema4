# Trabalho Prático: arquitetura de perfis e autenticação

## 🎯 Objetivo da atividade

O objetivo deste trabalho prático é evoluir a arquitetura do sistema PetCare para suportar múltiplos tipos de perfis de usuário de forma escalável. Você irá **refatorar o modelo de dados atual** para uma solução mais robusta usando **Herança JPA** e, em seguida, implementar a funcionalidade que permite a um **Tutor** (cliente) se registrar no sistema com suas próprias credenciais.

## 📚 Contexto e desafio técnico

A implementação atual do sistema possui um forte acoplamento entre as entidades `Usuario` e `Veterinario`, o que impede que outros tipos de atores, como um `Tutor`, também tenham contas de acesso ao sistema.

O desafio é desacoplar essa estrutura. A solução profissional para este problema é criar uma entidade base abstrata (`Perfil`) e fazer com que `Veterinario` e `Tutor` a estendam. O `Usuario` passará a se relacionar com esta entidade `Perfil` genérica, tornando o sistema flexível para novos tipos de perfis no futuro.

-----

## 📦 Requisitos da implementação

Você deverá:

1.  **Corrigir o modelo de dados** para estabelecer o relacionamento bidirecional entre `Tutor` e `Pet`.
2.  **Criar uma Superclasse Abstrata** (`Perfil.java`) para o modelo de perfis, utilizando a estratégia de herança correta.
3.  **Refatorar os Modelos** `Veterinario` e `Tutor` para herdarem da nova superclasse.
4.  **Refatorar o Modelo `Usuario`** para que ele se relacione com a entidade `Perfil` genérica em vez de diretamente com `Veterinario`.
5.  **Criar um DTO (Data Transfer Object)** para desacoplar os dados de entrada do registro de `Tutor` do modelo de domínio.
6.  **Implementar a Lógica de Serviço** para registrar um `Tutor` e seu `Usuario` associado de forma transacional e segura.
7.  **Expor a nova funcionalidade** através de um novo endpoint REST para registro de tutores.

-----

## ▶️ Passo a passo

### Parte 1: Correção do modelo de dados

Antes de iniciar a refatoração, é necessário corrigir o modelo de dados para que um `Tutor` possa ter uma lista de `Pets` e um `Pet` saiba a qual `Tutor` ele pertence.

  * **Em `Tutor.java`**: adicione o relacionamento para que um tutor tenha **muitos** pets.
  * **Em `Pet.java`**: adicione o relacionamento para que um pet pertença a **um** tutor.
  * **Atenção**: Lembre-se de gerenciar o problema de recursão infinita na serialização JSON usando as anotações apropriadas (ex: `@JsonManagedReference` e `@JsonBackReference` ou `@JsonIgnoreProperties`).

### Parte 2: Refatoração da arquitetura de perfis

1.  **Crie a Superclasse `Perfil.java`**:

      * Deve ser uma classe **abstrata**.
      * Deve conter apenas o campo `id` com a estratégia de geração de valor.
      * Utilize a estratégia de herança **`InheritanceType.JOINED`**.

2.  **Refatore `Veterinario.java` e `Tutor.java`**:

      * Ambas as classes devem **herdar (extends) de `Perfil`**.
      * O campo `id` e suas anotações (`@Id`, `@GeneratedValue`) devem ser removidos dessas classes, pois agora são herdados da superclasse.

3.  **Refatore `Usuario.java`**:

      * Remova o relacionamento `@OneToOne` existente com `Veterinario`.
      * Adicione um novo relacionamento `@OneToOne` com a superclasse `Perfil`. A coluna de junção no banco deverá se chamar `perfil_id`.

### Parte 3: Implementação do fluxo de registro do `Tutor`

1.  **Crie o DTO `RegistroTutorDTO.java`**:

      * Crie este DTO em um novo pacote `com.clinicavet.petcare.dto`.
      * Ele deve conter os campos necessários para o registro: `nome`, `contato`, `email` e `senha` do tutor.

2.  **Implemente a lógica no `TutorService`**:

      * Crie um novo método público, como `registrarTutor`, que recebe o `RegistroTutorDTO` como parâmetro.
      * O método deve ser **transacional (`@Transactional`)** para garantir a consistência dos dados.
      * **Lógica**: dentro do método, você deve primeiro criar e salvar a entidade `Tutor`. Em seguida, criar e salvar a entidade `Usuario`, associando a ela o `Perfil` do tutor que acabou de ser salvo.

3.  **Crie o Endpoint no `TutorController`**:

      * Adicione um novo método para lidar com requisições `POST` em uma rota como `/api/tutores/registrar`.
      * Este método deve receber o `RegistroTutorDTO` no corpo da requisição (`@RequestBody`).
      * Ele deve chamar o novo método do `TutorService` e retornar uma resposta com o status `201 Created` e os dados do tutor recém-criado.

-----

## 🧪 Como testar

1.  Execute a aplicação e acesse a documentação do Swagger UI.
2.  Encontre o novo endpoint `POST /api/tutores/registrar`.
3.  Use o endpoint para enviar um corpo JSON com os dados de um novo tutor, como no exemplo abaixo:
    ```json
    {
      "nome": "Juliana Paes",
      "contato": "11987654321",
      "email": "juliana.paes@example.com",
      "senha": "senhaSuperSegura"
    }
    ```
4.  **Verifique a Resposta**: Você deve receber um status `201 Created` e os dados do novo `Tutor`.
5.  **Verifique o Banco de Dados**: Use uma ferramenta como o pgAdmin para confirmar se os registros foram criados corretamente nas tabelas `perfil`, `tutor` e `usuario`, com os IDs devidamente relacionados.
