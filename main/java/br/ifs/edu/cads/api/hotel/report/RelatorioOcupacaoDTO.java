package br.ifs.edu.cads.api.hotel.report;

public record RelatorioOcupacaoDTO (

        Long quartoId,

        int numBloco,

        int numAndar,

        String categoria,

        Enum<?> status

){
}
