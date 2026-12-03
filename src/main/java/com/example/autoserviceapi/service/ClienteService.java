package com.example.autoserviceapi.service;

import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.dto.cliente.AtualizarClienteRequest;
import com.example.autoserviceapi.dto.cliente.ClienteResponse;
import com.example.autoserviceapi.dto.cliente.CriarClienteRequest;
import com.example.autoserviceapi.exception.DocumentoDuplicadoException;
import com.example.autoserviceapi.exception.ClienteNaoEncontradoException;
import com.example.autoserviceapi.repository.ClienteRepository;
import com.example.autoserviceapi.exception.DocumentoInvalidoException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public ClienteResponse cadastrar(CriarClienteRequest request){
        String nome = request.nome().strip();
        TipoDocumento tipoDocumento = request.tipoDocumento();
        String documento = normalizarDocumento(tipoDocumento, request.documento());

        validarDigitosVerificadores(tipoDocumento, documento);

        if (clienteRepository.existsByDocumento(documento)) {
            throw new DocumentoDuplicadoException("Já existe um cadastro com esse documento.");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setTipoDocumento(tipoDocumento);
        cliente.setDocumento(documento);

        Cliente clienteSalvo =  salvarCliente(cliente);

        return ClienteResponse.fromEntity(clienteSalvo);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return clienteRepository.findByIdAndAtivoTrue(id)
                .map(ClienteResponse::fromEntity)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAllByAtivoTrueOrderByIdAsc().stream()
                .map(ClienteResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ClienteResponse atualizar(Long id, AtualizarClienteRequest request) {
        Cliente cliente = clienteRepository.findOneById(id)
                .filter(Cliente::isAtivo)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
        cliente.setNome(request.nome().strip());
        return ClienteResponse.fromEntity(cliente);
    }

    @Transactional
    public void desativar(Long id) {
        Cliente cliente = clienteRepository.findOneById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException(id));
        cliente.desativar();
    }

    Cliente buscarAtivoPorDocumentoParaAlteracao(TipoDocumento tipo, String documento) {
        String normalizado = normalizarDocumento(tipo, documento);
        validarDigitosVerificadores(tipo, normalizado);
        return clienteRepository.findByTipoDocumentoAndDocumentoAndAtivoTrue(tipo, normalizado)
                .orElseThrow(() -> new ClienteNaoEncontradoException(
                        "Cliente ativo não encontrado para o documento informado."));
    }

    private Cliente salvarCliente(Cliente cliente) {
        try {
            return clienteRepository.saveAndFlush(cliente);
        } catch (DataIntegrityViolationException erro) {
            Throwable causa = erro.getCause();

            while (causa != null) {
                if (causa instanceof ConstraintViolationException violacao
                        && "uq_cliente_documento".equals(violacao.getConstraintName())) {
                    throw new DocumentoDuplicadoException(
                            "Já existe um cadastro com esse documento.");
                }
                causa = causa.getCause();
            }

            throw erro;
        }
    }

    private String normalizarDocumento(TipoDocumento tipo, String documento) {
        String valor = documento.strip();

        boolean formatoValido = switch (tipo) {
            case CPF -> valor.matches("[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2}");
            case CNPJ -> valor.matches(
                    "[A-Za-z0-9]{12}[0-9]{2}"
                            + "|[A-Za-z0-9]{2}\\.[A-Za-z0-9]{3}\\.[A-Za-z0-9]{3}/[A-Za-z0-9]{4}-[0-9]{2}"
            );
        };

        if (!formatoValido) {
            throw new DocumentoInvalidoException("Formato inválido para " + tipo + ".");
        }

        return valor.replace(".", "")
                .replace("/", "")
                .replace("-", "")
                .toUpperCase(Locale.ROOT);
    }

    private void validarDigitosVerificadores(TipoDocumento tipo, String documento) {
        boolean todosIguais = documento.chars()
                .allMatch(caractere -> caractere == documento.charAt(0));

        boolean valido = !todosIguais && switch (tipo) {
            case CPF -> calcularDigitoCpf(documento, 9) == documento.charAt(9) - '0'
                    && calcularDigitoCpf(documento, 10) == documento.charAt(10) - '0';
            case CNPJ -> calcularDigitoCnpj(documento, 12) == documento.charAt(12) - '0'
                    && calcularDigitoCnpj(documento, 13) == documento.charAt(13) - '0';
        };

        if (!valido) {
            throw new DocumentoInvalidoException("Dígitos verificadores inválidos para " + tipo + ".");
        }
    }

    private int calcularDigitoCpf(String documento, int quantidade) {
        int soma = 0;

        for (int i = 0; i < quantidade; i++) {
            int valor = documento.charAt(i) - '0';
            int peso = quantidade + 1 - i;
            soma += valor * peso;
        }

        return digitoModulo11(soma);
    }

    private int calcularDigitoCnpj(String documento, int quantidade) {
        int soma = 0;

        for (int i = quantidade - 1; i >= 0; i--) {
            int valor = documento.charAt(i) - '0';
            int peso = 2 + (quantidade - 1 - i) % 8;
            soma += valor * peso;
        }

        return digitoModulo11(soma);
    }

    private int digitoModulo11(int soma) {
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
