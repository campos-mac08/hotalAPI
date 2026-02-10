package br.ifs.edu.cads.api.hotel.report;

import br.ifs.edu.cads.api.hotel.enumeration.FormaPagamento;

import java.math.BigDecimal;

public record RelatorioFormaPagamentoDTO(

        FormaPagamento pagamento,

        int quantidadeReservas,

        BigDecimal valorTotal
){
}
