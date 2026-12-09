package br.pucminas.moedaestudantil.merito;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiracaoResgateJob {
    private static final Logger LOG = LoggerFactory.getLogger(ExpiracaoResgateJob.class);
    private final ResgateService resgates;

    public ExpiracaoResgateJob(ResgateService resgates) {
        this.resgates = resgates;
    }

    @Scheduled(initialDelay = 60000, fixedDelay = 60000)
    public void executar() {
        for (var id : resgates.vencidos()) {
            try {
                resgates.expirar(id);
            } catch (RuntimeException e) {
                LOG.warn("Falha ao expirar o resgate {}", id, e);
            }
        }
    }
}
