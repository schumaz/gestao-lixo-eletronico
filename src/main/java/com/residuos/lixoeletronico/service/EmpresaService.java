package com.residuos.lixoeletronico.service;

import java.lang.reflect.Method;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.residuos.lixoeletronico.dto.empresa.BuscaEmpresasResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaCreateRequest;
import com.residuos.lixoeletronico.dto.empresa.EmpresaMapper;
import com.residuos.lixoeletronico.dto.empresa.EmpresaProximaResponse;
import com.residuos.lixoeletronico.dto.empresa.EmpresaResponse;
import com.residuos.lixoeletronico.model.Empresa;
import com.residuos.lixoeletronico.model.Endereco;
import com.residuos.lixoeletronico.model.Usuario;
import com.residuos.lixoeletronico.repository.EmpresaRepository;
import com.residuos.lixoeletronico.repository.UsuarioRepository;

@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public EmpresaService(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository) {
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public EmpresaService(EmpresaRepository empresaRepository) {
        this(empresaRepository, null);
    }

    @Transactional
    public EmpresaResponse criarEmpresa(EmpresaCreateRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase(Locale.ROOT);

        boolean emailEmUsuario = usuarioRepository != null
                && usuarioRepository.existsByEmailIgnoreCase(emailNormalizado);

        if (empresaRepository.existsByEmailIgnoreCase(emailNormalizado) || emailEmUsuario) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está cadastrado no sistema."
            );
        }

        Empresa empresa = EmpresaMapper.toEntity(request);
        empresa.setEmail(emailNormalizado);

        if (empresa.getCnpj() != null && !empresa.getCnpj().isBlank()) {
            empresa.setCnpj(empresa.getCnpj().replaceAll("\\D", ""));
        }

        Empresa empresaSalva = empresaRepository.save(empresa);
        return EmpresaMapper.toResponse(empresaSalva);
    }

    @Transactional(readOnly = true)
    public EmpresaResponse autenticar(String email, String senha) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "E-mail e senha são obrigatórios."
            );
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        if ("admin@admin".equals(emailNormalizado)) {
            emailNormalizado = "admin@admin.com";
        }

        Empresa empresa = empresaRepository.findByEmailIgnoreCase(emailNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha inválidos."
                ));

        if (!empresa.getSenha().equals(senha)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos."
            );
        }

        return EmpresaMapper.toResponse(empresa);
    }

    @Transactional(readOnly = true)
    public Empresa buscarEntidadePorId(Long id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Empresa não encontrada com o ID: " + id
                ));
    }

    @Transactional(readOnly = true)
    public EmpresaResponse buscarPerfilPorId(Long id) {
        return EmpresaMapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<EmpresaResponse> listarTodas() {
        return empresaRepository.findAll()
                .stream()
                .map(EmpresaMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmpresaProximaResponse> filtrarEOrdenarEmpresas(
            Long usuarioId,
            String filtroNome,
            String filtroEndereco
    ) {
        return buscarEmpresasComStatus(usuarioId, filtroNome, filtroEndereco).empresas();
    }

    @Transactional(readOnly = true)
    public BuscaEmpresasResponse buscarEmpresasComStatus(
            Long usuarioId,
            String filtroNome,
            String filtroEndereco
    ) {
        Usuario usuario = (usuarioId != null && usuarioRepository != null)
                ? usuarioRepository.findById(usuarioId).orElse(null)
                : null;

        DiagnosticoLocalizacaoUsuario diagUsuario = diagnosticarLocalizacaoUsuario(usuarioId, usuario);

        String nomeNorm = normalizarTexto(filtroNome);
        String enderecoNorm = normalizarTexto(filtroEndereco);

        List<Empresa> todasEmpresas = empresaRepository.findAll();
        long totalCadastradas = todasEmpresas.size();

        List<EmpresaProximaResponse> filtradas = todasEmpresas.stream()
                .filter(emp -> nomeNorm.isEmpty() || normalizarTexto(emp.getNome()).contains(nomeNorm))
                .filter(emp -> correspondeEnderecoEmpresa(emp, enderecoNorm))
                .map(emp -> calcularProximidadeEmpresa(emp, diagUsuario))
                .sorted(Comparator
                        .comparingInt(EmpresaRanqueada::prioridade)
                        .thenComparing(EmpresaRanqueada::distanciaOrdenacao)
                        .thenComparing(r -> normalizarTexto(r.response().nome())))
                .map(EmpresaRanqueada::response)
                .toList();

        return new BuscaEmpresasResponse(
                filtradas,
                diagUsuario.disponivel(),
                diagUsuario.aviso(),
                totalCadastradas
        );
    }

    private DiagnosticoLocalizacaoUsuario diagnosticarLocalizacaoUsuario(Long usuarioId, Usuario usuario) {
        if (usuarioId == null) {
            return new DiagnosticoLocalizacaoUsuario(
                    false,
                    "Localização não identificada — exibindo pontos cadastrados no sistema.",
                    null, null, "", "", "", ""
            );
        }

        if (usuario == null) {
            return new DiagnosticoLocalizacaoUsuario(
                    false,
                    "Não foi possível obter os dados de localização da sua conta.",
                    null, null, "", "", "", ""
            );
        }

        Object origemEndereco = lerObjetoCampo(usuario, "getEndereco");
        if (origemEndereco == null) {
            origemEndereco = usuario;
        }

        Double lat = lerCampoDouble(origemEndereco, "getLatitude");
        Double lon = lerCampoDouble(origemEndereco, "getLongitude");
        boolean gpsValido = coordenadasValidas(lat, lon);

        String cep = lerCampoTexto(origemEndereco, "getCep").replaceAll("\\D", "");
        String bairro = normalizarTexto(lerCampoTexto(origemEndereco, "getBairro"));
        String cidade = normalizarTexto(lerCampoTexto(origemEndereco, "getCidade"));
        String uf = normalizarTexto(primeiroNaoVazio(
                lerCampoTexto(origemEndereco, "getUf"),
                lerCampoTexto(origemEndereco, "getEstado")
        ));

        boolean temEnderecoTextual = !cep.isEmpty() || !cidade.isEmpty() || !uf.isEmpty();

        if (!gpsValido && !temEnderecoTextual) {
            boolean temCoordenadaInvalida = (lat != null || lon != null);
            String aviso = temCoordenadaInvalida
                    ? "Coordenadas da sua localização são inválidas — exibindo pontos em ordem alfabética."
                    : "Seu endereço não está cadastrado — exibindo pontos em ordem alfabética.";
            return new DiagnosticoLocalizacaoUsuario(false, aviso, null, null, "", "", "", "");
        }

        return new DiagnosticoLocalizacaoUsuario(
                true,
                null,
                gpsValido ? lat : null,
                gpsValido ? lon : null,
                cep,
                bairro,
                cidade,
                uf
        );
    }

    private boolean correspondeEnderecoEmpresa(Empresa emp, String enderecoNorm) {
        if (enderecoNorm.isEmpty()) return true;

        Endereco end = emp.getEndereco();
        if (end == null) return false;

        String cep = lerCampoTexto(end, "getCep");
        String enderecoCompleto = normalizarTexto(String.join(" ",
                lerCampoTexto(end, "getLogradouro"),
                lerCampoTexto(end, "getNumero"),
                lerCampoTexto(end, "getBairro"),
                lerCampoTexto(end, "getCidade"),
                lerCampoTexto(end, "getUf"),
                lerCampoTexto(end, "getEstado"),
                cep
        ));

        String cepNumericoEmpresa = cep.replaceAll("\\D", "");
        String cepNumericoFiltro = enderecoNorm.replaceAll("\\D", "");

        return enderecoCompleto.contains(enderecoNorm)
                || (!cepNumericoFiltro.isEmpty() && cepNumericoEmpresa.contains(cepNumericoFiltro));
    }

    private EmpresaRanqueada calcularProximidadeEmpresa(
            Empresa emp,
            DiagnosticoLocalizacaoUsuario diagUsuario
    ) {
        Endereco endEmp = emp.getEndereco();
        if (endEmp == null) {
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, null, "Localização não informada", false),
                    6,
                    Double.MAX_VALUE
            );
        }

        String cidadeEmp = lerCampoTexto(endEmp, "getCidade");
        String ufEmp = primeiroNaoVazio(
                lerCampoTexto(endEmp, "getUf"),
                lerCampoTexto(endEmp, "getEstado")
        );
        String bairroEmp = lerCampoTexto(endEmp, "getBairro");
        String cepEmp = lerCampoTexto(endEmp, "getCep").replaceAll("\\D", "");
        Double latEmp = lerCampoDouble(endEmp, "getLatitude");
        Double lonEmp = lerCampoDouble(endEmp, "getLongitude");
        boolean gpsEmpValido = coordenadasValidas(latEmp, lonEmp);

        boolean empresaTemAlgumaLocalizacao = gpsEmpValido
                || !cepEmp.isEmpty()
                || !cidadeEmp.isBlank()
                || !ufEmp.isBlank()
                || !lerCampoTexto(endEmp, "getLogradouro").isBlank();

        if (!empresaTemAlgumaLocalizacao) {
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, null, "Localização não informada", false),
                    6,
                    Double.MAX_VALUE
            );
        }

        if (!diagUsuario.disponivel()) {
            String etiqueta = !cidadeEmp.isBlank()
                    ? cidadeEmp + (!ufEmp.isBlank() ? " - " + ufEmp : "")
                    : "Ponto Autorizado";
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, null, etiqueta, true),
                    4,
                    Double.MAX_VALUE
            );
        }

        if (diagUsuario.latitude() != null && diagUsuario.longitude() != null && gpsEmpValido) {
            double km = calcularDistanciaHaversineKm(
                    diagUsuario.latitude(),
                    diagUsuario.longitude(),
                    latEmp,
                    lonEmp
            );
            String etiqueta = String.format(Locale.forLanguageTag("pt-BR"), "Aprox. %.1f km", km);
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, km, etiqueta, true),
                    0,
                    km
            );
        }

        if (!diagUsuario.cep().isEmpty() && diagUsuario.cep().equals(cepEmp)) {
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, 0.5, "Mesmo CEP", true),
                    1,
                    0.5
            );
        }

        String cidadeEmpNorm = normalizarTexto(cidadeEmp);
        String bairroEmpNorm = normalizarTexto(bairroEmp);

        if (!diagUsuario.cidade().isEmpty() && diagUsuario.cidade().equals(cidadeEmpNorm)) {
            if (!diagUsuario.bairro().isEmpty() && diagUsuario.bairro().equals(bairroEmpNorm)) {
                return new EmpresaRanqueada(
                        EmpresaProximaResponse.fromEntity(emp, 1.5, "Mesmo bairro", true),
                        2,
                        1.5
                );
            }
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, 5.0, "Mesma cidade", true),
                    3,
                    5.0
            );
        }

        String ufEmpNorm = normalizarTexto(ufEmp);
        if (!diagUsuario.uf().isEmpty() && diagUsuario.uf().equals(ufEmpNorm)) {
            String etiqueta = !cidadeEmp.isBlank() ? cidadeEmp + " - " + ufEmp : ufEmp;
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, 50.0, etiqueta, true),
                    4,
                    50.0
            );
        }

        String local = !cidadeEmp.isBlank()
                ? cidadeEmp + (!ufEmp.isBlank() ? " - " + ufEmp : "")
                : "Ponto Autorizado";
        return new EmpresaRanqueada(
                EmpresaProximaResponse.fromEntity(emp, null, local, true),
                5,
                Double.MAX_VALUE
        );
    }

    private boolean coordenadasValidas(Double lat, Double lon) {
        if (lat == null || lon == null) return false;
        if (!Double.isFinite(lat) || !Double.isFinite(lon)) return false;
        if (lat == 0.0 && lon == 0.0) return false;
        return lat >= -90.0 && lat <= 90.0 && lon >= -180.0 && lon <= 180.0;
    }

    private double calcularDistanciaHaversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double raioTerraKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(raioTerraKm * c * 10.0) / 10.0;
    }

    private String primeiroNaoVazio(String primeiro, String segundo) {
        return !primeiro.isBlank() ? primeiro : segundo;
    }

    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT);
    }

    private String lerCampoTexto(Object alvo, String getter) {
        Object val = lerObjetoCampo(alvo, getter);
        return val != null ? val.toString().trim() : "";
    }

    private Double lerCampoDouble(Object alvo, String getter) {
        Object val = lerObjetoCampo(alvo, getter);
        return val instanceof Number n ? n.doubleValue() : null;
    }

    private Object lerObjetoCampo(Object alvo, String getter) {
        if (alvo == null) return null;
        try {
            Method m = alvo.getClass().getMethod(getter);
            return m.invoke(alvo);
        } catch (Exception e) {
            return null;
        }
    }

    private record DiagnosticoLocalizacaoUsuario(
            boolean disponivel,
            String aviso,
            Double latitude,
            Double longitude,
            String cep,
            String bairro,
            String cidade,
            String uf
    ) {}

    private record EmpresaRanqueada(
            EmpresaProximaResponse response,
            int prioridade,
            double distanciaOrdenacao
    ) {}
}