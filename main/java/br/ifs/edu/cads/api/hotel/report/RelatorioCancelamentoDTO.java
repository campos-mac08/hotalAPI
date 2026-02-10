package br.ifs.edu.cads.api.hotel.report;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RelatorioCancelamentoDTO (

        String hospedeNome,

        String categoria,

        LocalDateTime dataCancelamento,

        BigDecimal multa
) {
}
