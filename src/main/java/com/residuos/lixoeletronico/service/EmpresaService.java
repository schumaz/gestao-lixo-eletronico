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
        Usuario usuario = (usuarioId != null && usuarioRepository != null)
                ? usuarioRepository.findById(usuarioId).orElse(null)
                : null;

        String nomeNorm = normalizarTexto(filtroNome);
        String enderecoNorm = normalizarTexto(filtroEndereco);

        return empresaRepository.findAll()
                .stream()
                .filter(emp -> nomeNorm.isEmpty() || normalizarTexto(emp.getNome()).contains(nomeNorm))
                .filter(emp -> correspondeEnderecoEmpresa(emp, enderecoNorm))
                .map(emp -> calcularProximidadeEmpresa(emp, usuario))
                .sorted(Comparator
                        .comparingInt(EmpresaRanqueada::prioridade)
                        .thenComparing(EmpresaRanqueada::distanciaOrdenacao)
                        .thenComparing(r -> normalizarTexto(r.response().nome())))
                .map(EmpresaRanqueada::response)
                .toList();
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

    private EmpresaRanqueada calcularProximidadeEmpresa(Empresa emp, Usuario usuario) {
        Endereco endEmp = emp.getEndereco();
        String cidadeEmp = lerCampoTexto(endEmp, "getCidade");
        String ufEmp = !lerCampoTexto(endEmp, "getUf").isBlank()
                ? lerCampoTexto(endEmp, "getUf")
                : lerCampoTexto(endEmp, "getEstado");

        if (usuario == null) {
            String etiqueta = !cidadeEmp.isBlank()
                    ? cidadeEmp + (!ufEmp.isBlank() ? " - " + ufEmp : "")
                    : "Ponto Autorizado";
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, null, etiqueta),
                    4,
                    Double.MAX_VALUE
            );
        }

        Object origemEndereco = lerObjetoCampo(usuario, "getEndereco");
        if (origemEndereco == null) {
            origemEndereco = usuario;
        }

        Double latUser = lerCampoDouble(origemEndereco, "getLatitude");
        Double lonUser = lerCampoDouble(origemEndereco, "getLongitude");
        Double latEmp = lerCampoDouble(endEmp, "getLatitude");
        Double lonEmp = lerCampoDouble(endEmp, "getLongitude");

        if (latUser != null && lonUser != null && latEmp != null && lonEmp != null) {
            double km = calcularDistanciaHaversineKm(latUser, lonUser, latEmp, lonEmp);
            String etiqueta = String.format(Locale.forLanguageTag("pt-BR"), "Aprox. %.1f km", km);
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, km, etiqueta),
                    0,
                    km
            );
        }

        String cepUser = lerCampoTexto(origemEndereco, "getCep").replaceAll("\\D", "");
        String cepEmp = lerCampoTexto(endEmp, "getCep").replaceAll("\\D", "");
        if (!cepUser.isEmpty() && cepUser.equals(cepEmp)) {
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, 0.5, "Mesmo CEP"),
                    1,
                    0.5
            );
        }

        String cidadeUserNorm = normalizarTexto(lerCampoTexto(origemEndereco, "getCidade"));
        String cidadeEmpNorm = normalizarTexto(cidadeEmp);
        String bairroUserNorm = normalizarTexto(lerCampoTexto(origemEndereco, "getBairro"));
        String bairroEmpNorm = normalizarTexto(lerCampoTexto(endEmp, "getBairro"));

        if (!cidadeUserNorm.isEmpty() && cidadeUserNorm.equals(cidadeEmpNorm)) {
            if (!bairroUserNorm.isEmpty() && bairroUserNorm.equals(bairroEmpNorm)) {
                return new EmpresaRanqueada(
                        EmpresaProximaResponse.fromEntity(emp, 1.5, "Mesmo bairro"),
                        2,
                        1.5
                );
            }
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, 5.0, "Mesma cidade"),
                    3,
                    5.0
            );
        }

        String ufUserNorm = normalizarTexto(!lerCampoTexto(origemEndereco, "getUf").isBlank()
                ? lerCampoTexto(origemEndereco, "getUf")
                : lerCampoTexto(origemEndereco, "getEstado"));
        String ufEmpNorm = normalizarTexto(ufEmp);

        if (!ufUserNorm.isEmpty() && ufUserNorm.equals(ufEmpNorm)) {
            String etiqueta = !cidadeEmp.isBlank() ? cidadeEmp + " - " + ufEmp : ufEmp;
            return new EmpresaRanqueada(
                    EmpresaProximaResponse.fromEntity(emp, 50.0, etiqueta),
                    4,
                    50.0
            );
        }

        String local = !cidadeEmp.isBlank() ? cidadeEmp : "Ponto Autorizado";
        return new EmpresaRanqueada(
                EmpresaProximaResponse.fromEntity(emp, null, local),
                5,
                Double.MAX_VALUE
        );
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

    private record EmpresaRanqueada(
            EmpresaProximaResponse response,
            int prioridade,
            double distanciaOrdenacao
    ) {}
}