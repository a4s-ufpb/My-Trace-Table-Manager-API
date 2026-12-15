package com.ufpb.br.apps4society.my_trace_table_manager.service;

import com.ufpb.br.apps4society.my_trace_table_manager.entity.VerificationCode;
import com.ufpb.br.apps4society.my_trace_table_manager.entity.type.VerificationCodeType;
import com.ufpb.br.apps4society.my_trace_table_manager.repository.VerificationCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class VerificationCodeService {

    private static final int EXPIRY_MINUTES = 15;
    private final VerificationCodeRepository repository;
    private final EmailService emailService;

    public VerificationCodeService(VerificationCodeRepository repository, EmailService emailService) {
        this.repository = repository;
        this.emailService = emailService;
    }

    public void enviarCodigo(String email, VerificationCodeType tipo) {
        repository.deleteAllByEmailAndType(email, tipo);

        String codigo = gerarCodigo();

        VerificationCode vc = new VerificationCode(
                null,
                email,
                codigo,
                tipo,
                false,
                LocalDateTime.now().plusMinutes(EXPIRY_MINUTES),
                LocalDateTime.now()
        );

        repository.save(vc);
        emailService.enviarCodigoVerificacao(email, codigo, tipo.name());
    }

    public void verificarCodigo(String email, String codigo, VerificationCodeType tipo) {
        VerificationCode vc = repository
                .findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(email, tipo)
                .orElseThrow(() -> new IllegalArgumentException("Nenhum código ativo encontrado para este email."));

        if (vc.isExpired()) {
            throw new IllegalArgumentException("O código expirou. Solicite um novo.");
        }

        if (!vc.getCode().equals(codigo)) {
            throw new IllegalArgumentException("Código inválido.");
        }

        vc.setUsed(true);
        repository.save(vc);
    }

    private String gerarCodigo() {
        return String.format("%06d", new SecureRandom().nextInt(1_000_000));
    }
}