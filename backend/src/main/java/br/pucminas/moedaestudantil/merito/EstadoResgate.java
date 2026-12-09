package br.pucminas.moedaestudantil.merito;

import java.time.Instant;

public enum EstadoResgate {
    SOLICITADO {
        @Override EstadoResgate aposEnvio() {
            return AGUARDANDO_UTILIZACAO;
        }

        @Override EstadoResgate cancelar(Instant agora, Instant expiraEm) {
            return CANCELADO;
        }
    },
    AGUARDANDO_UTILIZACAO {
        @Override EstadoResgate confirmar(Instant agora, Instant expiraEm) {
            return agora.isBefore(expiraEm) ? CONFIRMADO : this;
        }

        @Override EstadoResgate cancelar(Instant agora, Instant expiraEm) {
            return agora.isBefore(expiraEm) ? CANCELADO : this;
        }

        @Override EstadoResgate expirar(Instant agora, Instant expiraEm) {
            return agora.isBefore(expiraEm) ? this : EXPIRADO;
        }
    },
    CONFIRMADO,
    CANCELADO,
    EXPIRADO;

    EstadoResgate aposEnvio() { return this; }
    EstadoResgate confirmar(Instant agora, Instant expiraEm) { return this; }
    EstadoResgate cancelar(Instant agora, Instant expiraEm) { return this; }
    EstadoResgate expirar(Instant agora, Instant expiraEm) { return this; }
}
