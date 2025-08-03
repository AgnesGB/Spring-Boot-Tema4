# Tutorial: Sistema de Usuários para Clínica Veterinária

Este tutorial mostra como implementar um sistema completo de usuários para a clínica veterinária, permitindo que veterinários tenham acesso completo ao sistema.

## 📁 Estrutura de Arquivos

```
src/main/java/com/clinicavet/petcare/
├── model/
│   ├── Usuario.java (já criado)
│   ├── TipoUsuario.java (criar)
│   └── Veterinario.java (já existe - atualizar)
├── repository/
│   └── UsuarioRepository.java (criar)
├── service/
│   └── UsuarioService.java (criar)
└── controller/
    └── UsuarioController.java (criar)
```

## 🚀 Passo a Passo

### 1. Criar o Enum TipoUsuario

**Arquivo:** `src/main/java/com/clinicavet/petcare/model/TipoUsuario.java`

```java
package com.clinicavet.petcare.model;

public enum TipoUsuario {
    VETERINARIO("Veterinário"),
    ADMIN("Administrador"),
    RECEPCIONISTA("Recepcionista");

    private final String descricao;

    TipoUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
```

### 2. Verificar a Entidade Usuario

A entidade `Usuario.java` já está criada corretamente. Ela contém:
- ID, email, senha, nome
- Tipo de usuário (enum)
- Data de criação e status ativo
- Relacionamento com Veterinario

### 3. Atualizar a Entidade Veterinario

A entidade `Veterinario.java` já foi atualizada com o relacionamento `@OneToOne(mappedBy = "veterinario")`.

### 4. Criar o Repository

**Arquivo:** `src/main/java/com/clinicavet/petcare/repository/UsuarioRepository.java`

```java
package com.clinicavet.petcare.repository;

import com.clinicavet.petcare.model.Usuario;
import com.clinicavet.petcare.model.TipoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByEmail(String email);
    
    Optional<Usuario> findByEmailAndSenha(String email, String senha);
    
    List<Usuario> findByTipo(TipoUsuario tipo);
    
    List<Usuario> findByAtivoTrue();
    
    boolean existsByEmail(String email);
}
```

### 5. Criar o Service

**Arquivo:** `src/main/java/com/clinicavet/petcare/service/UsuarioService.java`

```java
package com.clinicavet.petcare.service;

import com.clinicavet.petcare.model.Usuario;
import com.clinicavet.petcare.model.TipoUsuario;
import com.clinicavet.petcare.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario salvar(Usuario usuario) {
        // Verificar se email já existe
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("Email já está em uso");
        }
        
        // Aqui você pode adicionar criptografia da senha
        // usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        
        return usuarioRepository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> listarAtivos() {
        return usuarioRepository.findByAtivoTrue();
    }

    public List<Usuario> listarPorTipo(TipoUsuario tipo) {
        return usuarioRepository.findByTipo(tipo);
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario login(String email, String senha) {
        return usuarioRepository.findByEmailAndSenha(email, senha)
                .filter(Usuario::getAtivo)
                .orElseThrow(() -> new RuntimeException("Credenciais inválidas ou usuário inativo"));
    }

    public Usuario atualizar(Long id, Usuario usuario) {
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        // Verificar se o novo email já existe (se foi alterado)
        if (!existente.getEmail().equals(usuario.getEmail()) && 
            usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("Email já está em uso");
        }
        
        existente.setNome(usuario.getNome());
        existente.setEmail(usuario.getEmail());
        existente.setTipo(usuario.getTipo());
        existente.setVeterinario(usuario.getVeterinario());
        
        // Só atualizar senha se foi fornecida
        if (usuario.getSenha() != null && !usuario.getSenha().isEmpty()) {
            existente.setSenha(usuario.getSenha());
        }
        
        return usuarioRepository.save(existente);
    }

    public void desativar(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }

    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }
}
```

### 6. Criar o Controller

**Arquivo:** `src/main/java/com/clinicavet/petcare/controller/UsuarioController.java`

```java
package com.clinicavet.petcare.controller;

import com.clinicavet.petcare.model.Usuario;
import com.clinicavet.petcare.model.TipoUsuario;
import com.clinicavet.petcare.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<Usuario> salvar(@RequestBody Usuario usuario) {
        return ResponseEntity.ok(usuarioService.salvar(usuario));
    }

    @PostMapping("/login")
    public ResponseEntity<Usuario> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String senha = credentials.get("senha");
        
        try {
            Usuario usuario = usuarioService.login(email, senha);
            return ResponseEntity.ok(usuario);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<Usuario>> listarAtivos() {
        return ResponseEntity.ok(usuarioService.listarAtivos());
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<Usuario>> listarPorTipo(@PathVariable TipoUsuario tipo) {
        return ResponseEntity.ok(usuarioService.listarPorTipo(tipo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Usuario> buscarPorEmail(@PathVariable String email) {
        return usuarioService.buscarPorEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> atualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        try {
            return ResponseEntity.ok(usuarioService.atualizar(id, usuario));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        usuarioService.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        usuarioService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
```

## 🧪 Como Testar

### 1. Criar um Usuário Veterinário

**POST** `http://localhost:8080/api/usuarios`

```json
{
    "email": "vet@petcare.com",
    "senha": "123456",
    "nome": "Dr. João Silva",
    "tipo": "VETERINARIO",
    "veterinario": {
        "id": 1
    }
}
```

### 2. Fazer Login

**POST** `http://localhost:8080/api/usuarios/login`

```json
{
    "email": "vet@petcare.com",
    "senha": "123456"
}
```

### 3. Listar Todos os Usuários

**GET** `http://localhost:8080/api/usuarios`

### 4. Listar Apenas Veterinários

**GET** `http://localhost:8080/api/usuarios/tipo/VETERINARIO`

### 5. Buscar Usuário por ID

**GET** `http://localhost:8080/api/usuarios/1`

### 6. Atualizar Usuário

**PUT** `http://localhost:8080/api/usuarios/1`

```json
{
    "nome": "Dr. João Silva Santos",
    "email": "joao.santos@petcare.com",
    "tipo": "VETERINARIO"
}
```

### 7. Desativar Usuário

**PUT** `http://localhost:8080/api/usuarios/1/desativar`

## 📋 Funcionalidades Implementadas

- ✅ **Cadastro de usuários** com diferentes tipos (Veterinário, Admin, Recepcionista)
- ✅ **Sistema de login** simples
- ✅ **Relacionamento** entre usuário e veterinário
- ✅ **Validação** de email único
- ✅ **Status ativo/inativo** para usuários
- ✅ **CRUD completo** (Create, Read, Update, Delete)
- ✅ **Filtros** por tipo de usuário e status
- ✅ **API RESTful** com endpoints organizados

## 🔐 Melhorias de Segurança (Opcional)

Para implementar em produção, considere adicionar:

1. **Criptografia de senha** com BCrypt
2. **JWT Tokens** para autenticação
3. **Autorização** baseada em roles
4. **Validação** de dados de entrada
5. **Rate limiting** para login

## 🗄️ Banco de Dados

O sistema criará automaticamente as seguintes tabelas:
- `usuario` (id, email, senha, nome, tipo, data_criacao, ativo, veterinario_id)
- A tabela `veterinario` existente será relacionada

## ⚡ Executar o Projeto

1. Certifique-se que o banco H2 está configurado
2. Execute `mvn spring-boot:run`
3. Acesse `http://localhost:8080/h2-console` para ver o banco
4. Use Postman ou similar para testar as APIs

---

**Pronto!** Agora você tem um sistema completo de usuários onde veterinários podem ter