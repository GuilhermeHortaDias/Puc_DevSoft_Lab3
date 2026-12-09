package br.pucminas.moedaestudantil.merito;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.Instant;

@Service
public class EmailService {
    private final NotificacaoRepository notificacoes;
    private final JavaMailSender smtp;
    private final String remetente;
    private final ResgateRepository resgates;
    private final TransactionTemplate transacao;

    public EmailService(NotificacaoRepository notificacoes, JavaMailSender smtp, ResgateRepository resgates,
                        TransactionTemplate transacao,
                        @Value("${app.email.remetente}") String remetente) {
        this.notificacoes = notificacoes; this.smtp = smtp; this.remetente = remetente;
        this.resgates = resgates;
        this.transacao = transacao;
    }

    public void processarPendentes() {
        for (int i = 0; i < 10; i++) {
            var processada = transacao.execute(status -> {
                var proxima = notificacoes.proximaPendente(Instant.now());
                proxima.ifPresent(this::enviar);
                return proxima.isPresent();
            });
            if (!Boolean.TRUE.equals(processada)) return;
        }
    }

    private void enviar(NotificacaoEmail notificacao) {
        var movimento = notificacao.getMovimentacao();
        var resgate = "RESGATE".equals(movimento.getTipo()) ? resgates.bloquear(movimento.getId()).orElse(null) : null;
        if (resgate != null && !resgate.admiteEmail(Instant.now())) {
            notificacao.dispensar();
            return;
        }

        var mensagem = new SimpleMailMessage();
        mensagem.setFrom(remetente);
        mensagem.setTo(notificacao.getDestinatario());
        mensagem.setSubject(notificacao.getAssunto());
        mensagem.setText(notificacao.getConteudo());
        try {
            smtp.send(mensagem);
            notificacao.enviada();
            if (resgate != null && notificacao.liberaResgate()) resgate.registrarEnvio(Instant.now());
        } catch (MailException exception) {
            notificacao.falhou();
        }
    }
}
