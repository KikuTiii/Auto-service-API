package com.example.autoserviceapi.application.usecase;

import com.example.autoserviceapi.application.port.in.cliente.CadastrarClienteCommand;
import com.example.autoserviceapi.application.port.in.cliente.CadastrarClienteUseCase;
import com.example.autoserviceapi.application.port.in.cliente.ClienteCadastrado;
import com.example.autoserviceapi.application.port.out.cliente.ClienteCadastroPort;
import com.example.autoserviceapi.domain.Cliente;
import com.example.autoserviceapi.domain.enums.TipoDocumento;
import com.example.autoserviceapi.exception.DocumentoDuplicadoException;
import com.example.autoserviceapi.exception.DocumentoInvalidoException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class CadastrarClienteUseCaseImpl implements CadastrarClienteUseCase {

    private final ClienteCadastroPort clienteCadastroPort;

    public CadastrarClienteUseCaseImpl(ClienteCadastroPort clienteCadastroPort) {
        this.clienteCadastroPort = clienteCadastroPort;
    }

    @Override
    public ClienteCadastrado cadastrar(CadastrarClienteCommand command) {
        String nome = command.nome().strip();
        TipoDocumento tipoDocumento = command.tipoDocumento();
        String documento = normalizarDocumento(tipoDocumento, command.documento());

        validarDigitosVerificadores(tipoDocumento, documento);

        if (clienteCadastroPort.existePorDocumento(documento)) {
            throw new DocumentoDuplicadoException("Já existe um cadastro com esse documento.");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setTipoDocumento(tipoDocumento);
        cliente.setDocumento(documento);

        Cliente clienteSalvo = clienteCadastroPort.salvarCliente(cliente);

        return new ClienteCadastrado(
                clienteSalvo.getId(),
                clienteSalvo.getNome(),
                clienteSalvo.getTipoDocumento()
        );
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
