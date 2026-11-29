package com.residuos.lixoeletronico.service;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.residuos.lixoeletronico.dto.empresa.BuscaEmpresasResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaCreateRequest;
import com.residuos.lixoeletronico.dto.empresa.EmpresaProximaResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaResponse;
import com.residuos.lixoeletronico.model.Contato;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Endereco;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class EmpresaServiceTest {

    @Mock
    private EmpresaRepository repository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private EmpresaService service;

    @BeforeEach
    void setUp() {
        if (service == null) {
            service = new EmpresaService(repository, usuarioRepository);
        }
    }

    @Test
    @DisplayName("Deve criar nova empresa com sucesso quando e-mail não existir")
    void deveCriarEmpresaComSucesso() {
        EmpresaCreateRequest request = criarRequestBasico("Eco Nova", "nova@eco.com", "senha123");

        when(repository.existsByEmailIgnoreCase("nova@eco.com")).thenReturn(false);
        when(repository.save(any(Empresa.class))).thenAnswer(invocation -> {
            Empresa e = invocation.getArgument(0);
            e.setId(10L);
            return e;
        });

        EmpresaResponse response = service.criarEmpresa(request);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals("Eco Nova", response.nome());
        assertEquals("nova@eco.com", response.email());
        verify(repository, times(1)).save(any(Empresa.class));
    }

    @Test
    @DisplayName("Deve lançar 409 Conflict ao tentar cadastrar empresa com e-mail já existente")
    void deveLancarConflictQuandoEmailJaExiste() {
        EmpresaCreateRequest request = criarRequestBasico("Eco Duplicada", "jaexiste@eco.com", "senha123");

        when(repository.existsByEmailIgnoreCase("jaexiste@eco.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.criarEmpresa(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(repository, never()).save(any(Empresa.class));
    }

    @Test
    @DisplayName("Deve buscar perfil por ID com sucesso")
    void deveBuscarPerfilPorIdComSucesso() {
        Empresa empresa = criarEmpresa(1L, "Codel Reciclagem", "codel123", "contato@codel.com");
        when(repository.findPerfilById(1L)).thenReturn(Optional.of(empresa));

        EmpresaResponse response = service.buscarPerfilPorId(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Codel Reciclagem", response.nome());
    }

    @Test
    @DisplayName("Deve lançar 404 Not Found quando ID da empresa não existir")
    void deveLancarNotFoundQuandoIdNaoExiste() {
        when(repository.findPerfilById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.buscarPerfilPorId(999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("Deve autenticar empresa com sucesso com credenciais válidas")
    void deveAutenticarComSucesso() {
        Empresa empresa = criarEmpresa(1L, "Empresa Modelo", "senhaCorreta", "usuario@modelo.com");
        when(repository.findByEmail("usuario@modelo.com")).thenReturn(Optional.of(empresa));
        when(repository.findPerfilById(1L)).thenReturn(Optional.of(empresa));

        EmpresaResponse response = service.autenticar("usuario@modelo.com", "senhaCorreta");

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("usuario@modelo.com", response.email());
    }

    @Test
    @DisplayName("Deve autenticar com sucesso usando o alias 'admin@admin' mapeando para 'admin@admin.com'")
    void deveAutenticarComAliasAdmin() {
        Empresa admin = criarEmpresa(2L, "Eco Admin", "admin", "admin@admin.com");
        when(repository.findByEmail("admin@admin.com")).thenReturn(Optional.of(admin));
        when(repository.findPerfilById(2L)).thenReturn(Optional.of(admin));

        EmpresaResponse response = service.autenticar("admin@admin", "admin");

        assertNotNull(response);
        assertEquals(2L, response.id());
        assertEquals("admin@admin.com", response.email());
    }

    @Test
    @DisplayName("Deve lançar 401 Unauthorized quando o e-mail não existir")
    void deveLancarUnauthorizedQuandoEmailNaoExiste() {
        when(repository.findByEmail("inexistente@email.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.autenticar("inexistente@email.com", "qualquerSenha"));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    @DisplayName("Deve lançar 401 Unauthorized quando a senha estiver incorreta")
    void deveLancarUnauthorizedQuandoSenhaIncorreta() {
        Empresa empresa = criarEmpresa(1L, "Empresa", "senhaCerta", "user@email.com");
        when(repository.findByEmail("user@email.com")).thenReturn(Optional.of(empresa));
        when(repository.findPerfilById(1L)).thenReturn(Optional.of(empresa));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.autenticar("user@email.com", "senhaErrada"));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    @DisplayName("Deve ordenar empresas por distância Haversine quando GPS válido estiver disponível")
    void deveOrdenarPorDistanciaHaversine() {
        Usuario usuario = criarUsuario(1L, "Gianluca",
                criarEndereco("Rua A", "100", "Santa Mônica", "Uberlândia", "MG", "38408-100", -18.9186, -48.2772));

        Empresa empDistante = criarEmpresa(1L, "EcoPonto Distante", "123", "distante@eco.com");
        empDistante.setEndereco(criarEndereco("Av. B", "500", "Centro", "Uberlândia", "MG", "38400-000", -18.9500, -48.3200));

        Empresa empProxima = criarEmpresa(2L, "CODEL Próxima", "123", "proxima@codel.com");
        empProxima.setEndereco(criarEndereco("Av. C", "200", "Santa Mônica", "Uberlândia", "MG", "38408-100", -18.9195, -48.2780));

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(repository.findAll()).thenReturn(List.of(empDistante, empProxima));

        List<EmpresaProximaResponse> resultado = service.filtrarEOrdenarEmpresas(1L, null, null);

        assertEquals(2, resultado.size());
        assertEquals("CODEL Próxima", resultado.get(0).nome());
        assertEquals("EcoPonto Distante", resultado.get(1).nome());
        assertTrue(resultado.get(0).distanciaKm() < resultado.get(1).distanciaKm());
        assertTrue(resultado.get(0).etiquetaProximidade().startsWith("Aprox."));
    }

    @Test
    @DisplayName("Deve ordenar por hierarquia de endereço (CEP > Bairro > Cidade > UF) quando não houver GPS")
    void deveOrdenarPorHierarquiaDeEnderecoSemGps() {
        Usuario usuario = criarUsuario(1L, "Gianluca",
                criarEndereco("Rua São Francisco", "1300", "Santa Mônica", "Uberlândia", "MG", "38408-150", null, null));

        Empresa empOutraCidade = criarEmpresa(1L, "Eco Araguari", "123", "a@eco.com");
        empOutraCidade.setEndereco(criarEndereco("Rua 1", "10", "Centro", "Araguari", "MG", "38440-000", null, null));

        Empresa empMesmaCidade = criarEmpresa(2L, "Eco Centro", "123", "b@eco.com");
        empMesmaCidade.setEndereco(criarEndereco("Rua 2", "20", "Centro", "Uberlândia", "MG", "38400-100", null, null));

        Empresa empMesmoBairro = criarEmpresa(3L, "Eco Santa Mônica", "123", "c@eco.com");
        empMesmoBairro.setEndereco(criarEndereco("Rua 3", "30", "Santa Mônica", "Uberlândia", "MG", "38408-999", null, null));

        Empresa empMesmoCep = criarEmpresa(4L, "Eco Mesmo CEP", "123", "d@eco.com");
        empMesmoCep.setEndereco(criarEndereco("Rua São Francisco", "1310", "Santa Mônica", "Uberlândia", "MG", "38408-150", null, null));

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(repository.findAll()).thenReturn(List.of(empOutraCidade, empMesmaCidade, empMesmoBairro, empMesmoCep));

        List<EmpresaProximaResponse> resultado = service.filtrarEOrdenarEmpresas(1L, null, null);

        assertEquals(
                List.of("Eco Mesmo CEP", "Eco Santa Mônica", "Eco Centro", "Eco Araguari"),
                resultado.stream().map(EmpresaProximaResponse::nome).toList()
        );
        assertEquals("Mesmo CEP", resultado.get(0).etiquetaProximidade());
        assertEquals("Mesmo bairro", resultado.get(1).etiquetaProximidade());
        assertEquals("Mesma cidade", resultado.get(2).etiquetaProximidade());
    }

    @Test
    @DisplayName("Deve filtrar por nome e por endereço ignorando acentos e formatação de CEP")
    void deveFiltrarPorNomeEEndereco() {
        Empresa codel = criarEmpresa(1L, "CODEL Reciclagem", "123", "codel@eco.com");
        codel.setEndereco(criarEndereco("Av. João Naves", "2200", "Santa Maria", "Uberlândia", "MG", "38408-100", null, null));

        Empresa ecoCentro = criarEmpresa(2L, "EcoPonto Central", "123", "centro@eco.com");
        ecoCentro.setEndereco(criarEndereco("Rua das Flores", "50", "Centro", "Uberlândia", "MG", "38400-000", null, null));

        when(repository.findAll()).thenReturn(List.of(codel, ecoCentro));

        List<EmpresaProximaResponse> porNome = service.filtrarEOrdenarEmpresas(null, "codel", null);
        assertEquals(1, porNome.size());
        assertEquals("CODEL Reciclagem", porNome.get(0).nome());

        List<EmpresaProximaResponse> porCep = service.filtrarEOrdenarEmpresas(null, null, "38408100");
        assertEquals(1, porCep.size());
        assertEquals("CODEL Reciclagem", porCep.get(0).nome());
    }

    @Test
    @DisplayName("Deve retornar diagnóstico de localização indisponível e tratar empresa sem endereço")
    void deveTratarErroDeLocalizacaoEEmpresaSemEndereco() {
        Usuario usuarioSemEndereco = criarUsuario(5L, "Sem Endereço", null);
        Empresa empSemEndereco = criarEmpresa(9L, "Ponto Sem Endereço", "123", "sem@eco.com");
        empSemEndereco.setEndereco(null);

        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(usuarioSemEndereco));
        when(repository.findAll()).thenReturn(List.of(empSemEndereco));

        BuscaEmpresasResponse busca = service.buscarEmpresasComStatus(5L, null, null);

        assertFalse(busca.localizacaoUsuarioDisponivel());
        assertNotNull(busca.avisoLocalizacao());
        assertEquals(1L, busca.totalCadastradas());
        assertEquals(1, busca.empresas().size());
        assertFalse(busca.empresas().get(0).localizacaoDisponivel());
        assertEquals("Localização não informada", busca.empresas().get(0).etiquetaProximidade());
        assertEquals("Endereço não cadastrado", busca.empresas().get(0).enderecoCompleto());
        assertNull(busca.empresas().get(0).distanciaKm());
    }

    private Empresa criarEmpresa(Long id, String nome, String senha, String email) {
        Empresa emp = new Empresa(id, nome, senha, email);
        emp.setCnpj("12345678000199");
        Contato contato = new Contato();
        chamarSetterSeExistir(contato, "setTelefone", "3432390000");
        chamarSetterSeExistir(contato, "setWhatsapp", "34999990000");
        emp.setContato(contato);
        emp.setTotalKgDescartado(new BigDecimal("150.0"));
        return emp;
    }

    private Usuario criarUsuario(Long id, String nome, Endereco endereco) {
        Usuario usuario = new Usuario();
        definirCampo(usuario, "id", id);
        usuario.setNome(nome);
        usuario.setEmail("usuario@teste.com");
        usuario.setEndereco(endereco);
        return usuario;
    }

    private Endereco criarEndereco(
            String logradouro,
            String numero,
            String bairro,
            String cidade,
            String uf,
            String cep,
            Double lat,
            Double lon
    ) {
        Endereco end = new Endereco();
        end.setLogradouro(logradouro);
        end.setNumero(numero);
        end.setBairro(bairro);
        end.setCidade(cidade);
        end.setUf(uf);
        end.setCep(cep);
        definirCampo(end, "latitude", lat);
        definirCampo(end, "longitude", lon);
        return end;
    }

    private EmpresaCreateRequest criarRequestBasico(String nome, String email, String senha) {
        for (Constructor<?> ctor : EmpresaCreateRequest.class.getConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            try {
                if (params.length == 5) {
                    return (EmpresaCreateRequest) ctor.newInstance(nome, email, senha, null, null);
                }
                Object[] args = new Object[params.length];
                if (params.length >= 1) args[0] = nome;
                if (params.length >= 2) args[1] = email;
                if (params.length >= 3) args[2] = senha;
                if (params.length >= 4 && params[3] == String.class) args[3] = "12345678000199";
                return (EmpresaCreateRequest) ctor.newInstance(args);
            } catch (Exception ignored) {
            }
        }
        throw new IllegalStateException("Construtor de EmpresaCreateRequest não encontrado");
    }

    private void chamarSetterSeExistir(Object alvo, String nomeMetodo, String valor) {
        if (alvo == null) return;
        try {
            Method m = alvo.getClass().getMethod(nomeMetodo, String.class);
            m.invoke(alvo, valor);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void definirCampo(Object alvo, String nomeCampo, Object valor) {
        if (alvo == null) return;
        Class<?> atual = alvo.getClass();
        while (atual != null) {
            try {
                Field f = atual.getDeclaredField(nomeCampo);
                f.setAccessible(true);
                f.set(alvo, valor);
                return;
            } catch (NoSuchFieldException e) {
                atual = atual.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }
}